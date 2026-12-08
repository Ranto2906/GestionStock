package itu.org.gestionstock.controller.achat;

import itu.org.gestionstock.dto.achat.*;
import itu.org.gestionstock.model.achat.ConsultationProforma;
import itu.org.gestionstock.model.achat.DemandeAchat;
import itu.org.gestionstock.model.achat.ProformaFournisseur;
import itu.org.gestionstock.model.auth.Utilisateur;
import itu.org.gestionstock.model.fournisseur.Fournisseur;
import itu.org.gestionstock.repository.achat.ConsultationProformaRepository;
import itu.org.gestionstock.repository.achat.DemandeAchatRepository;
import itu.org.gestionstock.repository.achat.ProformaFournisseurRepository;
import itu.org.gestionstock.repository.fournisseur.FournisseurRepository;
import itu.org.gestionstock.repository.auth.UtilisateurRepository;
import itu.org.gestionstock.service.achat.ConsultationProformaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Contrôleur REST pour la gestion des consultations proforma
 */
@RestController
@RequestMapping("/api/consultations-proforma")
@RequiredArgsConstructor
public class ConsultationProformaController {

    private final ConsultationProformaService consultationService;
    private final ConsultationProformaRepository consultationRepository;
    private final ProformaFournisseurRepository proformaRepository;
    private final DemandeAchatRepository demandeAchatRepository;
    private final FournisseurRepository fournisseurRepository;
    private final UtilisateurRepository utilisateurRepository;

    /**
     * Crée une nouvelle consultation proforma
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('ACHETEUR', 'RESP_ACHAT', 'ADMIN')")
    public ResponseEntity<?> creerConsultation(
            @Valid @RequestBody ConsultationProformaCreateDTO dto,
            @AuthenticationPrincipal UserDetails userDetails) {
        try {
            Utilisateur acheteur = utilisateurRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new IllegalStateException("Utilisateur non trouvé"));
            
            DemandeAchat demandeAchat = demandeAchatRepository.findById(dto.getDemandeAchatId())
                .orElseThrow(() -> new IllegalStateException("Demande d'achat non trouvée"));
            
            ConsultationProforma consultation = consultationService.creerConsultation(
                demandeAchat,
                dto.getObjet(),
                dto.getDateLimiteReponse(),
                acheteur
            );
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Consultation créée avec succès");
            response.put("consultationId", consultation.getIdConsultation());
            response.put("numeroConsultation", consultation.getNumeroConsultation());
            
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    /**
     * Récupère une consultation par ID
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ACHETEUR', 'RESP_ACHAT', 'ADMIN', 'FOURNISSEUR')")
    public ResponseEntity<?> getConsultation(@PathVariable Long id) {
        return consultationRepository.findById(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Liste les consultations en cours
     */
    @GetMapping("/en-cours")
    @PreAuthorize("hasAnyRole('ACHETEUR', 'RESP_ACHAT', 'ADMIN')")
    public ResponseEntity<List<ConsultationProforma>> getConsultationsEnCours() {
        return ResponseEntity.ok(consultationRepository.findByStatut("EN_COURS"));
    }

    /**
     * Liste les consultations pour une DA
     */
    @GetMapping("/par-demande/{demandeAchatId}")
    @PreAuthorize("hasAnyRole('ACHETEUR', 'RESP_ACHAT', 'ADMIN')")
    public ResponseEntity<List<ConsultationProforma>> getConsultationsParDA(
            @PathVariable Long demandeAchatId) {
        return ResponseEntity.ok(consultationRepository.findByDemandeAchatIdDemandeAchat(demandeAchatId));
    }

    /**
     * Enregistre un proforma fournisseur
     */
    @PostMapping("/{consultationId}/proformas")
    @PreAuthorize("hasAnyRole('ACHETEUR', 'RESP_ACHAT', 'ADMIN', 'FOURNISSEUR')")
    public ResponseEntity<?> enregistrerProforma(
            @PathVariable Long consultationId,
            @Valid @RequestBody ProformaFournisseurCreateDTO dto,
            @AuthenticationPrincipal UserDetails userDetails) {
        try {
            ConsultationProforma consultation = consultationRepository.findById(consultationId)
                .orElseThrow(() -> new IllegalStateException("Consultation non trouvée"));
            
            Fournisseur fournisseur = fournisseurRepository.findById(dto.getFournisseurId())
                .orElseThrow(() -> new IllegalStateException("Fournisseur non trouvé"));
            
            Utilisateur saisiPar = utilisateurRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new IllegalStateException("Utilisateur non trouvé"));
            
            ProformaFournisseur proforma = consultationService.enregistrerProforma(
                consultation,
                fournisseur,
                dto.getNumeroProforma(),
                dto.getDateValidite(),
                dto.getDelaiLivraison(),
                dto.getConditionsPaiement(),
                dto.getMontantHt(),
                dto.getMontantTva(),
                dto.getMontantTtc(),
                dto.getDevise() != null ? dto.getDevise() : "MGA",
                saisiPar
            );
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Proforma enregistré avec succès");
            response.put("proformaId", proforma.getIdProforma());
            
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    /**
     * Clôture la consultation
     */
    @PostMapping("/{id}/cloturer")
    @PreAuthorize("hasAnyRole('ACHETEUR', 'RESP_ACHAT', 'ADMIN')")
    public ResponseEntity<?> cloturerConsultation(@PathVariable Long id) {
        try {
            ConsultationProforma consultation = consultationRepository.findById(id)
                .orElseThrow(() -> new IllegalStateException("Consultation non trouvée"));
            
            consultation.setStatut("CLOTUREE");
            consultationRepository.save(consultation);
            
            // Recalculer les rangs
            consultationService.recalculerRangs(id);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Consultation clôturée");
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    /**
     * Sélectionne le fournisseur pour la consultation
     */
    @PostMapping("/{id}/selectionner-proforma")
    @PreAuthorize("hasAnyRole('RESP_ACHAT', 'ADMIN')")
    public ResponseEntity<?> selectionnerProforma(
            @PathVariable Long id,
            @RequestBody Map<String, Object> request,
            @AuthenticationPrincipal UserDetails userDetails) {
        try {
            Long proformaId = Long.valueOf(request.get("proformaId").toString());
            String motif = (String) request.get("motif");
            
            Utilisateur validateur = utilisateurRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new IllegalStateException("Utilisateur non trouvé"));
            
            ProformaFournisseur proforma = consultationService.selectionnerProforma(
                proformaId, motif, validateur);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Proforma sélectionné");
            response.put("fournisseur", proforma.getFournisseur().getRaisonSociale());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    /**
     * Récupère les proformas d'une consultation
     */
    @GetMapping("/{id}/proformas")
    @PreAuthorize("hasAnyRole('ACHETEUR', 'RESP_ACHAT', 'ADMIN')")
    public ResponseEntity<?> getProformas(@PathVariable Long id) {
        List<ProformaFournisseur> proformas = proformaRepository
            .findByConsultationOrderByMontant(id);
        return ResponseEntity.ok(proformas);
    }

    /**
     * Annule une consultation
     */
    @PostMapping("/{id}/annuler")
    @PreAuthorize("hasAnyRole('RESP_ACHAT', 'ADMIN')")
    public ResponseEntity<?> annulerConsultation(@PathVariable Long id) {
        try {
            ConsultationProforma consultation = consultationRepository.findById(id)
                .orElseThrow(() -> new IllegalStateException("Consultation non trouvée"));
            
            consultation.setStatut("ANNULEE");
            consultationRepository.save(consultation);
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Consultation annulée"
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }
}
