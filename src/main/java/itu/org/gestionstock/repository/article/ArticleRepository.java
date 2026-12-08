package itu.org.gestionstock.repository.article;

import itu.org.gestionstock.model.article.Article;
import itu.org.gestionstock.model.article.FamilleArticle;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ArticleRepository extends JpaRepository<Article, Long> {
    Optional<Article> findByCodeArticle(String codeArticle);

    Optional<Article> findByCodeInterne(String codeInterne);

    List<Article> findByActifTrue();

    List<Article> findByFamilleArticle(FamilleArticle familleArticle);

    Page<Article> findByFamilleArticle(FamilleArticle familleArticle, Pageable pageable);

    List<Article> findByFamilleArticleIdFamilleArticle(Long familleArticleId);

    List<Article> findByDesignationContainingIgnoreCase(String designation);

    Page<Article> findByCodeArticleContainingIgnoreCaseOrDesignationContainingIgnoreCase(
            String codeArticle, String designation, Pageable pageable);

    Page<Article> findByActif(Boolean actif, Pageable pageable);

    boolean existsByCodeArticle(String codeArticle);

    @Query("SELECT a FROM Article a WHERE a.actif = true AND a.seuilReappro IS NOT NULL")
    List<Article> findArticlesAvecSeuilReappro();
}
