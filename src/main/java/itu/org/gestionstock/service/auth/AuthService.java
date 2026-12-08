package itu.org.gestionstock.service.auth;

import itu.org.gestionstock.model.auth.CustomUserDetails;
import itu.org.gestionstock.model.auth.RegleAcces;
import itu.org.gestionstock.model.auth.Role;
import itu.org.gestionstock.repository.auth.RegleAccesRepository;
import itu.org.gestionstock.repository.auth.RoleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final RegleAccesRepository regleAccesRepository;
    private final RoleRepository roleRepository;

    /**
     * Vérifie si l'utilisateur actuel a accès à un module pour une action donnée
     */
    @Transactional(readOnly = true)
    public boolean hasAccess(String module, String action) {
        CustomUserDetails userDetails = getCurrentUser();
        if (userDetails == null) {
            return false;
        }
        return hasAccess(userDetails, module, action, null);
    }

    /**
     * Vérifie si l'utilisateur a accès avec une condition de valeur (montant, etc.)
     */
    @Transactional(readOnly = true)
    public boolean hasAccessWithCondition(String module, String action, BigDecimal valeur) {
        CustomUserDetails userDetails = getCurrentUser();
        if (userDetails == null) {
            return false;
        }
        return hasAccess(userDetails, module, action, valeur);
    }

    /**
     * Vérifie si l'utilisateur peut valider un montant donné
     */
    @Transactional(readOnly = true)
    public boolean canValidateAmount(String module, BigDecimal montant) {
        return hasAccessWithCondition(module, "VALIDER", montant);
    }

    /**
     * Vérifie si l'utilisateur peut appliquer un taux de remise donné
     */
    @Transactional(readOnly = true)
    public boolean canApplyDiscount(BigDecimal tauxRemise) {
        CustomUserDetails userDetails = getCurrentUser();
        if (userDetails == null) {
            return false;
        }

        List<String> roleCodes = userDetails.getRoleCodes();
        for (String roleCode : roleCodes) {
            Role role = roleRepository.findByCodeRole(roleCode).orElse(null);
            if (role == null)
                continue;

            List<RegleAcces> regles = regleAccesRepository.findByRole(role).stream()
                    .filter(r -> r.getActif() && "COMMANDE_CLIENT".equals(r.getModule())
                            && "VALIDER_REMISE".equals(r.getAction()))
                    .collect(Collectors.toList());

            for (RegleAcces regle : regles) {
                if (evaluateCondition(regle, tauxRemise)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Retourne le niveau hiérarchique de l'utilisateur actuel
     */
    public int getCurrentUserHierarchyLevel() {
        CustomUserDetails userDetails = getCurrentUser();
        if (userDetails == null)
            return 0;

        return userDetails.getRoleCodes().stream()
                .map(code -> roleRepository.findByCodeRole(code).orElse(null))
                .filter(role -> role != null)
                .mapToInt(Role::getNiveauHierarchique)
                .max()
                .orElse(0);
    }

    /**
     * Vérifie si l'utilisateur actuel a un rôle spécifique
     */
    public boolean hasRole(String roleCode) {
        CustomUserDetails userDetails = getCurrentUser();
        return userDetails != null && userDetails.hasRole(roleCode);
    }

    /**
     * Vérifie si l'utilisateur est un administrateur
     */
    public boolean isAdmin() {
        return hasRole("ADMIN");
    }

    /**
     * Vérifie si l'utilisateur est un directeur (niveau hiérarchique >= 4)
     */
    public boolean isDirector() {
        return getCurrentUserHierarchyLevel() >= 4;
    }

    /**
     * Vérifie si l'utilisateur est un responsable ou plus (niveau >= 3)
     */
    public boolean isManager() {
        return getCurrentUserHierarchyLevel() >= 3;
    }

    /**
     * Récupère l'utilisateur connecté
     */
    public CustomUserDetails getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof CustomUserDetails) {
            return (CustomUserDetails) authentication.getPrincipal();
        }
        return null;
    }

    /**
     * Récupère l'ID de l'utilisateur connecté
     */
    public Long getCurrentUserId() {
        CustomUserDetails userDetails = getCurrentUser();
        return userDetails != null ? userDetails.getUserId() : null;
    }

    /**
     * Récupère le username de l'utilisateur connecté
     */
    public String getCurrentUsername() {
        CustomUserDetails userDetails = getCurrentUser();
        return userDetails != null ? userDetails.getUsername() : null;
    }

    // ==================== Méthodes privées ====================

    private boolean hasAccess(CustomUserDetails userDetails, String module, String action, BigDecimal valeur) {
        List<String> roleCodes = userDetails.getRoleCodes();

        for (String roleCode : roleCodes) {
            Role role = roleRepository.findByCodeRole(roleCode).orElse(null);
            if (role == null)
                continue;
            List<RegleAcces> regles = regleAccesRepository.findByRole(role).stream()
                    .filter(RegleAcces::getActif)
                    .collect(Collectors.toList());

            for (RegleAcces regle : regles) {
                // Vérifier si la règle correspond au module et à l'action
                if (matchesModuleAction(regle, module, action)) {
                    // Si pas de condition ou condition satisfaite
                    if (regle.getConditionType() == null || evaluateCondition(regle, valeur)) {
                        log.debug("Accès autorisé pour {} - Module: {}, Action: {}, Rôle: {}",
                                userDetails.getUsername(), module, action, role.getCodeRole());
                        return true;
                    }
                }
            }
        }

        log.debug("Accès refusé pour {} - Module: {}, Action: {}",
                userDetails.getUsername(), module, action);
        return false;
    }

    private boolean matchesModuleAction(RegleAcces regle, String module, String action) {
        // Wildcard pour module
        boolean moduleMatch = "*".equals(regle.getModule()) || module.equals(regle.getModule());

        // Wildcard pour action
        boolean actionMatch = "*".equals(regle.getAction()) || action.equals(regle.getAction());

        return moduleMatch && actionMatch;
    }

    private boolean evaluateCondition(RegleAcces regle, BigDecimal valeur) {
        if (regle.getConditionType() == null || valeur == null) {
            return true; // Pas de condition = accès autorisé
        }

        String conditionType = regle.getConditionType();
        String conditionValeur = regle.getConditionValeur();
        String operateur = regle.getConditionOperateur();

        if (conditionValeur == null || operateur == null) {
            return true;
        }

        // Évaluer les conditions numériques (MONTANT, TAUX_REMISE)
        if ("MONTANT".equals(conditionType) || "TAUX_REMISE".equals(conditionType)) {
            try {
                BigDecimal seuil = new BigDecimal(conditionValeur);
                return compareValues(valeur, seuil, operateur);
            } catch (NumberFormatException e) {
                log.warn("Valeur de condition invalide: {}", conditionValeur);
                return false;
            }
        }

        // Conditions de type DEPOT, COMMERCIAL (nécessitent une vérification
        // contextuelle)
        if ("DEPOT".equals(conditionType) || "COMMERCIAL".equals(conditionType)) {
            // Ces conditions sont évaluées ailleurs avec le contexte approprié
            return "AFFECTE".equals(conditionValeur);
        }

        return true;
    }

    private boolean compareValues(BigDecimal valeur, BigDecimal seuil, String operateur) {
        int comparison = valeur.compareTo(seuil);

        return switch (operateur) {
            case "=" -> comparison == 0;
            case "!=" -> comparison != 0;
            case "<" -> comparison < 0;
            case "<=" -> comparison <= 0;
            case ">" -> comparison > 0;
            case ">=" -> comparison >= 0;
            default -> false;
        };
    }

    /**
     * Vérifie si l'utilisateur peut accéder à un dépôt spécifique
     */
    @Transactional(readOnly = true)
    public boolean canAccessDepot(Long depotId) {
        CustomUserDetails userDetails = getCurrentUser();
        if (userDetails == null) {
            return false;
        }

        // Les admins et directeurs ont accès à tous les dépôts
        int hierarchyLevel = userDetails.getRoleCodes().stream()
                .map(code -> roleRepository.findByCodeRole(code).orElse(null))
                .filter(role -> role != null)
                .mapToInt(Role::getNiveauHierarchique)
                .max()
                .orElse(0);
        if (hierarchyLevel >= 4) {
            return true;
        }

        // TODO: Vérifier l'affectation de l'utilisateur au dépôt
        // Nécessite une relation Utilisateur -> Site -> Depot
        return true; // Pour l'instant, autoriser
    }

    /**
     * Récupère les codes de rôles actifs de l'utilisateur connecté
     */
    public List<String> getCurrentUserRoleCodes() {
        CustomUserDetails userDetails = getCurrentUser();
        return userDetails != null ? userDetails.getRoleCodes() : List.of();
    }
}
