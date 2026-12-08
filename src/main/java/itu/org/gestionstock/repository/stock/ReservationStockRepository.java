package itu.org.gestionstock.repository.stock;

import itu.org.gestionstock.model.article.Article;
import itu.org.gestionstock.model.vente.CommandeClient;
import itu.org.gestionstock.model.stock.Depot;
import itu.org.gestionstock.model.stock.ReservationStock;
import itu.org.gestionstock.model.stock.enums.StatutReservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface ReservationStockRepository extends JpaRepository<ReservationStock, Long> {

    // Recherche par statut (enum)
    List<ReservationStock> findByStatut(StatutReservation statut);

    // Recherche par dépôt
    List<ReservationStock> findByDepot(Depot depot);

    List<ReservationStock> findByDepotIdDepot(Long depotId);

    // Recherche par article
    List<ReservationStock> findByArticle(Article article);

    List<ReservationStock> findByArticleIdArticle(Long articleId);

    // Recherche par commande
    List<ReservationStock> findByCommande(CommandeClient commande);

    List<ReservationStock> findByCommandeIdCommandeClient(Long commandeId);

    // Recherche par date expiration
    List<ReservationStock> findByDateExpirationBefore(LocalDate date);

    List<ReservationStock> findByStatutAndDateExpirationBefore(StatutReservation statut, LocalDate date);

    // Réservations actives pour un article et dépôt
    @Query("SELECT r FROM ReservationStock r WHERE r.article = :article AND r.depot = :depot " +
            "AND r.statut = 'ACTIVE' ORDER BY r.priorite ASC, r.createdAt ASC")
    List<ReservationStock> findActiveByArticleAndDepot(
            @Param("article") Article article,
            @Param("depot") Depot depot);

    // Quantité totale réservée pour un article dans un dépôt
    @Query("SELECT COALESCE(SUM(r.quantite), 0) FROM ReservationStock r " +
            "WHERE r.article.idArticle = :articleId AND r.depot.idDepot = :depotId " +
            "AND r.statut IN ('ACTIVE', 'CONFIRMEE')")
    BigDecimal sumQuantiteReserveeByArticleAndDepot(
            @Param("articleId") Long articleId,
            @Param("depotId") Long depotId);

    // Réservations expirées non traitées
    @Query("SELECT r FROM ReservationStock r WHERE r.statut = 'ACTIVE' " +
            "AND r.dateExpiration < :today")
    List<ReservationStock> findReservationsExpirees(@Param("today") LocalDate today);

    // Réservations par lot alloué
    @Query("SELECT r FROM ReservationStock r WHERE r.lotAlloue.idStockFifo = :lotId " +
            "AND r.statut IN ('ACTIVE', 'CONFIRMEE')")
    List<ReservationStock> findByLotAlloue(@Param("lotId") Long lotId);

    // Comptage réservations actives par article
    @Query("SELECT COUNT(r) FROM ReservationStock r WHERE r.article.idArticle = :articleId " +
            "AND r.statut = 'ACTIVE'")
    long countActiveByArticle(@Param("articleId") Long articleId);

    // Réservations par priorité pour allocation
    @Query("SELECT r FROM ReservationStock r WHERE r.article = :article " +
            "AND r.statut = 'ACTIVE' ORDER BY r.priorite ASC, r.dateReservation ASC")
    List<ReservationStock> findActiveByArticleOrderByPriorite(@Param("article") Article article);
}
