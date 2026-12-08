package itu.org.gestionstock.repository.stock;

import itu.org.gestionstock.model.article.Article;
import itu.org.gestionstock.model.stock.Depot;
import itu.org.gestionstock.model.stock.StockCmup;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface StockCmupRepository extends JpaRepository<StockCmup, Long> {

    /**
     * Trouve le CMUP pour un article et dépôt
     */
    Optional<StockCmup> findByArticleAndDepot(Article article, Depot depot);

    /**
     * Trouve le CMUP par IDs d'article et dépôt
     */
    Optional<StockCmup> findByArticleIdArticleAndDepotIdDepot(Long articleId, Long depotId);

    /**
     * Trouve tous les CMUP pour un article (tous dépôts)
     */
    List<StockCmup> findByArticle(Article article);

    /**
     * Trouve tous les CMUP pour un dépôt
     */
    List<StockCmup> findByDepot(Depot depot);

    /**
     * Calcule la quantité totale globale pour un article
     */
    @Query("SELECT COALESCE(SUM(s.quantiteTotale), 0) FROM StockCmup s WHERE s.article = :article")
    BigDecimal sumQuantiteTotaleByArticle(@Param("article") Article article);

    /**
     * Calcule la valeur totale globale pour un article
     */
    @Query("SELECT COALESCE(SUM(s.valeurTotale), 0) FROM StockCmup s WHERE s.article = :article")
    BigDecimal sumValeurTotaleByArticle(@Param("article") Article article);

    /**
     * Calcule le CMUP global pour un article (tous dépôts)
     */
    @Query("SELECT CASE WHEN COALESCE(SUM(s.quantiteTotale), 0) = 0 THEN 0 " +
            "ELSE COALESCE(SUM(s.valeurTotale), 0) / COALESCE(SUM(s.quantiteTotale), 1) END " +
            "FROM StockCmup s WHERE s.article = :article")
    BigDecimal calculateCmupGlobal(@Param("article") Article article);

    /**
     * Trouve les articles en rupture de stock
     */
    @Query("SELECT s FROM StockCmup s WHERE s.quantiteTotale <= 0")
    List<StockCmup> findEnRupture();

    /**
     * Trouve les articles sous le seuil de réapprovisionnement
     */
    @Query("SELECT s FROM StockCmup s WHERE s.article.seuilReappro IS NOT NULL " +
            "AND s.quantiteTotale <= s.article.seuilReappro")
    List<StockCmup> findSousSeuilReappro();

    /**
     * Valeur totale du stock par dépôt
     */
    @Query("SELECT COALESCE(SUM(s.valeurTotale), 0) FROM StockCmup s WHERE s.depot = :depot")
    BigDecimal sumValeurTotaleByDepot(@Param("depot") Depot depot);

    /**
     * Valeur totale globale du stock
     */
    @Query("SELECT COALESCE(SUM(s.valeurTotale), 0) FROM StockCmup s")
    BigDecimal sumValeurTotaleGlobale();
}
