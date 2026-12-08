package itu.org.gestionstock.repository.stock;

import itu.org.gestionstock.model.article.Article;
import itu.org.gestionstock.model.stock.Depot;
import itu.org.gestionstock.model.stock.StockFifo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.math.BigDecimal;

@Repository
public interface StockFifoRepository extends JpaRepository<StockFifo, Long> {

        /**
         * Trouve les entrées FIFO non épuisées pour un article et dépôt, triées par
         * date d'entrée (FIFO)
         */
        @Query("SELECT s FROM StockFifo s WHERE s.article = :article AND s.depot = :depot " +
                        "AND s.estEpuise = false AND s.quantiteRestante > 0 " +
                        "ORDER BY s.dateEntree ASC, s.ordreFifo ASC")
        List<StockFifo> findDisponibleFifo(@Param("article") Article article, @Param("depot") Depot depot);

        /**
         * Trouve les entrées LIFO non épuisées (ordre inverse)
         */
        @Query("SELECT s FROM StockFifo s WHERE s.article = :article AND s.depot = :depot " +
                        "AND s.estEpuise = false AND s.quantiteRestante > 0 " +
                        "ORDER BY s.dateEntree DESC, s.ordreFifo DESC")
        List<StockFifo> findDisponibleLifo(@Param("article") Article article, @Param("depot") Depot depot);

        /**
         * Trouve les entrées FEFO non épuisées (triées par date de péremption)
         */
        @Query("SELECT s FROM StockFifo s WHERE s.article = :article AND s.depot = :depot " +
                        "AND s.estEpuise = false AND s.quantiteRestante > 0 " +
                        "ORDER BY s.datePeremption ASC NULLS LAST, s.dateEntree ASC")
        List<StockFifo> findDisponibleFefo(@Param("article") Article article, @Param("depot") Depot depot);

        /**
         * Calcule la quantité totale disponible
         */
        @Query("SELECT COALESCE(SUM(s.quantiteRestante), 0) FROM StockFifo s " +
                        "WHERE s.article = :article AND s.depot = :depot AND s.estEpuise = false")
        BigDecimal sumQuantiteDisponible(@Param("article") Article article, @Param("depot") Depot depot);

        /**
         * Calcule la valeur totale du stock FIFO
         */
        @Query("SELECT COALESCE(SUM(s.valeurRestante), 0) FROM StockFifo s " +
                        "WHERE s.article = :article AND s.depot = :depot AND s.estEpuise = false")
        BigDecimal sumValeurStock(@Param("article") Article article, @Param("depot") Depot depot);

        /**
         * Trouve les lots expirés (date de péremption dépassée)
         */
        @Query("SELECT s FROM StockFifo s WHERE s.depot = :depot " +
                        "AND s.datePeremption IS NOT NULL AND s.datePeremption < :dateActuelle " +
                        "AND s.estEpuise = false AND s.quantiteRestante > 0")
        List<StockFifo> findLotsExpires(@Param("depot") Depot depot, @Param("dateActuelle") LocalDate dateActuelle);

        /**
         * Trouve les lots proches de l'expiration
         */
        @Query("SELECT s FROM StockFifo s WHERE s.depot = :depot " +
                        "AND s.datePeremption IS NOT NULL " +
                        "AND s.datePeremption BETWEEN :dateActuelle AND :dateLimite " +
                        "AND s.estEpuise = false AND s.quantiteRestante > 0 " +
                        "ORDER BY s.datePeremption ASC")
        List<StockFifo> findLotsProchesExpiration(@Param("depot") Depot depot,
                        @Param("dateActuelle") LocalDate dateActuelle,
                        @Param("dateLimite") LocalDate dateLimite);

        /**
         * Calcule le coût FIFO (premier lot non épuisé)
         */
        @Query("SELECT s.coutUnitaire FROM StockFifo s WHERE s.article = :article AND s.depot = :depot " +
                        "AND s.estEpuise = false AND s.quantiteRestante > 0 " +
                        "ORDER BY s.dateEntree ASC, s.ordreFifo ASC LIMIT 1")
        BigDecimal findCoutFifo(@Param("article") Article article, @Param("depot") Depot depot);

        /**
         * Calcule le coût LIFO (dernier lot non épuisé)
         */
        @Query("SELECT s.coutUnitaire FROM StockFifo s WHERE s.article = :article AND s.depot = :depot " +
                        "AND s.estEpuise = false AND s.quantiteRestante > 0 " +
                        "ORDER BY s.dateEntree DESC, s.ordreFifo DESC LIMIT 1")
        BigDecimal findCoutLifo(@Param("article") Article article, @Param("depot") Depot depot);

        /**
         * Trouve le dernier ordre FIFO pour générer le suivant
         */
        @Query("SELECT COALESCE(MAX(s.ordreFifo), 0) FROM StockFifo s")
        Long findMaxOrdreFifo();

        /**
         * Trouve toutes les entrées pour un article
         */
        List<StockFifo> findByArticleOrderByDateEntreeAsc(Article article);

        /**
         * Trouve toutes les entrées pour un dépôt
         */
        List<StockFifo> findByDepotOrderByDateEntreeAsc(Depot depot);

        /**
         * Trouve par numéro de lot
         */
        @Query("SELECT s FROM StockFifo s WHERE s.lotArticle.numeroLot = :numeroLot " +
                        "AND s.estEpuise = false AND s.quantiteRestante > 0")
        List<StockFifo> findByNumeroLot(@Param("numeroLot") String numeroLot);

        /**
         * Trouve les lots disponibles FIFO par IDs (pour allocation)
         */
        @Query("SELECT s FROM StockFifo s WHERE s.article.idArticle = :articleId " +
                        "AND s.depot.idDepot = :depotId AND s.estEpuise = false AND s.quantiteRestante > 0 " +
                        "ORDER BY s.dateEntree ASC, s.ordreFifo ASC")
        List<StockFifo> findLotsDisponiblesFifo(@Param("articleId") Long articleId,
                        @Param("depotId") Long depotId);

        /**
         * Trouve les lots disponibles FEFO par IDs (pour périssables)
         */
        @Query("SELECT s FROM StockFifo s WHERE s.article.idArticle = :articleId " +
                        "AND s.depot.idDepot = :depotId AND s.estEpuise = false AND s.quantiteRestante > 0 " +
                        "ORDER BY s.datePeremption ASC NULLS LAST, s.dateEntree ASC")
        List<StockFifo> findLotsDisponiblesFefo(@Param("articleId") Long articleId,
                        @Param("depotId") Long depotId);

        /**
         * Trouve les entrées FIFO non épuisées pour un article (tous dépôts), triées
         * par date d'entrée
         */
        @Query("SELECT s FROM StockFifo s WHERE s.article = :article " +
                        "AND s.estEpuise = false AND s.quantiteRestante > 0 " +
                        "ORDER BY s.dateEntree ASC, s.ordreFifo ASC")
        List<StockFifo> findDisponibleFifoByArticle(@Param("article") Article article);
}
