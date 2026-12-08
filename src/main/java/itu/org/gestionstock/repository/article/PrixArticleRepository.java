package itu.org.gestionstock.repository.article;

import itu.org.gestionstock.model.article.Article;
import itu.org.gestionstock.model.fournisseur.Fournisseur;
import itu.org.gestionstock.model.article.PrixArticle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface PrixArticleRepository extends JpaRepository<PrixArticle, Long> {
    List<PrixArticle> findByArticle(Article article);

    List<PrixArticle> findByArticleIdArticle(Long articleId);

    List<PrixArticle> findByFournisseur(Fournisseur fournisseur);

    List<PrixArticle> findByFournisseurIdFournisseur(Long fournisseurId);

    List<PrixArticle> findByTypePrix(String typePrix);

    @Query("SELECT p FROM PrixArticle p WHERE p.article = :article AND p.fournisseur = :fournisseur " +
            "AND p.dateDebut <= :date AND (p.dateFin IS NULL OR p.dateFin >= :date)")
    Optional<PrixArticle> findPrixActuel(@Param("article") Article article,
            @Param("fournisseur") Fournisseur fournisseur,
            @Param("date") LocalDate date);
}
