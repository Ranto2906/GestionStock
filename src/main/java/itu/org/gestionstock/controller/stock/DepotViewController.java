package itu.org.gestionstock.controller.stock;

import itu.org.gestionstock.model.auth.Utilisateur;
import itu.org.gestionstock.model.organisation.Site;
import itu.org.gestionstock.model.stock.Depot;
import itu.org.gestionstock.model.stock.Emplacement;
import itu.org.gestionstock.repository.auth.UtilisateurRepository;
import itu.org.gestionstock.repository.stock.DepotRepository;
import itu.org.gestionstock.repository.stock.EmplacementRepository;
import itu.org.gestionstock.repository.organisation.SiteRepository;
import itu.org.gestionstock.service.auth.AccessFilterService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

/**
 * Contrôleur pour la gestion des dépôts et emplacements
 */
@Controller
@RequestMapping("/depots")
@RequiredArgsConstructor
@Slf4j
public class DepotViewController {

    private final DepotRepository depotRepository;
    private final EmplacementRepository emplacementRepository;
    private final SiteRepository siteRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final AccessFilterService accessFilterService;

    /**
     * Liste des dépôts (filtrés par site de l'utilisateur)
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'RESP_STOCK', 'MAGASINIER', 'DIRECTEUR_FINANCIER')")
    public String listeDepots(Model model) {
        // Dépôts accessibles par l'utilisateur connecté
        List<Depot> depots = accessFilterService.getDepotsAccessibles();

        model.addAttribute("depots", depots);
        model.addAttribute("pageTitle", "Dépôts & Emplacements");
        model.addAttribute("currentPage", "depots");

        return "depots/list";
    }

    /**
     * Formulaire de nouveau dépôt
     */
    @GetMapping("/new")
    @PreAuthorize("hasAnyRole('ADMIN', 'RESP_STOCK')")
    public String formulaireNouveauDepot(Model model) {
        model.addAttribute("depot", new Depot());
        model.addAttribute("sites", siteRepository.findAll());
        model.addAttribute("utilisateurs", utilisateurRepository.findAll());
        model.addAttribute("pageTitle", "Nouveau Dépôt");
        model.addAttribute("currentPage", "depots");

        return "depots/form";
    }

    /**
     * Formulaire de modification de dépôt
     */
    @GetMapping("/{id}/edit")
    @PreAuthorize("hasAnyRole('ADMIN', 'RESP_STOCK')")
    public String formulaireModifierDepot(@PathVariable Long id, Model model) {
        // Vérifier l'accès au dépôt
        if (!accessFilterService.canAccessDepot(id)) {
            throw new SecurityException("Accès non autorisé à ce dépôt");
        }

        Depot depot = depotRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Dépôt non trouvé"));

        model.addAttribute("depot", depot);
        model.addAttribute("sites", siteRepository.findAll());
        model.addAttribute("utilisateurs", utilisateurRepository.findAll());
        model.addAttribute("pageTitle", "Modifier Dépôt");
        model.addAttribute("currentPage", "depots");

        return "depots/form";
    }

    /**
     * Enregistrer un dépôt (création ou modification)
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'RESP_STOCK')")
    public String enregistrerDepot(
            @Valid @ModelAttribute("depot") Depot depot,
            BindingResult result,
            @RequestParam(required = false) Long siteId,
            @RequestParam(required = false) Long responsableId,
            RedirectAttributes redirectAttributes,
            Model model) {

        if (result.hasErrors()) {
            model.addAttribute("sites", siteRepository.findAll());
            model.addAttribute("utilisateurs", utilisateurRepository.findAll());
            return "depots/form";
        }

        try {
            // Lier le site
            if (siteId != null) {
                Site site = siteRepository.findById(siteId).orElse(null);
                depot.setSite(site);
            }

            // Lier le responsable
            if (responsableId != null) {
                Utilisateur responsable = utilisateurRepository.findById(responsableId).orElse(null);
                depot.setResponsable(responsable);
            }

            depotRepository.save(depot);

            redirectAttributes.addFlashAttribute("success",
                    depot.getIdDepot() != null ? "Dépôt modifié avec succès" : "Dépôt créé avec succès");
        } catch (Exception e) {
            log.error("Erreur lors de l'enregistrement du dépôt", e);
            redirectAttributes.addFlashAttribute("error", "Erreur: " + e.getMessage());
        }

        return "redirect:/depots";
    }

    /**
     * Modifier un dépôt existant
     */
    @PostMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RESP_STOCK')")
    public String modifierDepot(
            @PathVariable Long id,
            @Valid @ModelAttribute("depot") Depot depot,
            BindingResult result,
            @RequestParam(required = false) Long siteId,
            @RequestParam(required = false) Long responsableId,
            RedirectAttributes redirectAttributes,
            Model model) {

        if (result.hasErrors()) {
            model.addAttribute("sites", siteRepository.findAll());
            model.addAttribute("utilisateurs", utilisateurRepository.findAll());
            return "depots/form";
        }

        try {
            depot.setIdDepot(id);

            // Lier le site
            if (siteId != null) {
                Site site = siteRepository.findById(siteId).orElse(null);
                depot.setSite(site);
            }

            // Lier le responsable
            if (responsableId != null) {
                Utilisateur responsable = utilisateurRepository.findById(responsableId).orElse(null);
                depot.setResponsable(responsable);
            }

            depotRepository.save(depot);
            redirectAttributes.addFlashAttribute("success", "Dépôt modifié avec succès");
        } catch (Exception e) {
            log.error("Erreur lors de la modification du dépôt", e);
            redirectAttributes.addFlashAttribute("error", "Erreur: " + e.getMessage());
        }

        return "redirect:/depots";
    }

    /**
     * Supprimer un dépôt
     */
    @PostMapping("/delete")
    @PreAuthorize("hasRole('ADMIN')")
    public String supprimerDepot(@RequestParam Long id, RedirectAttributes redirectAttributes) {
        try {
            Depot depot = depotRepository.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("Dépôt non trouvé"));

            // Supprimer d'abord les emplacements associés
            List<Emplacement> emplacements = emplacementRepository.findByDepot(depot);
            emplacementRepository.deleteAll(emplacements);

            depotRepository.delete(depot);
            redirectAttributes.addFlashAttribute("success", "Dépôt supprimé avec succès");
        } catch (Exception e) {
            log.error("Erreur lors de la suppression du dépôt", e);
            redirectAttributes.addFlashAttribute("error", "Erreur: " + e.getMessage());
        }

        return "redirect:/depots";
    }

    /**
     * Détail d'un dépôt avec ses emplacements
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RESP_STOCK', 'MAGASINIER', 'DIRECTEUR_FINANCIER')")
    public String detailDepot(@PathVariable Long id, Model model) {
        // Vérifier l'accès au dépôt
        if (!accessFilterService.canAccessDepot(id)) {
            throw new SecurityException("Accès non autorisé à ce dépôt");
        }

        Depot depot = depotRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Dépôt non trouvé"));

        List<Emplacement> emplacements = emplacementRepository.findByDepot(depot);

        model.addAttribute("depot", depot);
        model.addAttribute("emplacements", emplacements);
        model.addAttribute("pageTitle", "Dépôt " + depot.getNom());
        model.addAttribute("currentPage", "depots");

        return "depots/detail";
    }

    // ==================== EMPLACEMENTS ====================

    /**
     * Formulaire de nouvel emplacement
     */
    @GetMapping("/{depotId}/emplacements/nouveau")
    @PreAuthorize("hasAnyRole('ADMIN', 'RESP_STOCK')")
    public String formulaireNouvelEmplacement(@PathVariable Long depotId, Model model) {
        // Vérifier l'accès au dépôt
        if (!accessFilterService.canAccessDepot(depotId)) {
            throw new SecurityException("Accès non autorisé à ce dépôt");
        }

        Depot depot = depotRepository.findById(depotId)
                .orElseThrow(() -> new IllegalArgumentException("Dépôt non trouvé"));

        model.addAttribute("emplacement", new Emplacement());
        model.addAttribute("depot", depot);
        model.addAttribute("pageTitle", "Nouvel Emplacement - " + depot.getNom());
        model.addAttribute("currentPage", "depots");

        return "depots/emplacement-form";
    }

    /**
     * Enregistrer un emplacement
     */
    @PostMapping("/{depotId}/emplacements")
    @PreAuthorize("hasAnyRole('ADMIN', 'RESP_STOCK')")
    public String enregistrerEmplacement(
            @PathVariable Long depotId,
            @Valid @ModelAttribute("emplacement") Emplacement emplacement,
            BindingResult result,
            RedirectAttributes redirectAttributes,
            Model model) {

        // Vérifier l'accès au dépôt
        if (!accessFilterService.canAccessDepot(depotId)) {
            throw new SecurityException("Accès non autorisé à ce dépôt");
        }

        Depot depot = depotRepository.findById(depotId)
                .orElseThrow(() -> new IllegalArgumentException("Dépôt non trouvé"));

        if (result.hasErrors()) {
            model.addAttribute("depot", depot);
            return "depots/emplacement-form";
        }

        try {
            emplacement.setDepot(depot);
            emplacementRepository.save(emplacement);

            redirectAttributes.addFlashAttribute("success", "Emplacement créé avec succès");
        } catch (Exception e) {
            log.error("Erreur lors de l'enregistrement de l'emplacement", e);
            redirectAttributes.addFlashAttribute("error", "Erreur: " + e.getMessage());
        }

        return "redirect:/depots/" + depotId;
    }

    /**
     * Supprimer un emplacement
     */
    @PostMapping("/{depotId}/emplacements/{id}/supprimer")
    @PreAuthorize("hasRole('ADMIN')")
    public String supprimerEmplacement(
            @PathVariable Long depotId,
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {
        try {
            emplacementRepository.deleteById(id);
            redirectAttributes.addFlashAttribute("success", "Emplacement supprimé avec succès");
        } catch (Exception e) {
            log.error("Erreur lors de la suppression de l'emplacement", e);
            redirectAttributes.addFlashAttribute("error", "Impossible de supprimer cet emplacement (stock lié)");
        }

        return "redirect:/depots/" + depotId;
    }
}
