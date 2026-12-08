package itu.org.gestionstock.repository.stock;

import itu.org.gestionstock.model.article.Article;
import itu.org.gestionstock.model.stock.Depot;
import itu.org.gestionstock.model.stock.ValorisationStock;
import itu.org.gestionstock.model.stock.enums.MethodeValorisation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface ValorisationStockRepository extends JpaRepository<ValorisationStock, Long> {

    /**
     * Trouve la valorisation pour un article, dépôt et date
     */
    Optional<ValorisationStock> findByArticleAndDepotAndDateValorisation(
            Article article, Depot depot, LocalDate dateValorisation);

    /**
     * Trouve la dernière valorisation pour un article et dépôt
     */
    @Query("SELECT v FROM ValorisationStock v WHERE v.article = :article AND v.depot = :depot " +
            "ORDER BY v.dateValorisation DESC LIMIT 1")
    Optional<ValorisationStock> findDerniereValorisation(@Param("article") Article article,
            @Param("depot") Depot depot);

    /**
     * Trouve les valorisations clôturées pour une période
     */
    List<ValorisationStock> findByPeriodeCloture(String periodeCloture);

    /**
     * Vérifie si une période est clôturée
     */
    @Query("SELECT COUNT(v) > 0 FROM ValorisationStock v WHERE v.periodeCloture = :periode AND v.estCloture = true")
    boolean isPeriodeCloturee(@Param("periode") String periode);

    /**
     * Calcule la valeur totale du stock pour un dépôt à une date
     */
    @Query("SELECT COALESCE(SUM(v.valeurStock), 0) FROM ValorisationStock v " +
            "WHERE v.depot = :depot AND v.dateValorisation = :date")
    BigDecimal sumValeurStockByDepotAndDate(@Param("depot") Depot depot, @Param("date") LocalDate date);

    /**
     * Historique de valorisation d'un article
     */
    List<ValorisationStock> findByArticleOrderByDateValorisationDesc(Article article);

    /**
     * Valorisation par méthode
     */
    List<ValorisationStock> findByMethodeValorisationAndDateValorisation(
            MethodeValorisation methodeValorisation, LocalDate dateValorisation);
}
