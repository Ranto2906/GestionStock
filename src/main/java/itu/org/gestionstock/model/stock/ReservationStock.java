package itu.org.gestionstock.model.stock;

import itu.org.gestionstock.model.vente.CommandeClient;
import itu.org.gestionstock.model.vente.LigneCommandeClient;
import itu.org.gestionstock.model.article.Article;
import itu.org.gestionstock.model.stock.enums.MethodeValorisation;
import itu.org.gestionstock.model.stock.enums.StatutReservation;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Entité représentant une réservation de stock
 * Allocation FIFO/FEFO selon nature du produit (périssables → FEFO)
 */
@Entity
@Table(name = "reservation_stock")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReservationStock {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_reservation_stock")
    private Long idReservationStock;

    @Column(name = "quantite", precision = 15, scale = 4, nullable = false)
    private BigDecimal quantite;

    @Column(name = "date_reservation")
    private LocalDate dateReservation;

    @Column(name = "date_expiration")
    private LocalDate dateExpiration;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name = "statut", length = 20)
    private StatutReservation statut = StatutReservation.ACTIVE;

    // Priorité de la réservation (1 = très haute, 5 = basse)
    @Builder.Default
    @Column(name = "priorite")
    private Integer priorite = 2;

    // Méthode d'allocation utilisée (FIFO ou FEFO)
    @Enumerated(EnumType.STRING)
    @Column(name = "methode_allocation", length = 10)
    private MethodeValorisation methodeAllocation;

    // Numéro de lot forcé (si allocation manuelle)
    @Column(name = "numero_lot_force", length = 100)
    private String numeroLotForce;

    // Référence lot alloué automatiquement
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "lot_alloue_id")
    private StockFifo lotAlloue;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "depot_id")
    private Depot depot;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "article_id")
    private Article article;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ligne_commande_id")
    private LigneCommandeClient ligneCommande;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "commande_id")
    private CommandeClient commande;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (dateReservation == null) {
            dateReservation = LocalDate.now();
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    /**
     * Vérifie si la réservation est toujours active et valide
     */
    public boolean isActive() {
        return statut == StatutReservation.ACTIVE &&
                (dateExpiration == null || !dateExpiration.isBefore(LocalDate.now()));
    }

    /**
     * Vérifie si la réservation est expirée
     */
    public boolean isExpiree() {
        return dateExpiration != null && dateExpiration.isBefore(LocalDate.now());
    }

    /**
     * Libère la réservation
     */
    public void liberer() {
        this.statut = StatutReservation.LIBEREE;
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Confirme la réservation (après préparation)
     */
    public void confirmer() {
        this.statut = StatutReservation.CONFIRMEE;
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Consomme la réservation (après livraison)
     */
    public void consommer() {
        this.statut = StatutReservation.CONSOMMEE;
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Expire la réservation
     */
    public void expirer() {
        this.statut = StatutReservation.EXPIREE;
        this.updatedAt = LocalDateTime.now();
    }
}
