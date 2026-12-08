package itu.org.gestionstock.controller.article;

import itu.org.gestionstock.model.article.FamilleArticle;
import itu.org.gestionstock.repository.article.FamilleArticleRepository;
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
 * Contrôleur pour la gestion des familles d'articles
 */
@Controller
@RequestMapping("/familles-articles")
@RequiredArgsConstructor
@Slf4j
public class FamilleArticleViewController {

    private final FamilleArticleRepository familleArticleRepository;

    /**
     * Liste des familles d'articles
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'RESP_STOCK', 'DIRECTEUR_FINANCIER')")
    public String listeFamilles(Model model) {
        List<FamilleArticle> familles = familleArticleRepository.findAll();

        model.addAttribute("familles", familles);
        model.addAttribute("pageTitle", "Familles d'Articles");
        model.addAttribute("currentPage", "familles");

        return "articles/familles/list";
    }

    /**
     * Formulaire de nouvelle famille
     */
    @GetMapping("/nouveau")
    @PreAuthorize("hasAnyRole('ADMIN', 'RESP_STOCK')")
    public String formulaireNouvelleFamille(Model model) {
        model.addAttribute("famille", new FamilleArticle());
        model.addAttribute("famillesParent", familleArticleRepository.findAll());
        model.addAttribute("pageTitle", "Nouvelle Famille d'Articles");
        model.addAttribute("currentPage", "familles");

        return "articles/familles/form";
    }

    /**
     * Formulaire de modification de famille
     */
    @GetMapping("/{id}/modifier")
    @PreAuthorize("hasAnyRole('ADMIN', 'RESP_STOCK')")
    public String formulaireModifierFamille(@PathVariable Long id, Model model) {
        FamilleArticle famille = familleArticleRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Famille non trouvée"));

        model.addAttribute("famille", famille);
        model.addAttribute("famillesParent", familleArticleRepository.findAll().stream()
                .filter(f -> !f.getIdFamilleArticle().equals(id))
                .toList());
        model.addAttribute("pageTitle", "Modifier Famille d'Articles");
        model.addAttribute("currentPage", "familles");

        return "articles/familles/form";
    }

    /**
     * Enregistrer une famille (création ou modification)
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'RESP_STOCK')")
    public String enregistrerFamille(
            @Valid @ModelAttribute("famille") FamilleArticle famille,
            BindingResult result,
            RedirectAttributes redirectAttributes,
            Model model) {

        if (result.hasErrors()) {
            model.addAttribute("famillesParent", familleArticleRepository.findAll());
            return "articles/familles/form";
        }

        try {
            // Valeurs par défaut
            if (famille.getMethodeValorisation() == null) {
                famille.setMethodeValorisation("FIFO");
            }
            if (famille.getTracabiliteLotObligatoire() == null) {
                famille.setTracabiliteLotObligatoire(false);
            }
            if (famille.getDluoObligatoire() == null) {
                famille.setDluoObligatoire(false);
            }
            if (famille.getDlcObligatoire() == null) {
                famille.setDlcObligatoire(false);
            }

            familleArticleRepository.save(famille);

            redirectAttributes.addFlashAttribute("success",
                    famille.getIdFamilleArticle() != null ? "Famille modifiée avec succès"
                            : "Famille créée avec succès");
        } catch (Exception e) {
            log.error("Erreur lors de l'enregistrement de la famille", e);
            redirectAttributes.addFlashAttribute("error", "Erreur: " + e.getMessage());
        }

        return "redirect:/familles-articles";
    }

    /**
     * Supprimer une famille
     */
    @PostMapping("/{id}/supprimer")
    @PreAuthorize("hasRole('ADMIN')")
    public String supprimerFamille(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            familleArticleRepository.deleteById(id);
            redirectAttributes.addFlashAttribute("success", "Famille supprimée avec succès");
        } catch (Exception e) {
            log.error("Erreur lors de la suppression de la famille", e);
            redirectAttributes.addFlashAttribute("error", "Impossible de supprimer cette famille (articles liés)");
        }

        return "redirect:/familles-articles";
    }
}
