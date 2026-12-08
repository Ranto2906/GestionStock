package itu.org.gestionstock.controller.achat;

import itu.org.gestionstock.model.achat.ConsultationProforma;
import itu.org.gestionstock.model.achat.DemandeAchat;
import itu.org.gestionstock.model.achat.ProformaFournisseur;
import itu.org.gestionstock.model.auth.Utilisateur;
import itu.org.gestionstock.repository.achat.ConsultationProformaRepository;
import itu.org.gestionstock.repository.achat.DemandeAchatRepository;
import itu.org.gestionstock.repository.achat.ProformaFournisseurRepository;
import itu.org.gestionstock.repository.fournisseur.FournisseurRepository;
import itu.org.gestionstock.repository.auth.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Contrôleur MVC pour les Consultations Proforma
 * Gère les vues Thymeleaf
 */
@Controller
@RequestMapping("/consultations-proforma")
@RequiredArgsConstructor
public class ConsultationProformaViewController {

    private final ConsultationProformaRepository consultationRepository;
    private final DemandeAchatRepository demandeAchatRepository;
    private final FournisseurRepository fournisseurRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final ProformaFournisseurRepository proformaRepository;

    /**
     * Liste des consultations proforma avec filtres
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('ACHETEUR', 'RESP_ACHAT', 'DIRECTEUR_ACHATS', 'DIRECTEUR_FINANCIER', 'DIRECTEUR_GENERAL', 'ADMIN')")
    public String list(
            @RequestParam(required = false) String statut,
            @RequestParam(required = false) Long demandeId,
            @RequestParam(required = false) LocalDate dateDebut,
            @RequestParam(required = false) LocalDate dateFin,
            Model model) {

        List<ConsultationProforma> consultations = consultationRepository.findAll();

        // Appliquer les filtres
        if (statut != null && !statut.isEmpty()) {
            consultations = consultations.stream()
                    .filter(c -> statut.equals(c.getStatut()))
                    .collect(Collectors.toList());
        }
        if (demandeId != null) {
            consultations = consultations.stream()
                    .filter(c -> c.getDemandeAchat() != null && 
                            c.getDemandeAchat().getIdDemandeAchat().equals(demandeId))
                    .collect(Collectors.toList());
        }

        // Statistiques
        Map<String, Object> stats = new HashMap<>();
        List<ConsultationProforma> allConsultations = consultationRepository.findAll();
        stats.put("total", allConsultations.size());
        stats.put("enCours", allConsultations.stream()
                .filter(c -> "EN_COURS".equals(c.getStatut())).count());
        stats.put("terminees", allConsultations.stream()
                .filter(c -> "TERMINEE".equals(c.getStatut())).count());
        stats.put("annulees", allConsultations.stream()
                .filter(c -> "ANNULEE".equals(c.getStatut())).count());

        model.addAttribute("consultations", consultations);
        model.addAttribute("stats", stats);
        model.addAttribute("demandes", demandeAchatRepository.findAll());
        model.addAttribute("fournisseurs", fournisseurRepository.findAll());

        return "consultations-proforma/list";
    }

    /**
     * Formulaire de création d'une nouvelle consultation proforma
     */
    @GetMapping("/nouvelle")
    @PreAuthorize("hasAnyRole('ACHETEUR', 'RESP_ACHAT', 'DIRECTEUR_ACHATS', 'ADMIN')")
    public String showCreateForm(Model model) {
        model.addAttribute("consultation", new ConsultationProforma());
        model.addAttribute("demandes", demandeAchatRepository.findAll().stream()
                .filter(d -> "VALIDEE".equals(d.getStatut()) || "APPROUVEE".equals(d.getStatut()))
                .collect(Collectors.toList()));
        model.addAttribute("fournisseurs", fournisseurRepository.findAll().stream()
                .filter(f -> Boolean.TRUE.equals(f.getActif()))
                .collect(Collectors.toList()));
        return "consultations-proforma/form";
    }

    /**
     * Traitement de la création d'une consultation proforma
     */
    @PostMapping("/creer")
    @PreAuthorize("hasAnyRole('ACHETEUR', 'RESP_ACHAT', 'DIRECTEUR_ACHATS', 'ADMIN')")
    public String create(
            @RequestParam Long demandeAchatId,
            @RequestParam String objet,
            @RequestParam LocalDate dateLimiteReponse,
            @RequestParam(required = false) List<Long> fournisseurIds,
            @AuthenticationPrincipal UserDetails userDetails,
            RedirectAttributes redirectAttributes) {
        
        try {
            // Récupérer l'utilisateur connecté
            Utilisateur currentUser = utilisateurRepository.findByUsername(userDetails.getUsername())
                    .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
            
            DemandeAchat demandeAchat = demandeAchatRepository.findById(demandeAchatId)
                    .orElseThrow(() -> new RuntimeException("Demande d'achat non trouvée"));
            
            // Générer un numéro de consultation
            String numeroConsultation = "CP-" + System.currentTimeMillis();
            
            ConsultationProforma consultation = ConsultationProforma.builder()
                    .numeroConsultation(numeroConsultation)
                    .objet(objet)
                    .dateLimiteReponse(dateLimiteReponse)
                    .demandeAchat(demandeAchat)
                    .createur(currentUser)
                    .nbFournisseursConsultes(fournisseurIds != null ? fournisseurIds.size() : 0)
                    .statut("EN_COURS")
                    .build();
            
            consultationRepository.save(consultation);
            
            redirectAttributes.addFlashAttribute("success", "Consultation proforma créée avec succès");
            return "redirect:/consultations-proforma";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur lors de la création: " + e.getMessage());
            return "redirect:/consultations-proforma/nouvelle";
        }
    }

    /**
     * Détails d'une consultation proforma
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ACHETEUR', 'RESP_ACHAT', 'DIRECTEUR_ACHATS', 'DIRECTEUR_FINANCIER', 'DIRECTEUR_GENERAL', 'ADMIN')")
    public String details(@PathVariable Long id, Model model) {
        ConsultationProforma consultation = consultationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Consultation non trouvée"));
        
        // Charger les proformas de cette consultation (triés par montant)
        List<ProformaFournisseur> proformas = proformaRepository.findByConsultationOrderByMontant(id);
        
        model.addAttribute("consultation", consultation);
        model.addAttribute("proformas", proformas);
        return "consultations-proforma/details";
    }

    /**
     * Formulaire de modification
     */
    @GetMapping("/{id}/modifier")
    @PreAuthorize("hasAnyRole('ACHETEUR', 'RESP_ACHAT', 'DIRECTEUR_ACHATS', 'ADMIN')")
    public String showEditForm(@PathVariable Long id, Model model) {
        ConsultationProforma consultation = consultationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Consultation non trouvée"));
        model.addAttribute("consultation", consultation);
        model.addAttribute("demandes", demandeAchatRepository.findAll());
        model.addAttribute("fournisseurs", fournisseurRepository.findAll().stream()
                .filter(f -> Boolean.TRUE.equals(f.getActif()))
                .collect(Collectors.toList()));
        return "consultations-proforma/form";
    }

    /**
     * Comparatif des proformas d'une consultation
     */
    @GetMapping("/{id}/comparatif")
    @PreAuthorize("hasAnyRole('ACHETEUR', 'RESP_ACHAT', 'DIRECTEUR_ACHATS', 'DIRECTEUR_FINANCIER', 'DIRECTEUR_GENERAL', 'ADMIN')")
    public String comparatif(@PathVariable Long id, Model model) {
        ConsultationProforma consultation = consultationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Consultation non trouvée"));
        
        List<ProformaFournisseur> proformas = proformaRepository.findByConsultationOrderByMontant(id);
        
        model.addAttribute("consultation", consultation);
        model.addAttribute("proformas", proformas);
        
        return "consultations-proforma/comparatif";
    }

    /**
     * Clôturer une consultation
     */
    @PostMapping("/{id}/cloturer")
    @PreAuthorize("hasAnyRole('RESP_ACHAT', 'DIRECTEUR_ACHATS', 'ADMIN')")
    public String cloturer(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            ConsultationProforma consultation = consultationRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Consultation non trouvée"));
            
            // Vérifier qu'il y a au moins un proforma
            List<ProformaFournisseur> proformas = proformaRepository.findByConsultationOrderByMontant(id);
            if (proformas.isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "Impossible de clôturer: aucun proforma reçu");
                return "redirect:/consultations-proforma/" + id;
            }
            
            // Calculer les rangs et identifier le moins-disant
            int rang = 1;
            for (ProformaFournisseur proforma : proformas) {
                proforma.setRangPrix(rang);
                proforma.setEstMoinsDisant(rang == 1);
                proformaRepository.save(proforma);
                rang++;
            }
            
            consultation.setStatut("CLOTUREE");
            consultation.setClosedAt(java.time.LocalDateTime.now());
            consultation.setNbReponsesRecues(proformas.size());
            consultationRepository.save(consultation);
            
            String moinsDisant = proformas.get(0).getFournisseur().getRaisonSociale();
            redirectAttributes.addFlashAttribute("success", "Consultation clôturée avec succès. Moins-disant: " + moinsDisant);
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur: " + e.getMessage());
        }
        return "redirect:/consultations-proforma/" + id;
    }

    /**
     * Annuler une consultation
     */
    @PostMapping("/{id}/annuler")
    @PreAuthorize("hasAnyRole('RESP_ACHAT', 'DIRECTEUR_ACHATS', 'ADMIN')")
    public String annuler(@PathVariable Long id, 
                          @RequestParam String motifAnnulation,
                          RedirectAttributes redirectAttributes) {
        try {
            ConsultationProforma consultation = consultationRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Consultation non trouvée"));
            
            consultation.setStatut("ANNULEE");
            consultation.setSelectionJustification("ANNULATION: " + motifAnnulation);
            consultationRepository.save(consultation);
            
            redirectAttributes.addFlashAttribute("success", "Consultation annulée");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur: " + e.getMessage());
        }
        return "redirect:/consultations-proforma/" + id;
    }
}
