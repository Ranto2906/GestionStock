package itu.org.gestionstock.repository.stock;

import itu.org.gestionstock.model.stock.AjustementStock;
import itu.org.gestionstock.model.article.Article;
import itu.org.gestionstock.model.stock.LigneAjustement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LigneAjustementRepository extends JpaRepository<LigneAjustement, Long> {
    List<LigneAjustement> findByAjustement(AjustementStock ajustement);

    List<LigneAjustement> findByAjustementIdAjustementStock(Long ajustementId);

    List<LigneAjustement> findByArticle(Article article);

    List<LigneAjustement> findByArticleIdArticle(Long articleId);
}
