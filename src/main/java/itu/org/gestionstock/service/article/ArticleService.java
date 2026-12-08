package itu.org.gestionstock.service.article;

import itu.org.gestionstock.model.article.Article;
import itu.org.gestionstock.model.article.FamilleArticle;
import itu.org.gestionstock.repository.article.ArticleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class ArticleService {

    private final ArticleRepository articleRepository;

    public List<Article> findAll() {
        return articleRepository.findAll();
    }

    public Optional<Article> findById(Long id) {
        return articleRepository.findById(id);
    }

    public Optional<Article> findByCodeArticle(String codeArticle) {
        return articleRepository.findByCodeArticle(codeArticle);
    }

    public Optional<Article> findByCodeInterne(String codeInterne) {
        return articleRepository.findByCodeInterne(codeInterne);
    }

    public List<Article> findAllActifs() {
        return articleRepository.findByActifTrue();
    }

    public List<Article> findByFamilleArticle(FamilleArticle familleArticle) {
        return articleRepository.findByFamilleArticle(familleArticle);
    }

    public List<Article> findByFamilleArticleId(Long familleArticleId) {
        return articleRepository.findByFamilleArticleIdFamilleArticle(familleArticleId);
    }

    public List<Article> searchByDesignation(String designation) {
        return articleRepository.findByDesignationContainingIgnoreCase(designation);
    }

    public List<Article> findArticlesAvecSeuilReappro() {
        return articleRepository.findArticlesAvecSeuilReappro();
    }

    public Article save(Article article) {
        return articleRepository.save(article);
    }

    public void deleteById(Long id) {
        articleRepository.deleteById(id);
    }

    public boolean existsByCodeArticle(String codeArticle) {
        return articleRepository.existsByCodeArticle(codeArticle);
    }
}
