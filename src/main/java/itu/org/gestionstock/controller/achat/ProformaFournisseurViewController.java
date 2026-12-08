package itu.org.gestionstock.controller.achat;

import itu.org.gestionstock.model.achat.ConsultationProforma;
import itu.org.gestionstock.model.achat.ProformaFournisseur;
import itu.org.gestionstock.model.auth.Utilisateur;
import itu.org.gestionstock.model.fournisseur.Fournisseur;
import itu.org.gestionstock.repository.achat.ConsultationProformaRepository;
import itu.org.gestionstock.repository.achat.ProformaFournisseurRepository;
import itu.org.gestionstock.repository.auth.UtilisateurRepository;
import itu.org.gestionstock.repository.fournisseur.FournisseurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Contrôleur MVC pour les Proformas Fournisseur
 */
@Controller
@RequestMapping("/consultations-proforma/{consultationId}/proformas")
@RequiredArgsConstructor
public class ProformaFournisseurViewController {

    private final ConsultationProformaRepository consultationRepository;
    private final ProformaFournisseurRepository proformaRepository;
    private final FournisseurRepository fournisseurRepository;
    private final UtilisateurRepository utilisateurRepository;

    /**
     * Liste des proformas d'une consultation
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('ACHETEUR', 'RESP_ACHAT', 'DIRECTEUR_ACHATS', 'DIRECTEUR_FINANCIER', 'DIRECTEUR_GENERAL', 'ADMIN')")
    public String list(@PathVariable Long consultationId, Model model) {
        ConsultationProforma consultation = consultationRepository.findById(consultationId)
                .orElseThrow(() -> new RuntimeException("Consultation non trouvée"));
        
        List<ProformaFournisseur> proformas = proformaRepository.findByConsultationOrderByMontant(consultationId);
        
        model.addAttribute("consultation", consultation);
        model.addAttribute("proformas", proformas);
        
        return "proformas/list";
    }

    /**
     * Formulaire de création d'un proforma
     */
    @GetMapping("/nouveau")
    @PreAuthorize("hasAnyRole('ACHETEUR', 'RESP_ACHAT', 'DIRECTEUR_ACHATS', 'ADMIN')")
    public String showCreateForm(@PathVariable Long consultationId, Model model) {
        ConsultationProforma consultation = consultationRepository.findById(consultationId)
                .orElseThrow(() -> new RuntimeException("Consultation non trouvée"));
        
        // Vérifier que la consultation est en cours
        if (!"EN_COURS".equals(consultation.getStatut())) {
            return "redirect:/consultations-proforma/" + consultationId + "?error=Consultation non modifiable";
        }
        
        // Récupérer les fournisseurs actifs qui n'ont pas encore soumis de proforma
        List<ProformaFournisseur> proformasExistants = proformaRepository.findByConsultationIdConsultation(consultationId);
        List<Long> fournisseursDejaConsultes = proformasExistants.stream()
                .map(p -> p.getFournisseur().getIdFournisseur())
                .toList();
        
        List<Fournisseur> fournisseursDisponibles = fournisseurRepository.findAll().stream()
                .filter(f -> Boolean.TRUE.equals(f.getActif()))
                .filter(f -> !fournisseursDejaConsultes.contains(f.getIdFournisseur()))
                .toList();
        
        model.addAttribute("consultation", consultation);
        model.addAttribute("fournisseurs", fournisseursDisponibles);
        model.addAttribute("proforma", new ProformaFournisseur());
        
        return "proformas/form";
    }

    /**
     * Création d'un proforma
     */
    @PostMapping("/creer")
    @PreAuthorize("hasAnyRole('ACHETEUR', 'RESP_ACHAT', 'DIRECTEUR_ACHATS', 'ADMIN')")
    public String create(
            @PathVariable Long consultationId,
            @RequestParam Long fournisseurId,
            @RequestParam String numeroProforma,
            @RequestParam LocalDate dateValidite,
            @RequestParam Integer delaiLivraison,
            @RequestParam(required = false) String conditionsPaiement,
            @RequestParam(required = false) BigDecimal montantHt,
            @RequestParam(required = false) BigDecimal montantTva,
            @RequestParam BigDecimal montantTtc,
            @RequestParam(required = false, defaultValue = "MGA") String devise,
            @RequestParam(required = false) String commentaire,
            @AuthenticationPrincipal UserDetails userDetails,
            RedirectAttributes redirectAttributes) {
        
        try {
            ConsultationProforma consultation = consultationRepository.findById(consultationId)
                    .orElseThrow(() -> new RuntimeException("Consultation non trouvée"));
            
            if (!"EN_COURS".equals(consultation.getStatut())) {
                redirectAttributes.addFlashAttribute("error", "La consultation n'est plus modifiable");
                return "redirect:/consultations-proforma/" + consultationId;
            }
            
            Fournisseur fournisseur = fournisseurRepository.findById(fournisseurId)
                    .orElseThrow(() -> new RuntimeException("Fournisseur non trouvé"));
            
            Utilisateur currentUser = utilisateurRepository.findByUsername(userDetails.getUsername())
                    .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
            
            // Vérifier qu'il n'y a pas déjà un proforma pour ce fournisseur
            if (proformaRepository.findByConsultationIdConsultationAndFournisseurIdFournisseur(
                    consultationId, fournisseurId).isPresent()) {
                redirectAttributes.addFlashAttribute("error", "Un proforma existe déjà pour ce fournisseur");
                return "redirect:/consultations-proforma/" + consultationId + "/proformas/nouveau";
            }
            
            // Générer référence interne
            String referenceInterne = "PF-" + System.currentTimeMillis();
            
            ProformaFournisseur proforma = ProformaFournisseur.builder()
                    .consultation(consultation)
                    .fournisseur(fournisseur)
                    .numeroProforma(numeroProforma)
                    .referenceInterne(referenceInterne)
                    .dateProforma(LocalDate.now())
                    .dateValidite(dateValidite)
                    .delaiLivraisonJours(delaiLivraison)
                    .conditionsPaiement(conditionsPaiement)
                    .montantHt(montantHt)
                    .montantTva(montantTva)
                    .montantTtc(montantTtc)
                    .devise(devise)
                    .commentaire(commentaire)
                    .saisiPar(currentUser)
                    .statut("RECU")
                    .build();
            
            proformaRepository.save(proforma);
            
            // Mettre à jour le compteur de réponses
            consultation.setNbReponsesRecues(consultation.getNbReponsesRecues() + 1);
            consultationRepository.save(consultation);
            
            // Recalculer le moins-disant
            recalculerMoinsDisant(consultationId);
            
            redirectAttributes.addFlashAttribute("success", "Proforma enregistré avec succès");
            return "redirect:/consultations-proforma/" + consultationId;
            
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur: " + e.getMessage());
            return "redirect:/consultations-proforma/" + consultationId + "/proformas/nouveau";
        }
    }

    /**
     * Détails d'un proforma
     */
    @GetMapping("/{proformaId}")
    @PreAuthorize("hasAnyRole('ACHETEUR', 'RESP_ACHAT', 'DIRECTEUR_ACHATS', 'DIRECTEUR_FINANCIER', 'DIRECTEUR_GENERAL', 'ADMIN')")
    public String details(@PathVariable Long consultationId, @PathVariable Long proformaId, Model model) {
        ConsultationProforma consultation = consultationRepository.findById(consultationId)
                .orElseThrow(() -> new RuntimeException("Consultation non trouvée"));
        
        ProformaFournisseur proforma = proformaRepository.findById(proformaId)
                .orElseThrow(() -> new RuntimeException("Proforma non trouvé"));
        
        model.addAttribute("consultation", consultation);
        model.addAttribute("proforma", proforma);
        
        return "proformas/details";
    }

    /**
     * Sélectionner un proforma (pour créer le BC)
     */
    @PostMapping("/{proformaId}/selectionner")
    @PreAuthorize("hasAnyRole('RESP_ACHAT', 'DIRECTEUR_ACHATS', 'ADMIN')")
    public String selectionner(
            @PathVariable Long consultationId,
            @PathVariable Long proformaId,
            @RequestParam(required = false) String justification,
            RedirectAttributes redirectAttributes) {
        
        try {
            ProformaFournisseur proforma = proformaRepository.findById(proformaId)
                    .orElseThrow(() -> new RuntimeException("Proforma non trouvé"));
            
            // Si ce n'est pas le moins-disant, justification obligatoire
            if (!Boolean.TRUE.equals(proforma.getEstMoinsDisant()) && 
                (justification == null || justification.isBlank())) {
                redirectAttributes.addFlashAttribute("error", 
                    "Une justification est obligatoire pour sélectionner un proforma qui n'est pas le moins-disant");
                return "redirect:/consultations-proforma/" + consultationId;
            }
            
            // Désélectionner tous les autres proformas
            List<ProformaFournisseur> autresProformas = proformaRepository.findByConsultationIdConsultation(consultationId);
            for (ProformaFournisseur p : autresProformas) {
                if (!p.getIdProforma().equals(proformaId)) {
                    p.setEstSelectionne(false);
                    p.setStatut("REJETE");
                    proformaRepository.save(p);
                }
            }
            
            // Sélectionner ce proforma
            proforma.setEstSelectionne(true);
            proforma.setStatut("SELECTIONNE");
            proforma.setMotifSelection(justification);
            proformaRepository.save(proforma);
            
            // Mettre à jour la consultation
            ConsultationProforma consultation = proforma.getConsultation();
            consultation.setStatut("VALIDEE");
            if (!Boolean.TRUE.equals(proforma.getEstMoinsDisant())) {
                consultation.setSelectionJustification(justification);
            }
            consultationRepository.save(consultation);
            
            redirectAttributes.addFlashAttribute("success", 
                "Proforma sélectionné. Vous pouvez maintenant créer le bon de commande.");
            return "redirect:/consultations-proforma/" + consultationId;
            
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur: " + e.getMessage());
            return "redirect:/consultations-proforma/" + consultationId;
        }
    }

    /**
     * Recalcule le moins-disant parmi les proformas
     */
    private void recalculerMoinsDisant(Long consultationId) {
        List<ProformaFournisseur> proformas = proformaRepository.findByConsultationOrderByMontant(consultationId);
        
        int rang = 1;
        for (ProformaFournisseur p : proformas) {
            p.setRangPrix(rang);
            p.setEstMoinsDisant(rang == 1);
            proformaRepository.save(p);
            rang++;
        }
    }
}
