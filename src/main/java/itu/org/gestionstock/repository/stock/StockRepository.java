package itu.org.gestionstock.repository.stock;

import itu.org.gestionstock.model.article.Article;
import itu.org.gestionstock.model.stock.Depot;
import itu.org.gestionstock.model.stock.Emplacement;
import itu.org.gestionstock.model.article.LotArticle;
import itu.org.gestionstock.model.stock.Stock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface StockRepository extends JpaRepository<Stock, Long> {
    List<Stock> findByArticle(Article article);

    List<Stock> findByArticleIdArticle(Long articleId);

    List<Stock> findByDepot(Depot depot);

    List<Stock> findByDepotIdDepot(Long depotId);

    List<Stock> findByEmplacement(Emplacement emplacement);

    List<Stock> findByEmplacementIdEmplacement(Long emplacementId);

    List<Stock> findByLotArticle(LotArticle lotArticle);

    List<Stock> findByLotArticleIdLotArticle(Long lotArticleId);

    List<Stock> findByDatePeremptionBefore(LocalDate date);

    Optional<Stock> findByArticleAndDepotAndEmplacementAndLotArticle(
            Article article, Depot depot, Emplacement emplacement, LotArticle lotArticle);

    Optional<Stock> findByDepotAndEmplacementAndLotArticle(
            Depot depot, Emplacement emplacement, LotArticle lotArticle);

    @Query("SELECT s FROM Stock s WHERE s.article = :article AND s.depot = :depot AND s.quantiteDisponible > 0")
    List<Stock> findStockDisponible(@Param("article") Article article, @Param("depot") Depot depot);

    @Query("SELECT SUM(s.quantiteDisponible) FROM Stock s WHERE s.article = :article AND s.depot = :depot")
    java.math.BigDecimal sumQuantiteDisponibleByArticleAndDepot(@Param("article") Article article,
            @Param("depot") Depot depot);
}
