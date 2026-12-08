package itu.org.gestionstock.controller.achat;

import itu.org.gestionstock.model.auth.Utilisateur;
import itu.org.gestionstock.model.auth.UtilisateurRole;
import itu.org.gestionstock.model.auth.Role;
import itu.org.gestionstock.model.achat.*;
import itu.org.gestionstock.repository.auth.UtilisateurRepository;
import itu.org.gestionstock.repository.auth.UtilisateurRoleRepository;
import itu.org.gestionstock.repository.achat.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Contrôleur MVC pour les Approbations
 * Gère les vues Thymeleaf pour l'approbation des DA et BC
 */
@Controller
@RequestMapping("/approbations")
@RequiredArgsConstructor
public class ApprobationViewController {

    private final DemandeAchatRepository demandeAchatRepository;
    private final BonCommandeRepository bonCommandeRepository;
    private final HistoriqueApprobationRepository historiqueApprobationRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final UtilisateurRoleRepository utilisateurRoleRepository;

    // Constantes pour les statuts
    private static final String STATUT_SOUMISE = "SOUMISE";
    private static final String STATUT_EN_APPROBATION = "EN_APPROBATION";
    private static final String STATUT_APPROUVEE = "APPROUVEE";
    private static final String STATUT_REJETEE = "REJETEE";
    
    // Constantes pour les types de documents
    private static final String TYPE_DA = "DA";
    private static final String TYPE_BC = "BC";

    /**
     * Liste des éléments en attente d'approbation
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('RESP_ACHAT', 'DIRECTEUR_ACHATS', 'DIRECTEUR_FINANCIER', 'DIRECTEUR_GENERAL', 'ADMIN')")
    public String list(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        
        Utilisateur currentUser = utilisateurRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        // Récupérer les DA en attente d'approbation selon le niveau de l'utilisateur
        List<DemandeAchat> demandesEnAttente = getDemandesEnAttenteForUser(currentUser);

        // Récupérer les BC en attente d'approbation
        List<BonCommande> bcsEnAttente = bonCommandeRepository.findByStatut(STATUT_EN_APPROBATION);

        model.addAttribute("demandesEnAttente", demandesEnAttente);
        model.addAttribute("bcsEnAttente", bcsEnAttente);
        model.addAttribute("countDA", demandesEnAttente.size());
        model.addAttribute("countBC", bcsEnAttente.size());

        return "approbations/list";
    }

    /**
     * Récupère les DA en attente pour l'utilisateur selon son rôle
     */
    private List<DemandeAchat> getDemandesEnAttenteForUser(Utilisateur user) {
        // Récupérer les DA avec statuts SOUMISE et EN_APPROBATION
        List<DemandeAchat> toutes = new ArrayList<>();
        toutes.addAll(demandeAchatRepository.findByStatut(STATUT_SOUMISE));
        toutes.addAll(demandeAchatRepository.findByStatut(STATUT_EN_APPROBATION));

        // Récupérer les rôles de l'utilisateur
        List<UtilisateurRole> userRoles = utilisateurRoleRepository.findByUtilisateur(user);
        Set<String> roleCodes = userRoles.stream()
                .filter(ur -> ur.getRole() != null)
                .map(ur -> ur.getRole().getCodeRole())
                .collect(Collectors.toSet());

        return toutes.stream()
                .filter(da -> {
                    // Vérifier si l'utilisateur a déjà approuvé
                    boolean dejaApprouve = historiqueApprobationRepository
                            .existsByTypeDocumentAndDocumentIdAndApprobateurIdUtilisateur(
                                TYPE_DA, da.getIdDemandeAchat(), user.getIdUtilisateur());
                    
                    if (dejaApprouve) return false;

                    // Vérifier si le montant requiert l'approbation de cet utilisateur
                    return canUserApprove(roleCodes, da.getMontantEstime());
                })
                .collect(Collectors.toList());
    }

    /**
     * Vérifie si l'utilisateur peut approuver selon les seuils
     * Utilise les codes de rôles (code_role) de la base de données
     */
    private boolean canUserApprove(Set<String> roleCodes, java.math.BigDecimal montant) {
        if (montant == null) {
            return roleCodes.contains("RESP_ACHAT") || 
                   roleCodes.contains("DIRECTEUR_ACHATS") ||
                   roleCodes.contains("DIRECTEUR_FINANCIER") ||
                   roleCodes.contains("DIRECTEUR_GENERAL") ||
                   roleCodes.contains("ADMIN");
        }
        
        java.math.BigDecimal seuilN1 = new java.math.BigDecimal("500000");  // 500K
        java.math.BigDecimal seuilN2 = new java.math.BigDecimal("2000000"); // 2M
        
        if (montant.compareTo(seuilN2) > 0) {
            return roleCodes.contains("DIRECTEUR_GENERAL") || roleCodes.contains("ADMIN");
        } else if (montant.compareTo(seuilN1) > 0) {
            return roleCodes.contains("DIRECTEUR_FINANCIER") || 
                   roleCodes.contains("DIRECTEUR_GENERAL") || 
                   roleCodes.contains("ADMIN");
        } else {
            return roleCodes.contains("RESP_ACHAT") || 
                   roleCodes.contains("DIRECTEUR_ACHATS") ||
                   roleCodes.contains("DIRECTEUR_FINANCIER") ||
                   roleCodes.contains("DIRECTEUR_GENERAL") ||
                   roleCodes.contains("ADMIN");
        }
    }

    /**
     * Obtient le premier rôle de l'utilisateur
     */
    private Role getFirstRole(Utilisateur user) {
        List<UtilisateurRole> userRoles = utilisateurRoleRepository.findByUtilisateur(user);
        if (userRoles.isEmpty()) {
            return null;
        }
        return userRoles.get(0).getRole();
    }

    /**
     * Détail d'une DA pour approbation
     */
    @GetMapping("/demande/{id}")
    @PreAuthorize("hasAnyRole('RESP_ACHAT', 'DIRECTEUR_ACHATS', 'DIRECTEUR_FINANCIER', 'DIRECTEUR_GENERAL', 'ADMIN')")
    public String detailDemande(@PathVariable Long id, Model model) {
        DemandeAchat demande = demandeAchatRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Demande non trouvée"));
        
        // Historique des approbations
        List<HistoriqueApprobation> historique = historiqueApprobationRepository
                .findByTypeDocumentAndDocumentIdOrderByDateDecisionDesc(TYPE_DA, id);
        
        model.addAttribute("demande", demande);
        model.addAttribute("historique", historique);
        
        return "approbations/detail-demande";
    }

    /**
     * Approuver une DA
     */
    @PostMapping("/demande/{id}/approuver")
    @PreAuthorize("hasAnyRole('RESP_ACHAT', 'DIRECTEUR_ACHATS', 'DIRECTEUR_FINANCIER', 'DIRECTEUR_GENERAL', 'ADMIN')")
    public String approuverDemande(@PathVariable Long id,
                                   @RequestParam(required = false) String commentaire,
                                   @AuthenticationPrincipal UserDetails userDetails) {
        Utilisateur currentUser = utilisateurRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
        
        DemandeAchat demande = demandeAchatRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Demande non trouvée"));
        
        Role role = getFirstRole(currentUser);
        
        // Créer l'historique d'approbation
        HistoriqueApprobation approbation = HistoriqueApprobation.builder()
                .typeDocument(TYPE_DA)
                .documentId(id)
                .numeroDocument(demande.getNumeroDa())
                .approbateur(currentUser)
                .roleApprobateur(role)
                .decision("APPROUVE")
                .commentaire(commentaire)
                .montantDocument(demande.getMontantEstime())
                .niveauValidation(1)
                .build();
        historiqueApprobationRepository.save(approbation);
        
        // Mettre à jour le statut de la DA
        demande.setStatut(STATUT_APPROUVEE);
        demande.setValidePar(currentUser);
        demandeAchatRepository.save(demande);
        
        return "redirect:/approbations?success=DA approuvée";
    }

    /**
     * Rejeter une DA
     */
    @PostMapping("/demande/{id}/rejeter")
    @PreAuthorize("hasAnyRole('RESP_ACHAT', 'DIRECTEUR_ACHATS', 'DIRECTEUR_FINANCIER', 'DIRECTEUR_GENERAL', 'ADMIN')")
    public String rejeterDemande(@PathVariable Long id,
                                 @RequestParam String motifRejet,
                                 @AuthenticationPrincipal UserDetails userDetails) {
        Utilisateur currentUser = utilisateurRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
        
        DemandeAchat demande = demandeAchatRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Demande non trouvée"));
        
        Role role = getFirstRole(currentUser);
        
        // Créer l'historique d'approbation
        HistoriqueApprobation approbation = HistoriqueApprobation.builder()
                .typeDocument(TYPE_DA)
                .documentId(id)
                .numeroDocument(demande.getNumeroDa())
                .approbateur(currentUser)
                .roleApprobateur(role)
                .decision("REJETE")
                .motifRejet(motifRejet)
                .montantDocument(demande.getMontantEstime())
                .niveauValidation(1)
                .build();
        historiqueApprobationRepository.save(approbation);
        
        // Mettre à jour le statut de la DA
        demande.setStatut(STATUT_REJETEE);
        demandeAchatRepository.save(demande);
        
        return "redirect:/approbations?success=DA rejetée";
    }
}
