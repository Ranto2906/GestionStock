package itu.org.gestionstock.controller.achat;

import itu.org.gestionstock.dto.achat.ApprobationRequestDTO;
import itu.org.gestionstock.model.achat.DemandeAchat;
import itu.org.gestionstock.model.achat.BonCommande;
import itu.org.gestionstock.model.achat.HistoriqueApprobation;
import itu.org.gestionstock.model.auth.Role;
import itu.org.gestionstock.model.auth.Utilisateur;
import itu.org.gestionstock.repository.achat.DemandeAchatRepository;
import itu.org.gestionstock.repository.achat.BonCommandeRepository;
import itu.org.gestionstock.repository.auth.UtilisateurRepository;
import itu.org.gestionstock.service.achat.ApprobationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Contrôleur REST pour la gestion des approbations
 */
@RestController
@RequestMapping("/api/approbations")
@RequiredArgsConstructor
public class ApprobationController {

    private final ApprobationService approbationService;
    private final DemandeAchatRepository demandeAchatRepository;
    private final BonCommandeRepository bonCommandeRepository;
    private final UtilisateurRepository utilisateurRepository;

    private static final String TYPE_DA = "DA";
    private static final String TYPE_BC = "BC";

    /**
     * Approuve ou rejette une demande d'achat
     */
    @PostMapping("/demandes-achat/{demandeAchatId}")
    @PreAuthorize("hasAnyRole('RESP_ACHAT', 'DIRECTEUR_FINANCIER', 'DIRECTEUR_GENERAL', 'ADMIN')")
    public ResponseEntity<?> approuverDemandeAchat(
            @PathVariable Long demandeAchatId,
            @Valid @RequestBody ApprobationRequestDTO dto,
            @AuthenticationPrincipal UserDetails userDetails,
            HttpServletRequest request) {
        try {
            Utilisateur approbateur = utilisateurRepository.findByUsername(userDetails.getUsername())
                    .orElseThrow(() -> new IllegalStateException("Utilisateur non trouvé"));

            DemandeAchat demande = demandeAchatRepository.findById(demandeAchatId)
                    .orElseThrow(() -> new IllegalStateException("Demande d'achat non trouvée"));

            // Vérifier la séparation des tâches
            if (demande.getDemandeur() != null &&
                    !approbationService.checkSeparationTaches(
                            demande.getDemandeur().getIdUtilisateur(),
                            approbateur.getIdUtilisateur())) {
                throw new IllegalStateException("Vous ne pouvez pas approuver votre propre demande");
            }

            // Vérifier si déjà approuvé
            if (approbationService.hasAlreadyApproved(TYPE_DA, demandeAchatId, approbateur.getIdUtilisateur())) {
                throw new IllegalStateException("Vous avez déjà approuvé cette demande");
            }

            // Récupérer le rôle principal
            Role role = approbationService.getRolePrincipal(approbateur)
                    .orElseThrow(() -> new IllegalStateException("Aucun rôle d'approbation trouvé"));

            int niveau = approbationService.getNiveauRequis(demande.getMontantEstime());

            // Enregistrer la décision
            HistoriqueApprobation historique = approbationService.enregistrerDecision(
                    TYPE_DA,
                    demandeAchatId,
                    demande.getNumeroDa(),
                    niveau,
                    dto.getDecision(),
                    dto.getCommentaire(),
                    "REJETE".equals(dto.getDecision()) ? dto.getMotifRejet() : null,
                    demande.getMontantEstime(),
                    approbateur,
                    role,
                    request);

            // Mettre à jour le statut de la demande
            if ("APPROUVE".equals(dto.getDecision())) {
                demande.setStatut("APPROUVEE");
                demande.setValidePar(approbateur);
            } else {
                demande.setStatut("REJETEE");
            }
            demandeAchatRepository.save(demande);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "APPROUVE".equals(dto.getDecision())
                    ? "Demande approuvée avec succès"
                    : "Demande rejetée");
            response.put("historiqueId", historique.getIdHistorique());
            response.put("niveauApprobation", historique.getNiveauValidation());
            response.put("decision", historique.getDecision());

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "error", e.getMessage()));
        }
    }

    /**
     * Approuve ou rejette un bon de commande
     */
    @PostMapping("/bons-commande/{bonCommandeId}")
    @PreAuthorize("hasAnyRole('RESP_ACHAT', 'DIRECTEUR_FINANCIER', 'DIRECTEUR_GENERAL', 'ADMIN')")
    public ResponseEntity<?> approuverBonCommande(
            @PathVariable Long bonCommandeId,
            @Valid @RequestBody ApprobationRequestDTO dto,
            @AuthenticationPrincipal UserDetails userDetails,
            HttpServletRequest request) {
        try {
            Utilisateur approbateur = utilisateurRepository.findByUsername(userDetails.getUsername())
                    .orElseThrow(() -> new IllegalStateException("Utilisateur non trouvé"));

            BonCommande bc = bonCommandeRepository.findById(bonCommandeId)
                    .orElseThrow(() -> new IllegalStateException("Bon de commande non trouvé"));

            // Vérifier si déjà approuvé
            if (approbationService.hasAlreadyApproved(TYPE_BC, bonCommandeId, approbateur.getIdUtilisateur())) {
                throw new IllegalStateException("Vous avez déjà approuvé ce bon de commande");
            }

            // Récupérer le rôle principal
            Role role = approbationService.getRolePrincipal(approbateur)
                    .orElseThrow(() -> new IllegalStateException("Aucun rôle d'approbation trouvé"));

            int niveau = approbationService.getNiveauRequis(bc.getMontantTotal());

            // Enregistrer la décision
            HistoriqueApprobation historique = approbationService.enregistrerDecision(
                    TYPE_BC,
                    bonCommandeId,
                    bc.getNumeroBc(),
                    niveau,
                    dto.getDecision(),
                    dto.getCommentaire(),
                    "REJETE".equals(dto.getDecision()) ? dto.getMotifRejet() : null,
                    bc.getMontantTotal(),
                    approbateur,
                    role,
                    request);

            // Mettre à jour le statut du BC
            if ("APPROUVE".equals(dto.getDecision())) {
                bc.setStatut("APPROUVE");
                bc.setValidePar(approbateur);
            } else {
                bc.setStatut("REJETE");
            }
            bonCommandeRepository.save(bc);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "APPROUVE".equals(dto.getDecision())
                    ? "BC approuvé avec succès"
                    : "BC rejeté");
            response.put("historiqueId", historique.getIdHistorique());

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "error", e.getMessage()));
        }
    }

    /**
     * Récupère l'historique des approbations pour un document
     */
    @GetMapping("/historique/{typeDocument}/{documentId}")
    @PreAuthorize("hasAnyRole('ACHETEUR', 'RESP_ACHAT', 'DIRECTEUR_FINANCIER', 'DIRECTEUR_GENERAL', 'ADMIN')")
    public ResponseEntity<?> getHistoriqueApprobations(
            @PathVariable String typeDocument,
            @PathVariable Long documentId) {
        List<HistoriqueApprobation> historique = approbationService.getHistorique(
                typeDocument, documentId);
        return ResponseEntity.ok(historique);
    }

    /**
     * Vérifie si l'utilisateur peut approuver un document
     */
    @GetMapping("/peut-approuver/{typeDocument}/{documentId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> peutApprouver(
            @PathVariable String typeDocument,
            @PathVariable Long documentId,
            @AuthenticationPrincipal UserDetails userDetails) {
        try {
            Utilisateur utilisateur = utilisateurRepository.findByUsername(userDetails.getUsername())
                    .orElseThrow(() -> new IllegalStateException("Utilisateur non trouvé"));

            // Vérifier si déjà approuvé
            boolean dejaApprouve = approbationService.hasAlreadyApproved(
                    typeDocument, documentId, utilisateur.getIdUtilisateur());

            // Vérifier si a un rôle d'approbation
            boolean aRole = approbationService.getRolePrincipal(utilisateur).isPresent();

            return ResponseEntity.ok(Map.of(
                    "peutApprouver", !dejaApprouve && aRole,
                    "dejaApprouve", dejaApprouve,
                    "typeDocument", typeDocument,
                    "documentId", documentId));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "error", e.getMessage()));
        }
    }
}
