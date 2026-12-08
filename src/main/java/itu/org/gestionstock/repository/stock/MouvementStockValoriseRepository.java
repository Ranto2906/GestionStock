package itu.org.gestionstock.repository.stock;

import itu.org.gestionstock.model.article.Article;
import itu.org.gestionstock.model.stock.Depot;
import itu.org.gestionstock.model.stock.MouvementStockValorise;
import itu.org.gestionstock.model.stock.enums.TypeMouvement;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface MouvementStockValoriseRepository extends JpaRepository<MouvementStockValorise, Long> {

        /**
         * Recherche par numéro de mouvement
         */
        Optional<MouvementStockValorise> findByNumeroMouvement(String numeroMouvement);

        /**
         * Recherche par article avec pagination
         */
        Page<MouvementStockValorise> findByArticleOrderByDateMouvementDesc(Article article, Pageable pageable);

        /**
         * Recherche par dépôt avec pagination
         */
        Page<MouvementStockValorise> findByDepotOrderByDateMouvementDesc(Depot depot, Pageable pageable);

        /**
         * Recherche par type de mouvement
         */
        List<MouvementStockValorise> findByTypeMouvementOrderByDateMouvementDesc(TypeMouvement typeMouvement);

        /**
         * Recherche par sens (E/S)
         */
        List<MouvementStockValorise> findBySensOrderByDateMouvementDesc(String sens);

        /**
         * Recherche par période
         */
        @Query("SELECT m FROM MouvementStockValorise m WHERE m.dateMouvement BETWEEN :debut AND :fin " +
                        "ORDER BY m.dateMouvement DESC")
        List<MouvementStockValorise> findByPeriode(@Param("debut") LocalDateTime debut,
                        @Param("fin") LocalDateTime fin);

        /**
         * Recherche par article et période
         */
        @Query("SELECT m FROM MouvementStockValorise m WHERE m.article = :article " +
                        "AND m.dateMouvement BETWEEN :debut AND :fin ORDER BY m.dateMouvement DESC")
        List<MouvementStockValorise> findByArticleAndPeriode(@Param("article") Article article,
                        @Param("debut") LocalDateTime debut,
                        @Param("fin") LocalDateTime fin);

        /**
         * Recherche par dépôt et période
         */
        @Query("SELECT m FROM MouvementStockValorise m WHERE m.depot = :depot " +
                        "AND m.dateMouvement BETWEEN :debut AND :fin ORDER BY m.dateMouvement DESC")
        List<MouvementStockValorise> findByDepotAndPeriode(@Param("depot") Depot depot,
                        @Param("debut") LocalDateTime debut,
                        @Param("fin") LocalDateTime fin);

        /**
         * Recherche par référence document
         */
        List<MouvementStockValorise> findByReferenceDocumentContainingIgnoreCaseOrderByDateMouvementDesc(
                        String reference);

        /**
         * Calcule la somme des entrées pour un article et période
         */
        @Query("SELECT COALESCE(SUM(m.quantite), 0) FROM MouvementStockValorise m " +
                        "WHERE m.article = :article AND m.sens = 'E' AND m.dateMouvement BETWEEN :debut AND :fin")
        BigDecimal sumEntreesByArticleAndPeriode(@Param("article") Article article,
                        @Param("debut") LocalDateTime debut,
                        @Param("fin") LocalDateTime fin);

        /**
         * Calcule la somme des sorties pour un article et période
         */
        @Query("SELECT COALESCE(SUM(m.quantite), 0) FROM MouvementStockValorise m " +
                        "WHERE m.article = :article AND m.sens = 'S' AND m.dateMouvement BETWEEN :debut AND :fin")
        BigDecimal sumSortiesByArticleAndPeriode(@Param("article") Article article,
                        @Param("debut") LocalDateTime debut,
                        @Param("fin") LocalDateTime fin);

        /**
         * Calcule la valeur des entrées
         */
        @Query("SELECT COALESCE(SUM(m.valeurMouvement), 0) FROM MouvementStockValorise m " +
                        "WHERE m.article = :article AND m.sens = 'E' AND m.dateMouvement BETWEEN :debut AND :fin")
        BigDecimal sumValeurEntreesByArticleAndPeriode(@Param("article") Article article,
                        @Param("debut") LocalDateTime debut,
                        @Param("fin") LocalDateTime fin);

        /**
         * Calcule la valeur des sorties
         */
        @Query("SELECT COALESCE(SUM(m.valeurMouvement), 0) FROM MouvementStockValorise m " +
                        "WHERE m.article = :article AND m.sens = 'S' AND m.dateMouvement BETWEEN :debut AND :fin")
        BigDecimal sumValeurSortiesByArticleAndPeriode(@Param("article") Article article,
                        @Param("debut") LocalDateTime debut,
                        @Param("fin") LocalDateTime fin);

        /**
         * Derniers mouvements d'un article
         */
        List<MouvementStockValorise> findTop10ByArticleOrderByDateMouvementDesc(Article article);

        /**
         * Génère le prochain numéro de mouvement
         */
        @Query(value = "SELECT COALESCE(MAX(CAST(SPLIT_PART(m.numero_mouvement, '-', 3) AS BIGINT)), 0) " +
                        "FROM mouvement_stock_valorise m WHERE m.numero_mouvement LIKE :prefix%", nativeQuery = true)
        Long findMaxNumeroByPrefix(@Param("prefix") String prefix);

        /**
         * Recherche avancée avec filtres multiples
         */
        @Query(value = "SELECT * FROM mouvement_stock_valorise m WHERE " +
                        "(CAST(:articleId AS BIGINT) IS NULL OR m.id_article = :articleId) AND " +
                        "(CAST(:depotId AS BIGINT) IS NULL OR m.id_depot = :depotId) AND " +
                        "(CAST(:typeMouvement AS VARCHAR) IS NULL OR m.type_mouvement = :typeMouvement) AND " +
                        "(CAST(:sens AS VARCHAR) IS NULL OR m.sens = :sens) AND " +
                        "(CAST(:dateDebut AS TIMESTAMP) IS NULL OR m.date_mouvement >= :dateDebut) AND " +
                        "(CAST(:dateFin AS TIMESTAMP) IS NULL OR m.date_mouvement <= :dateFin) " +
                        "ORDER BY m.date_mouvement DESC", countQuery = "SELECT COUNT(*) FROM mouvement_stock_valorise m WHERE "
                                        +
                                        "(CAST(:articleId AS BIGINT) IS NULL OR m.id_article = :articleId) AND " +
                                        "(CAST(:depotId AS BIGINT) IS NULL OR m.id_depot = :depotId) AND " +
                                        "(CAST(:typeMouvement AS VARCHAR) IS NULL OR m.type_mouvement = :typeMouvement) AND "
                                        +
                                        "(CAST(:sens AS VARCHAR) IS NULL OR m.sens = :sens) AND " +
                                        "(CAST(:dateDebut AS TIMESTAMP) IS NULL OR m.date_mouvement >= :dateDebut) AND "
                                        +
                                        "(CAST(:dateFin AS TIMESTAMP) IS NULL OR m.date_mouvement <= :dateFin)", nativeQuery = true)
        Page<MouvementStockValorise> searchMouvements(
                        @Param("articleId") Long articleId,
                        @Param("depotId") Long depotId,
                        @Param("typeMouvement") String typeMouvement,
                        @Param("sens") String sens,
                        @Param("dateDebut") LocalDateTime dateDebut,
                        @Param("dateFin") LocalDateTime dateFin,
                        Pageable pageable);

        /**
         * Recherche par type de mouvement avec pagination
         */
        Page<MouvementStockValorise> findByTypeMouvement(TypeMouvement typeMouvement, Pageable pageable);

        /**
         * Recherche par liste de types de mouvement avec pagination
         */
        Page<MouvementStockValorise> findByTypeMouvementIn(List<TypeMouvement> typesMouvement, Pageable pageable);

        /**
         * Recherche par origine contenant
         */
        Page<MouvementStockValorise> findByOrigineContaining(String origine, Pageable pageable);

        /**
         * Trouve le dernier mouvement d'un article
         */
        Optional<MouvementStockValorise> findTopByArticleOrderByDateMouvementDesc(Article article);
}
