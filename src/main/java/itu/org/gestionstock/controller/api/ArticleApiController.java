package itu.org.gestionstock.controller.api;

import itu.org.gestionstock.model.article.Article;
import itu.org.gestionstock.repository.article.ArticleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * API REST pour les articles
 * Utilisé pour la recherche dynamique (autocomplete)
 */
@RestController
@RequestMapping("/api/articles")
@RequiredArgsConstructor
public class ArticleApiController {

    private final ArticleRepository articleRepository;

    /**
     * Recherche d'articles par terme (code ou désignation)
     * @param q terme de recherche
     * @param limit nombre max de résultats (défaut 20)
     * @return liste des articles correspondants
     */
    @GetMapping("/search")
    public ResponseEntity<List<Map<String, Object>>> searchArticles(
            @RequestParam(required = false, defaultValue = "") String q,
            @RequestParam(required = false, defaultValue = "20") int limit) {
        
        List<Article> articles;
        
        if (q == null || q.trim().isEmpty()) {
            // Sans terme de recherche, retourner les premiers articles actifs
            articles = articleRepository.findAll().stream()
                    .filter(Article::getActif)
                    .limit(limit)
                    .collect(Collectors.toList());
        } else {
            // Recherche par code ou désignation
            String searchTerm = q.toLowerCase().trim();
            articles = articleRepository.findAll().stream()
                    .filter(Article::getActif)
                    .filter(a -> 
                        (a.getCodeArticle() != null && a.getCodeArticle().toLowerCase().contains(searchTerm)) ||
                        (a.getDesignation() != null && a.getDesignation().toLowerCase().contains(searchTerm)) ||
                        (a.getCodeInterne() != null && a.getCodeInterne().toLowerCase().contains(searchTerm))
                    )
                    .limit(limit)
                    .collect(Collectors.toList());
        }
        
        // Transformer en Map pour JSON simplifié
        List<Map<String, Object>> result = articles.stream()
                .map(this::articleToMap)
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(result);
    }

    /**
     * Récupérer un article par son ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getArticle(@PathVariable Long id) {
        return articleRepository.findById(id)
                .map(article -> ResponseEntity.ok(articleToMap(article)))
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Récupérer le stock d'un article (placeholder - à connecter avec le vrai stock)
     */
    @GetMapping("/{id}/stock")
    public ResponseEntity<Map<String, Object>> getArticleStock(@PathVariable Long id) {
        return articleRepository.findById(id)
                .map(article -> {
                    Map<String, Object> stockInfo = new HashMap<>();
                    // TODO: Connecter avec le vrai stock depuis la table stock
                    stockInfo.put("articleId", article.getIdArticle());
                    stockInfo.put("quantite", 0); // Placeholder
                    stockInfo.put("unite", article.getUniteStock());
                    return ResponseEntity.ok(stockInfo);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Convertir un Article en Map pour JSON
     */
    private Map<String, Object> articleToMap(Article article) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", article.getIdArticle());
        map.put("code", article.getCodeArticle());
        map.put("codeInterne", article.getCodeInterne());
        map.put("designation", article.getDesignation());
        map.put("uniteStock", article.getUniteStock());
        map.put("uniteAchat", article.getUniteAchat());
        map.put("uniteVente", article.getUniteVente());
        // Label pour l'autocomplete
        map.put("label", article.getCodeArticle() + " - " + article.getDesignation());
        return map;
    }
}
