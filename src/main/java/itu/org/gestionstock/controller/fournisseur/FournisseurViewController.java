package itu.org.gestionstock.controller.fournisseur;

import itu.org.gestionstock.model.fournisseur.Fournisseur;
import itu.org.gestionstock.repository.fournisseur.FournisseurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Contrôleur MVC pour les Fournisseurs
 * Gère les vues Thymeleaf pour le CRUD des fournisseurs
 */
@Controller
@RequestMapping("/fournisseurs")
@RequiredArgsConstructor
public class FournisseurViewController {

    private final FournisseurRepository fournisseurRepository;

    /**
     * Liste des fournisseurs avec filtres
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('ACHETEUR', 'RESP_ACHAT', 'DIRECTEUR_FINANCIER', 'DIRECTEUR_GENERAL', 'ADMIN')")
    public String list(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) Boolean actif,
            Model model) {

        List<Fournisseur> fournisseurs = fournisseurRepository.findAll();

        // Appliquer les filtres
        if (search != null && !search.isEmpty()) {
            String searchLower = search.toLowerCase();
            fournisseurs = fournisseurs.stream()
                    .filter(f -> (f.getRaisonSociale() != null && f.getRaisonSociale().toLowerCase().contains(searchLower)) ||
                            (f.getCodeFournisseur() != null && f.getCodeFournisseur().toLowerCase().contains(searchLower)))
                    .collect(Collectors.toList());
        }
        if (type != null && !type.isEmpty()) {
            fournisseurs = fournisseurs.stream()
                    .filter(f -> type.equals(f.getTypeFournisseur()))
                    .collect(Collectors.toList());
        }
        if (actif != null) {
            fournisseurs = fournisseurs.stream()
                    .filter(f -> actif.equals(f.getActif()))
                    .collect(Collectors.toList());
        }

        // Statistiques
        Map<String, Object> stats = new HashMap<>();
        List<Fournisseur> allFournisseurs = fournisseurRepository.findAll();
        stats.put("total", allFournisseurs.size());
        stats.put("actifs", allFournisseurs.stream().filter(f -> Boolean.TRUE.equals(f.getActif())).count());
        stats.put("inactifs", allFournisseurs.stream().filter(f -> Boolean.FALSE.equals(f.getActif())).count());

        model.addAttribute("fournisseurs", fournisseurs);
        model.addAttribute("stats", stats);

        return "fournisseurs/list";
    }

    /**
     * Formulaire de création
     */
    @GetMapping("/new")
    @PreAuthorize("hasAnyRole('RESP_ACHAT', 'ADMIN')")
    public String showCreateForm(Model model) {
        model.addAttribute("fournisseur", new Fournisseur());
        return "fournisseurs/form";
    }

    /**
     * Traitement de la création d'un fournisseur
     */
    @PostMapping("/creer")
    @PreAuthorize("hasAnyRole('RESP_ACHAT', 'ADMIN')")
    public String create(@ModelAttribute Fournisseur fournisseur, RedirectAttributes redirectAttributes) {
        try {
            fournisseurRepository.save(fournisseur);
            redirectAttributes.addFlashAttribute("success", "Fournisseur créé avec succès");
            return "redirect:/fournisseurs";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur lors de la création: " + e.getMessage());
            return "redirect:/fournisseurs/new";
        }
    }

    /**
     * Traitement de la mise à jour d'un fournisseur
     */
    @PostMapping("/{id}")
    @PreAuthorize("hasAnyRole('RESP_ACHAT', 'ADMIN')")
    public String update(@PathVariable Long id, @ModelAttribute Fournisseur fournisseur, RedirectAttributes redirectAttributes) {
        try {
            fournisseur.setIdFournisseur(id);
            fournisseurRepository.save(fournisseur);
            redirectAttributes.addFlashAttribute("success", "Fournisseur mis à jour avec succès");
            return "redirect:/fournisseurs";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur lors de la mise à jour: " + e.getMessage());
            return "redirect:/fournisseurs/" + id + "/modifier";
        }
    }

    /**
     * Formulaire de modification
     */
    @GetMapping("/{id}/modifier")
    @PreAuthorize("hasAnyRole('RESP_ACHAT', 'ADMIN')")
    public String showEditForm(@PathVariable Long id, Model model) {
        Fournisseur fournisseur = fournisseurRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Fournisseur non trouvé"));
        model.addAttribute("fournisseur", fournisseur);
        return "fournisseurs/form";
    }

    /**
     * Détails d'un fournisseur
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ACHETEUR', 'RESP_ACHAT', 'DIRECTEUR_FINANCIER', 'DIRECTEUR_GENERAL', 'ADMIN')")
    public String details(@PathVariable Long id, Model model) {
        Fournisseur fournisseur = fournisseurRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Fournisseur non trouvé"));
        model.addAttribute("fournisseur", fournisseur);
        return "fournisseurs/details";
    }
}
