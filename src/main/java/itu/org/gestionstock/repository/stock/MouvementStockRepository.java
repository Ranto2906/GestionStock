package itu.org.gestionstock.repository.stock;

import itu.org.gestionstock.model.article.Article;
import itu.org.gestionstock.model.stock.Depot;
import itu.org.gestionstock.model.stock.MouvementStock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface MouvementStockRepository extends JpaRepository<MouvementStock, Long> {
    List<MouvementStock> findByArticle(Article article);

    List<MouvementStock> findByArticleIdArticle(Long articleId);

    List<MouvementStock> findByDepot(Depot depot);

    List<MouvementStock> findByDepotIdDepot(Long depotId);

    List<MouvementStock> findByTypeMouvement(String typeMouvement);

    List<MouvementStock> findBySens(String sens);

    List<MouvementStock> findByReferenceDocument(String referenceDocument);

    List<MouvementStock> findByDateMouvementBetween(LocalDateTime dateDebut, LocalDateTime dateFin);

    List<MouvementStock> findByArticleAndDateMouvementBetween(Article article, LocalDateTime dateDebut,
            LocalDateTime dateFin);
}
