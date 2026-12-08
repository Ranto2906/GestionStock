package itu.org.gestionstock.service.achat;

import itu.org.gestionstock.model.achat.HistoriqueApprobation;
import itu.org.gestionstock.model.auth.Role;
import itu.org.gestionstock.model.auth.Utilisateur;
import itu.org.gestionstock.model.auth.UtilisateurRole;
import itu.org.gestionstock.repository.achat.HistoriqueApprobationRepository;
import itu.org.gestionstock.repository.auth.UtilisateurRoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Service de gestion des approbations
 * Gère le workflow d'approbation via les rôles existants
 */
@Service
@RequiredArgsConstructor
public class ApprobationService {

    private final HistoriqueApprobationRepository historiqueRepository;
    private final UtilisateurRoleRepository utilisateurRoleRepository;

    // Codes des rôles pour les approbations
    public static final String ROLE_APPROBATEUR_N1 = "APPROBATEUR_N1";
    public static final String ROLE_APPROBATEUR_N2 = "APPROBATEUR_N2";
    public static final String ROLE_APPROBATEUR_N3 = "APPROBATEUR_N3";
    public static final String ROLE_RESPONSABLE_ACHATS = "RESP_ACHAT";
    public static final String ROLE_DAF = "DIRECTEUR_FINANCIER";
    public static final String ROLE_DG = "DIRECTEUR_GENERAL";
    public static final String ROLE_FINANCE = "COMPTABLE";

    // Seuils par défaut (à configurer via parametre_achat)
    private static final BigDecimal SEUIL_N1 = new BigDecimal("1000000"); // 1M
    private static final BigDecimal SEUIL_N2 = new BigDecimal("10000000"); // 10M
    private static final BigDecimal SEUIL_N3 = new BigDecimal("50000000"); // 50M

    /**
     * Vérifie si un utilisateur peut approuver un document
     */
    public boolean canApprove(Utilisateur utilisateur, String typeDocument, BigDecimal montant, int niveauRequis) {
        List<UtilisateurRole> roles = utilisateurRoleRepository
            .findRolesActifs(utilisateur, LocalDate.now());
        
        for (UtilisateurRole ur : roles) {
            String codeRole = ur.getRole().getCodeRole();
            int niveauRole = getNiveauForRole(codeRole);
            if (niveauRole >= niveauRequis) {
                return true;
            }
        }
        return false;
    }

    /**
     * Détermine le niveau d'approbation requis selon le montant
     */
    public int getNiveauRequis(BigDecimal montant) {
        if (montant.compareTo(SEUIL_N1) <= 0) {
            return 1;
        } else if (montant.compareTo(SEUIL_N2) <= 0) {
            return 2;
        } else {
            return 3;
        }
    }

    /**
     * Récupère le niveau d'un rôle
     */
    private int getNiveauForRole(String codeRole) {
        return switch (codeRole) {
            case ROLE_APPROBATEUR_N1 -> 1;
            case ROLE_APPROBATEUR_N2, ROLE_RESPONSABLE_ACHATS -> 2;
            case ROLE_APPROBATEUR_N3, ROLE_DAF, ROLE_DG -> 3;
            default -> 0;
        };
    }

    /**
     * Vérifie la séparation des tâches : le créateur ne peut pas approuver
     */
    public boolean checkSeparationTaches(Long createurId, Long approbateurId) {
        return !createurId.equals(approbateurId);
    }

    /**
     * Enregistre une décision d'approbation
     */
    @Transactional
    public HistoriqueApprobation enregistrerDecision(
            String typeDocument,
            Long documentId,
            String numeroDocument,
            int niveau,
            String decision,
            String commentaire,
            String motifRejet,
            BigDecimal montant,
            Utilisateur approbateur,
            Role role,
            HttpServletRequest request) {
        
        HistoriqueApprobation historique = HistoriqueApprobation.builder()
            .typeDocument(typeDocument)
            .documentId(documentId)
            .numeroDocument(numeroDocument)
            .niveauValidation(niveau)
            .decision(decision)
            .commentaire(commentaire)
            .motifRejet(motifRejet)
            .montantDocument(montant)
            .dateDecision(LocalDateTime.now())
            .approbateur(approbateur)
            .roleApprobateur(role)
            .ipAddress(request != null ? request.getRemoteAddr() : null)
            .userAgent(request != null ? request.getHeader("User-Agent") : null)
            .build();
        
        return historiqueRepository.save(historique);
    }

    /**
     * Récupère l'historique d'approbation d'un document
     */
    public List<HistoriqueApprobation> getHistorique(String typeDocument, Long documentId) {
        return historiqueRepository.findByTypeDocumentAndDocumentIdOrderByDateDecisionDesc(
            typeDocument, documentId);
    }

    /**
     * Vérifie si un utilisateur a déjà approuvé un document
     */
    public boolean hasAlreadyApproved(String typeDocument, Long documentId, Long approbateurId) {
        return historiqueRepository.existsByTypeDocumentAndDocumentIdAndApprobateurIdUtilisateur(
            typeDocument, documentId, approbateurId);
    }

    /**
     * Compte le nombre d'approbations pour un document
     */
    public long countApprobations(String typeDocument, Long documentId) {
        return historiqueRepository.countApprobationsForDocument(typeDocument, documentId);
    }

    /**
     * Vérifie si un utilisateur a un rôle spécifique actif
     */
    public boolean hasRole(Utilisateur utilisateur, String codeRole) {
        List<UtilisateurRole> roles = utilisateurRoleRepository
            .findRolesActifs(utilisateur, LocalDate.now());
        
        return roles.stream()
            .anyMatch(ur -> codeRole.equals(ur.getRole().getCodeRole()));
    }

    /**
     * Récupère le rôle principal d'un utilisateur pour l'approbation
     */
    public Optional<Role> getRolePrincipal(Utilisateur utilisateur) {
        List<UtilisateurRole> roles = utilisateurRoleRepository
            .findRolesActifs(utilisateur, LocalDate.now());
        
        return roles.stream()
            .map(UtilisateurRole::getRole)
            .filter(r -> r.getCodeRole() != null && getNiveauForRole(r.getCodeRole()) > 0)
            .max((r1, r2) -> Integer.compare(
                getNiveauForRole(r1.getCodeRole()), 
                getNiveauForRole(r2.getCodeRole())));
    }
}
