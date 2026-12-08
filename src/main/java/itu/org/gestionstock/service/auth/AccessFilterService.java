package itu.org.gestionstock.service.auth;

import itu.org.gestionstock.model.auth.Utilisateur;
import itu.org.gestionstock.model.organisation.Departement;
import itu.org.gestionstock.model.organisation.Employe;
import itu.org.gestionstock.model.organisation.Site;
import itu.org.gestionstock.model.stock.Depot;
import itu.org.gestionstock.repository.auth.UtilisateurRepository;
import itu.org.gestionstock.repository.organisation.EmployeRepository;
import itu.org.gestionstock.repository.stock.DepotRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Service centralisé pour le filtrage des données par site/dépôt/département
 * de l'utilisateur connecté.
 * 
 * Règles de filtrage :
 * - Niveau hiérarchique >= 4 (Directeur, Admin) : accès à TOUTES les données
 * - Niveau hiérarchique >= 3 (Responsable) : accès aux données de son SITE
 * - Niveau hiérarchique < 3 (Opérationnel) : accès aux données de son
 * DEPOT/DEPARTEMENT
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AccessFilterService {

    private final AuthService authService;
    private final UtilisateurRepository utilisateurRepository;
    private final EmployeRepository employeRepository;
    private final DepotRepository depotRepository;

    // ==================== UTILISATEUR CONNECTÉ ====================

    /**
     * Récupère l'utilisateur connecté
     */
    @Transactional(readOnly = true)
    public Utilisateur getUtilisateurConnecte() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
            return null;
        }
        String username = auth.getName();
        return utilisateurRepository.findByUsername(username).orElse(null);
    }

    /**
     * Récupère l'employé lié à l'utilisateur connecté
     */
    @Transactional(readOnly = true)
    public Optional<Employe> getEmployeConnecte() {
        Utilisateur user = getUtilisateurConnecte();
        if (user == null) {
            return Optional.empty();
        }
        return employeRepository.findByUtilisateurIdUtilisateur(user.getIdUtilisateur());
    }

    /**
     * Récupère le site de l'utilisateur connecté
     */
    @Transactional(readOnly = true)
    public Optional<Site> getSiteUtilisateur() {
        return getEmployeConnecte().map(Employe::getSite);
    }

    /**
     * Récupère le département de l'utilisateur connecté
     */
    @Transactional(readOnly = true)
    public Optional<Departement> getDepartementUtilisateur() {
        return getEmployeConnecte().map(Employe::getDepartement);
    }

    // ==================== VÉRIFICATIONS D'ACCÈS ====================

    /**
     * Vérifie si l'utilisateur a un accès global (admin ou directeur)
     */
    public boolean hasGlobalAccess() {
        return authService.getCurrentUserHierarchyLevel() >= 4;
    }

    /**
     * Vérifie si l'utilisateur a accès au niveau site (responsable ou +)
     */
    public boolean hasSiteAccess() {
        return authService.getCurrentUserHierarchyLevel() >= 3;
    }

    /**
     * Vérifie si l'utilisateur peut accéder à un dépôt spécifique
     */
    @Transactional(readOnly = true)
    public boolean canAccessDepot(Long depotId) {
        if (hasGlobalAccess()) {
            return true;
        }

        Optional<Site> userSite = getSiteUtilisateur();
        if (userSite.isEmpty()) {
            log.warn("Utilisateur sans site affecté, accès refusé au dépôt {}", depotId);
            return false;
        }

        Depot depot = depotRepository.findById(depotId).orElse(null);
        if (depot == null || depot.getSite() == null) {
            return false;
        }

        return depot.getSite().getIdSite().equals(userSite.get().getIdSite());
    }

    /**
     * Vérifie si l'utilisateur peut accéder à un site spécifique
     */
    @Transactional(readOnly = true)
    public boolean canAccessSite(Long siteId) {
        if (hasGlobalAccess()) {
            return true;
        }

        Optional<Site> userSite = getSiteUtilisateur();
        return userSite.map(site -> site.getIdSite().equals(siteId)).orElse(false);
    }

    /**
     * Vérifie si l'utilisateur peut accéder à un département spécifique
     */
    @Transactional(readOnly = true)
    public boolean canAccessDepartement(Long departementId) {
        if (hasGlobalAccess() || hasSiteAccess()) {
            return true;
        }

        Optional<Departement> userDept = getDepartementUtilisateur();
        return userDept.map(dept -> dept.getIdDepartement().equals(departementId)).orElse(false);
    }

    // ==================== RÉCUPÉRATION DES DONNÉES FILTRÉES ====================

    /**
     * Récupère les dépôts accessibles par l'utilisateur connecté
     */
    @Transactional(readOnly = true)
    public List<Depot> getDepotsAccessibles() {
        if (hasGlobalAccess()) {
            return depotRepository.findAll();
        }

        Optional<Site> userSite = getSiteUtilisateur();
        if (userSite.isEmpty()) {
            log.warn("Utilisateur sans site affecté, aucun dépôt accessible");
            return Collections.emptyList();
        }

        return depotRepository.findBySiteIdSite(userSite.get().getIdSite());
    }

    /**
     * Récupère les IDs des dépôts accessibles par l'utilisateur
     */
    @Transactional(readOnly = true)
    public List<Long> getDepotIdsAccessibles() {
        return getDepotsAccessibles().stream()
                .map(Depot::getIdDepot)
                .toList();
    }

    /**
     * Récupère le dépôt par défaut de l'utilisateur (premier dépôt de son site)
     */
    @Transactional(readOnly = true)
    public Optional<Depot> getDepotDefaut() {
        List<Depot> depots = getDepotsAccessibles();
        return depots.isEmpty() ? Optional.empty() : Optional.of(depots.get(0));
    }

    /**
     * Filtre une liste de dépôts selon les accès de l'utilisateur
     */
    @Transactional(readOnly = true)
    public List<Depot> filterDepots(List<Depot> depots) {
        if (hasGlobalAccess()) {
            return depots;
        }

        List<Long> accessibleIds = getDepotIdsAccessibles();
        return depots.stream()
                .filter(d -> accessibleIds.contains(d.getIdDepot()))
                .toList();
    }

    // ==================== LOGGING ET DEBUG ====================

    /**
     * Log les informations d'accès de l'utilisateur (pour debug)
     */
    public void logUserAccessInfo() {
        Utilisateur user = getUtilisateurConnecte();
        if (user == null) {
            log.debug("Pas d'utilisateur connecté");
            return;
        }

        Optional<Employe> employe = getEmployeConnecte();
        log.debug("=== Accès utilisateur {} ===", user.getUsername());
        log.debug("Niveau hiérarchique: {}", authService.getCurrentUserHierarchyLevel());
        log.debug("Accès global: {}", hasGlobalAccess());
        log.debug("Accès site: {}", hasSiteAccess());

        if (employe.isPresent()) {
            Employe emp = employe.get();
            log.debug("Site: {}", emp.getSite() != null ? emp.getSite().getNom() : "AUCUN");
            log.debug("Département: {}",
                    emp.getDepartement() != null ? emp.getDepartement().getNomDepartement() : "AUCUN");
            log.debug("Dépôts accessibles: {}", getDepotIdsAccessibles());
        } else {
            log.debug("Pas d'employé lié à cet utilisateur");
        }
    }
}
