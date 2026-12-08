package itu.org.gestionstock.controller.finance;

import itu.org.gestionstock.model.auth.Utilisateur;
import itu.org.gestionstock.model.finance.EngagementBudgetaire;
import itu.org.gestionstock.service.finance.EngagementBudgetaireService;
import itu.org.gestionstock.service.auth.UtilisateurService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Contrôleur REST pour la gestion des engagements budgétaires
 */
@RestController
@RequestMapping("/api/engagements-budgetaires")
@RequiredArgsConstructor
public class EngagementBudgetaireController {

    private final EngagementBudgetaireService engagementService;
    private final UtilisateurService utilisateurService;

    /**
     * Valide un engagement budgétaire
     */
    @PostMapping("/{id}/valider")
    @PreAuthorize("hasAnyRole('COMPTABLE', 'DIRECTEUR_FINANCIER', 'ADMIN')")
    public ResponseEntity<?> validerEngagement(
            @PathVariable Long id,
            @RequestBody Map<String, String> request,
            @AuthenticationPrincipal UserDetails userDetails) {
        try {
            Utilisateur validateurFinance = utilisateurService.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new IllegalStateException("Utilisateur non trouvé"));
            
            String commentaire = request.get("commentaire");
            
            EngagementBudgetaire engagement = engagementService.validerEngagement(
                id, validateurFinance, commentaire);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Engagement validé avec succès");
            response.put("engagementId", engagement.getIdEngagement());
            response.put("numeroEngagement", engagement.getNumeroEngagement());
            response.put("statut", engagement.getStatut());
            
            return ResponseEntity.ok(response);
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    /**
     * Rejette un engagement budgétaire
     */
    @PostMapping("/{id}/rejeter")
    @PreAuthorize("hasAnyRole('COMPTABLE', 'DIRECTEUR_FINANCIER', 'ADMIN')")
    public ResponseEntity<?> rejeterEngagement(
            @PathVariable Long id,
            @RequestBody Map<String, String> request,
            @AuthenticationPrincipal UserDetails userDetails) {
        try {
            Utilisateur validateurFinance = utilisateurService.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new IllegalStateException("Utilisateur non trouvé"));
            
            String motifRejet = request.get("motifRejet");
            if (motifRejet == null || motifRejet.isBlank()) {
                return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "error", "Le motif de rejet est obligatoire"
                ));
            }
            
            EngagementBudgetaire engagement = engagementService.rejeterEngagement(
                id, validateurFinance, motifRejet);
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Engagement rejeté",
                "engagementId", engagement.getIdEngagement(),
                "statut", engagement.getStatut()
            ));
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    /**
     * Annule un engagement budgétaire
     */
    @PostMapping("/{id}/annuler")
    @PreAuthorize("hasAnyRole('COMPTABLE', 'DIRECTEUR_FINANCIER', 'ADMIN')")
    public ResponseEntity<?> annulerEngagement(
            @PathVariable Long id,
            @RequestBody Map<String, String> request) {
        try {
            String motif = request.get("motif");
            if (motif == null || motif.isBlank()) {
                return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "error", "Le motif d'annulation est obligatoire"
                ));
            }
            
            EngagementBudgetaire engagement = engagementService.annulerEngagement(id, motif);
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Engagement annulé",
                "engagementId", engagement.getIdEngagement(),
                "statut", engagement.getStatut()
            ));
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    /**
     * Récupère les engagements en attente de validation
     */
    @GetMapping("/en-attente")
    @PreAuthorize("hasAnyRole('COMPTABLE', 'DIRECTEUR_FINANCIER', 'ADMIN')")
    public ResponseEntity<?> getEngagementsEnAttente() {
        List<EngagementBudgetaire> engagements = engagementService.getEngagementsEnAttente();
        return ResponseEntity.ok(engagements);
    }

    /**
     * Récupère un engagement par ID
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ACHETEUR', 'COMPTABLE', 'DIRECTEUR_FINANCIER', 'ADMIN')")
    public ResponseEntity<?> getEngagement(@PathVariable Long id) {
        return engagementService.findById(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Récupère un engagement par numéro
     */
    @GetMapping("/numero/{numero}")
    @PreAuthorize("hasAnyRole('ACHETEUR', 'COMPTABLE', 'DIRECTEUR_FINANCIER', 'ADMIN')")
    public ResponseEntity<?> getEngagementParNumero(@PathVariable String numero) {
        return engagementService.findByNumero(numero)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Récupère l'engagement associé à une DA
     */
    @GetMapping("/par-demande/{demandeAchatId}")
    @PreAuthorize("hasAnyRole('ACHETEUR', 'COMPTABLE', 'DIRECTEUR_FINANCIER', 'ADMIN')")
    public ResponseEntity<?> getEngagementPourDA(@PathVariable Long demandeAchatId) {
        return engagementService.getEngagementPourDA(demandeAchatId)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }
}
