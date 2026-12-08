package itu.org.gestionstock.controller.article;

import itu.org.gestionstock.model.article.Article;
import itu.org.gestionstock.model.article.FamilleArticle;
import itu.org.gestionstock.repository.article.ArticleRepository;
import itu.org.gestionstock.repository.article.FamilleArticleRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.List;

/**
 * Contrôleur pour la gestion des articles (référentiel)
 */
@Controller
@RequestMapping("/articles")
@RequiredArgsConstructor
@Slf4j
public class ArticleViewController {

    private final ArticleRepository articleRepository;
    private final FamilleArticleRepository familleArticleRepository;

    /**
     * Liste des articles
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'RESP_STOCK', 'MAGASINIER', 'ACHETEUR', 'DIRECTEUR_FINANCIER')")
    public String listeArticles(
            @RequestParam(required = false) Long familleId,
            @RequestParam(required = false) String recherche,
            @RequestParam(required = false) Boolean actif,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            Model model) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("codeArticle"));

        Page<Article> articles;
        if (recherche != null && !recherche.isEmpty()) {
            articles = articleRepository.findByCodeArticleContainingIgnoreCaseOrDesignationContainingIgnoreCase(
                    recherche, recherche, pageable);
        } else if (familleId != null) {
            FamilleArticle famille = familleArticleRepository.findById(familleId).orElse(null);
            if (famille != null) {
                articles = articleRepository.findByFamilleArticle(famille, pageable);
            } else {
                articles = articleRepository.findAll(pageable);
            }
        } else if (actif != null) {
            articles = articleRepository.findByActif(actif, pageable);
        } else {
            articles = articleRepository.findAll(pageable);
        }

        List<FamilleArticle> familles = familleArticleRepository.findAll();

        model.addAttribute("articles", articles);
        model.addAttribute("familles", familles);
        model.addAttribute("familleId", familleId);
        model.addAttribute("recherche", recherche);
        model.addAttribute("actif", actif);
        model.addAttribute("pageTitle", "Gestion des Articles");
        model.addAttribute("currentPage", "articles");

        return "articles/list";
    }

    /**
     * Formulaire de nouvel article
     */
    @GetMapping("/new")
    @PreAuthorize("hasAnyRole('ADMIN', 'RESP_STOCK')")
    public String formulaireNouvelArticle(Model model) {
        model.addAttribute("article", new Article());
        model.addAttribute("familles", familleArticleRepository.findAll());
        model.addAttribute("pageTitle", "Nouvel Article");
        model.addAttribute("currentPage", "articles");

        return "articles/form";
    }

    /**
     * Formulaire de modification d'article
     */
    @GetMapping("/{id}/edit")
    @PreAuthorize("hasAnyRole('ADMIN', 'RESP_STOCK')")
    public String formulaireModifierArticle(@PathVariable Long id, Model model) {
        Article article = articleRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Article non trouvé"));

        model.addAttribute("article", article);
        model.addAttribute("familles", familleArticleRepository.findAll());
        model.addAttribute("pageTitle", "Modifier Article");
        model.addAttribute("currentPage", "articles");

        return "articles/form";
    }

    /**
     * Enregistrer un article (création)
     */
    @PostMapping("/save")
    @PreAuthorize("hasAnyRole('ADMIN', 'RESP_STOCK')")
    public String enregistrerArticle(
            @Valid @ModelAttribute("article") Article article,
            BindingResult result,
            RedirectAttributes redirectAttributes,
            Model model) {

        if (result.hasErrors()) {
            model.addAttribute("familles", familleArticleRepository.findAll());
            return "articles/form";
        }

        try {
            // Valeurs par défaut
            if (article.getActif() == null) {
                article.setActif(true);
            }
            if (article.getCoefficientAchatStock() == null) {
                article.setCoefficientAchatStock(BigDecimal.ONE);
            }
            if (article.getCoefficientStockVente() == null) {
                article.setCoefficientStockVente(BigDecimal.ONE);
            }

            articleRepository.save(article);

            redirectAttributes.addFlashAttribute("success", "Article créé avec succès");
        } catch (Exception e) {
            log.error("Erreur lors de l'enregistrement de l'article", e);
            redirectAttributes.addFlashAttribute("error", "Erreur: " + e.getMessage());
        }

        return "redirect:/articles";
    }

    /**
     * Modifier un article
     */
    @PostMapping("/{id}/update")
    @PreAuthorize("hasAnyRole('ADMIN', 'RESP_STOCK')")
    public String modifierArticle(
            @PathVariable Long id,
            @Valid @ModelAttribute("article") Article article,
            BindingResult result,
            RedirectAttributes redirectAttributes,
            Model model) {

        if (result.hasErrors()) {
            model.addAttribute("familles", familleArticleRepository.findAll());
            return "articles/form";
        }

        try {
            article.setIdArticle(id);
            articleRepository.save(article);
            redirectAttributes.addFlashAttribute("success", "Article modifié avec succès");
        } catch (Exception e) {
            log.error("Erreur lors de la modification de l'article", e);
            redirectAttributes.addFlashAttribute("error", "Erreur: " + e.getMessage());
        }

        return "redirect:/articles";
    }

    /**
     * Supprimer un article
     */
    @PostMapping("/delete")
    @PreAuthorize("hasAnyRole('ADMIN', 'RESP_STOCK')")
    public String supprimerArticle(@RequestParam Long id, RedirectAttributes redirectAttributes) {
        try {
            Article article = articleRepository.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("Article non trouvé"));

            articleRepository.delete(article);
            redirectAttributes.addFlashAttribute("success", "Article supprimé avec succès");
        } catch (Exception e) {
            log.error("Erreur lors de la suppression de l'article", e);
            redirectAttributes.addFlashAttribute("error", "Erreur: " + e.getMessage());
        }

        return "redirect:/articles";
    }

    /**
     * Détail d'un article
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RESP_STOCK', 'MAGASINIER', 'ACHETEUR', 'DIRECTEUR_FINANCIER')")
    public String detailArticle(@PathVariable Long id, Model model) {
        Article article = articleRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Article non trouvé"));

        model.addAttribute("article", article);
        model.addAttribute("pageTitle", "Article " + article.getCodeArticle());
        model.addAttribute("currentPage", "articles");

        return "articles/detail";
    }

    /**
     * Activer/Désactiver un article
     */
    @PostMapping("/{id}/toggle-actif")
    @PreAuthorize("hasAnyRole('ADMIN', 'RESP_STOCK')")
    public String toggleActif(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            Article article = articleRepository.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("Article non trouvé"));

            article.setActif(!article.getActif());
            articleRepository.save(article);

            redirectAttributes.addFlashAttribute("success",
                    article.getActif() ? "Article activé" : "Article désactivé");
        } catch (Exception e) {
            log.error("Erreur lors du changement de statut", e);
            redirectAttributes.addFlashAttribute("error", "Erreur: " + e.getMessage());
        }

        return "redirect:/articles";
    }
}
