package itu.org.gestionstock.controller.stock;

import itu.org.gestionstock.dto.stock.RapportValorisationDTO;
import itu.org.gestionstock.model.stock.EcartValorisation;
import itu.org.gestionstock.model.stock.ControleMouvementRetrodate;
import itu.org.gestionstock.model.auth.Utilisateur;
import itu.org.gestionstock.service.stock.RapportValorisationService;
import itu.org.gestionstock.service.stock.ControleMouvementRetrodateService;
import itu.org.gestionstock.service.stock.DepotService;
import itu.org.gestionstock.repository.auth.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.YearMonth;
import java.util.List;
import java.util.stream.IntStream;

/**
 * Contrôleur pour les rapports de valorisation et le contrôle des mouvements
 * rétrodatés
 */
@Controller
@RequestMapping("/stocks/rapports")
@RequiredArgsConstructor
@Slf4j
public class RapportValorisationController {

    private final RapportValorisationService rapportValorisationService;
    private final ControleMouvementRetrodateService controleMouvementService;
    private final DepotService depotService;
    private final UtilisateurRepository utilisateurRepository;

    // ==================== RAPPORT DE VALORISATION ====================

    /**
     * Page principale des rapports
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('DIRECTEUR_FINANCIER', 'RESP_STOCK', 'RESP_DEPOT', 'ADMIN')")
    public String pageRapports(Model model) {
        model.addAttribute("pageTitle", "Rapports Stock");
        model.addAttribute("currentPage", "stocks-rapports");

        // Statistiques rapides
        YearMonth currentMonth = YearMonth.now();
        model.addAttribute("moisCourant", currentMonth.getMonthValue());
        model.addAttribute("anneeCourante", currentMonth.getYear());

        // Période courante formatée
        java.time.format.DateTimeFormatter formatter = java.time.format.DateTimeFormatter.ofPattern("MMMM yyyy",
                java.util.Locale.FRENCH);
        model.addAttribute("periodeCourante", currentMonth.atDay(1).format(formatter));

        // Demandes en attente
        Long demandesEnAttente = controleMouvementService.countDemandesEnAttente();
        model.addAttribute("demandesEnAttente", demandesEnAttente);

        return "stocks/rapports/index";
    }

    /**
     * Rapport de valorisation mensuelle
     */
    @GetMapping("/valorisation")
    @PreAuthorize("hasAnyRole('DIRECTEUR_FINANCIER', 'RESP_STOCK', 'ADMIN')")
    public String rapportValorisation(
            @RequestParam(required = false) Integer mois,
            @RequestParam(required = false) Integer annee,
            @RequestParam(required = false) Long depotId,
            Model model) {

        YearMonth currentMonth = YearMonth.now();
        if (mois == null)
            mois = currentMonth.getMonthValue();
        if (annee == null)
            annee = currentMonth.getYear();

        RapportValorisationDTO rapport = rapportValorisationService
                .genererRapportValorisation(mois, annee, depotId);

        model.addAttribute("rapport", rapport);
        model.addAttribute("mois", mois);
        model.addAttribute("annee", annee);
        model.addAttribute("depotId", depotId);
        model.addAttribute("depots", depotService.findAll());
        model.addAttribute("annees", IntStream.rangeClosed(annee - 2, annee + 1).toArray());
        model.addAttribute("nomsMois", java.util.List.of("", "Janvier", "Février", "Mars", "Avril", "Mai", "Juin",
                "Juillet", "Août", "Septembre", "Octobre", "Novembre", "Décembre"));
        model.addAttribute("pageTitle", "Rapport Valorisation - " + mois + "/" + annee);
        model.addAttribute("currentPage", "stock-rapport-valorisation");

        return "stocks/rapports/valorisation";
    }

    /**
     * Rapport des variations de coût
     */
    @GetMapping("/variations-cout")
    @PreAuthorize("hasAnyRole('DIRECTEUR_FINANCIER', 'RESP_STOCK', 'ADMIN')")
    public String rapportVariationsCout(
            @RequestParam(required = false) Integer mois,
            @RequestParam(required = false) Integer annee,
            Model model) {

        YearMonth currentMonth = YearMonth.now();
        if (mois == null)
            mois = currentMonth.getMonthValue();
        if (annee == null)
            annee = currentMonth.getYear();

        List<EcartValorisation> variations = rapportValorisationService
                .getVariationsCoutSignificatives(mois, annee);

        model.addAttribute("variations", variations);
        model.addAttribute("mois", mois);
        model.addAttribute("annee", annee);
        model.addAttribute("annees", IntStream.rangeClosed(annee - 2, annee + 1).toArray());
        model.addAttribute("nomsMois", java.util.List.of("", "Janvier", "Février", "Mars", "Avril", "Mai", "Juin",
                "Juillet", "Août", "Septembre", "Octobre", "Novembre", "Décembre"));
        model.addAttribute("pageTitle", "Variations de Coût - " + mois + "/" + annee);
        model.addAttribute("currentPage", "stock-variations-cout");

        return "stocks/rapports/variations-cout";
    }

    /**
     * Rapport des écarts significatifs
     */
    @GetMapping("/ecarts")
    @PreAuthorize("hasAnyRole('DIRECTEUR_FINANCIER', 'RESP_STOCK', 'ADMIN')")
    public String rapportEcarts(
            @RequestParam(required = false) Integer mois,
            @RequestParam(required = false) Integer annee,
            Model model) {

        YearMonth currentMonth = YearMonth.now();
        if (mois == null)
            mois = currentMonth.getMonthValue();
        if (annee == null)
            annee = currentMonth.getYear();

        List<EcartValorisation> ecarts = rapportValorisationService
                .getEcartsSignificatifs(mois, annee);

        model.addAttribute("ecarts", ecarts);
        model.addAttribute("mois", mois);
        model.addAttribute("annee", annee);
        model.addAttribute("annees", IntStream.rangeClosed(annee - 2, annee + 1).toArray());
        model.addAttribute("nomsMois", java.util.List.of("", "Janvier", "Février", "Mars", "Avril", "Mai", "Juin",
                "Juillet", "Août", "Septembre", "Octobre", "Novembre", "Décembre"));
        model.addAttribute("pageTitle", "Écarts de Valorisation - " + mois + "/" + annee);
        model.addAttribute("currentPage", "stock-ecarts");

        return "stocks/rapports/ecarts";
    }

    /**
     * Historique des écarts pour un article
     */
    @GetMapping("/ecarts/article/{id}")
    @PreAuthorize("hasAnyRole('DIRECTEUR_FINANCIER', 'RESP_STOCK', 'ADMIN')")
    public String historiqueEcartsArticle(@PathVariable Long id, Model model) {
        List<EcartValorisation> historique = rapportValorisationService.getHistoriqueEcarts(id);

        model.addAttribute("historique", historique);
        model.addAttribute("articleId", id);
        model.addAttribute("pageTitle", "Historique Écarts Article");
        model.addAttribute("currentPage", "stock-ecarts-article");

        return "stocks/rapports/historique-ecarts";
    }

    // ==================== MOUVEMENTS RÉTRODATÉS ====================

    /**
     * Liste des demandes de mouvements rétrodatés
     */
    @GetMapping("/mouvements-retrodates")
    @PreAuthorize("hasAnyRole('DIRECTEUR_FINANCIER', 'RESP_STOCK', 'ADMIN')")
    public String listeMouvementsRetrodates(
            @RequestParam(required = false, defaultValue = "EN_ATTENTE") String statut,
            Model model) {

        List<ControleMouvementRetrodate> demandes;
        if ("EN_ATTENTE".equals(statut)) {
            demandes = controleMouvementService.getDemandesEnAttente();
        } else {
            demandes = controleMouvementService.getDemandesPeriodeCloturee();
        }

        model.addAttribute("demandes", demandes);
        model.addAttribute("statut", statut);
        model.addAttribute("nbEnAttente", controleMouvementService.countDemandesEnAttente());
        model.addAttribute("pageTitle", "Mouvements Rétrodatés");
        model.addAttribute("currentPage", "stock-mouvements-retrodates");

        return "stocks/rapports/mouvements-retrodates";
    }

    /**
     * Approuver une demande de mouvement rétrodaté
     */
    @PostMapping("/mouvements-retrodates/{id}/approuver")
    @PreAuthorize("hasAnyRole('DIRECTEUR_FINANCIER', 'ADMIN')")
    public String approuverMouvementRetrodate(
            @PathVariable Long id,
            @RequestParam(required = false) String commentaire,
            @AuthenticationPrincipal UserDetails userDetails,
            RedirectAttributes redirectAttributes) {

        try {
            Utilisateur validateur = utilisateurRepository.findByUsername(userDetails.getUsername())
                    .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

            controleMouvementService.approuver(id, validateur, commentaire);
            redirectAttributes.addFlashAttribute("success", "Demande approuvée avec succès");
        } catch (Exception e) {
            log.error("Erreur lors de l'approbation", e);
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/stocks/rapports/mouvements-retrodates";
    }

    /**
     * Rejeter une demande de mouvement rétrodaté
     */
    @PostMapping("/mouvements-retrodates/{id}/rejeter")
    @PreAuthorize("hasAnyRole('DIRECTEUR_FINANCIER', 'ADMIN')")
    public String rejeterMouvementRetrodate(
            @PathVariable Long id,
            @RequestParam String motif,
            @AuthenticationPrincipal UserDetails userDetails,
            RedirectAttributes redirectAttributes) {

        try {
            Utilisateur validateur = utilisateurRepository.findByUsername(userDetails.getUsername())
                    .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

            controleMouvementService.rejeter(id, validateur, motif);
            redirectAttributes.addFlashAttribute("success", "Demande rejetée");
        } catch (Exception e) {
            log.error("Erreur lors du rejet", e);
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/stocks/rapports/mouvements-retrodates";
    }

    // ==================== ENREGISTREMENT DES ÉCARTS ====================

    /**
     * Déclenche l'enregistrement des écarts pour une période
     */
    @PostMapping("/ecarts/enregistrer")
    @PreAuthorize("hasAnyRole('DIRECTEUR_FINANCIER', 'ADMIN')")
    public String enregistrerEcarts(
            @RequestParam Integer mois,
            @RequestParam Integer annee,
            @AuthenticationPrincipal UserDetails userDetails,
            RedirectAttributes redirectAttributes) {

        try {
            Utilisateur utilisateur = utilisateurRepository.findByUsername(userDetails.getUsername())
                    .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

            rapportValorisationService.enregistrerEcartsValorisation(mois, annee, utilisateur);
            redirectAttributes.addFlashAttribute("success",
                    "Écarts enregistrés pour " + mois + "/" + annee);
        } catch (Exception e) {
            log.error("Erreur lors de l'enregistrement des écarts", e);
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/stocks/rapports/ecarts?mois=" + mois + "&annee=" + annee;
    }

    // ==================== EXPORT ====================

    /**
     * Export du rapport de valorisation en Excel
     */
    @GetMapping("/valorisation/export")
    @PreAuthorize("hasAnyRole('DIRECTEUR_FINANCIER', 'RESP_STOCK', 'ADMIN')")
    @ResponseBody
    public String exportRapportValorisation(
            @RequestParam Integer mois,
            @RequestParam Integer annee,
            @RequestParam(required = false) Long depotId) {
        // TODO: Implémenter l'export Excel
        return "Export non implémenté";
    }
}
