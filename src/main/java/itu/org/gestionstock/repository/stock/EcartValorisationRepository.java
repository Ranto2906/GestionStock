package itu.org.gestionstock.repository.stock;

import itu.org.gestionstock.model.stock.EcartValorisation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface EcartValorisationRepository extends JpaRepository<EcartValorisation, Long> {

        /**
         * Trouver les écarts par période
         */
        List<EcartValorisation> findByMoisAndAnnee(Integer mois, Integer annee);

        /**
         * Trouver les écarts par article
         */
        List<EcartValorisation> findByArticleIdArticleOrderByDateCalculDesc(Long articleId);

        /**
         * Trouver les écarts significatifs (> seuil)
         */
        @Query("SELECT e FROM EcartValorisation e WHERE e.mois = :mois AND e.annee = :annee " +
                        "AND ABS(e.pctEcartFifoCmup) > :seuil ORDER BY ABS(e.pctEcartFifoCmup) DESC")
        List<EcartValorisation> findEcartsSignificatifs(
                        @Param("mois") Integer mois,
                        @Param("annee") Integer annee,
                        @Param("seuil") BigDecimal seuil);

        /**
         * Dernier écart calculé pour un article
         */
        Optional<EcartValorisation> findTopByArticleIdArticleOrderByDateCalculDesc(Long articleId);

        /**
         * Somme des écarts par période
         */
        @Query("SELECT SUM(e.ecartFifoCmup) FROM EcartValorisation e WHERE e.mois = :mois AND e.annee = :annee")
        BigDecimal sumEcartFifoCmupByPeriode(@Param("mois") Integer mois, @Param("annee") Integer annee);

        @Query("SELECT SUM(e.ecartLifoCmup) FROM EcartValorisation e WHERE e.mois = :mois AND e.annee = :annee")
        BigDecimal sumEcartLifoCmupByPeriode(@Param("mois") Integer mois, @Param("annee") Integer annee);

        /**
         * Écarts par dépôt
         */
        List<EcartValorisation> findByDepotIdDepotAndMoisAndAnnee(Long depotId, Integer mois, Integer annee);

        /**
         * Articles avec variation de coût significative
         */
        @Query("SELECT e FROM EcartValorisation e WHERE e.mois = :mois AND e.annee = :annee " +
                        "AND ABS(e.pctVariationCout) > :seuilVariation ORDER BY ABS(e.pctVariationCout) DESC")
        List<EcartValorisation> findVariationsCoutSignificatives(
                        @Param("mois") Integer mois,
                        @Param("annee") Integer annee,
                        @Param("seuilVariation") BigDecimal seuilVariation);

        /**
         * Historique des écarts pour un article
         */
        @Query("SELECT e FROM EcartValorisation e WHERE e.article.idArticle = :articleId " +
                        "ORDER BY e.annee DESC, e.mois DESC")
        List<EcartValorisation> findHistoriqueEcarts(@Param("articleId") Long articleId);

        /**
         * Compte le nombre d'articles avec écarts
         */
        @Query("SELECT COUNT(DISTINCT e.article.idArticle) FROM EcartValorisation e " +
                        "WHERE e.mois = :mois AND e.annee = :annee AND ABS(e.ecartFifoCmup) > 0")
        Long countArticlesAvecEcart(@Param("mois") Integer mois, @Param("annee") Integer annee);
}
