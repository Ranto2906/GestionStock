package itu.org.gestionstock.model.stock;

import itu.org.gestionstock.model.article.Article;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Table pour stocker le CMUP (Coût Moyen Unitaire Pondéré) par article et dépôt
 * Le CMUP est recalculé à chaque entrée de stock
 */
@Entity
@Table(name = "stock_cmup", uniqueConstraints = {
        @UniqueConstraint(columnNames = { "id_article", "id_depot" })
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StockCmup {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_stock_cmup")
    private Long idStockCmup;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_article", nullable = false)
    private Article article;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_depot", nullable = false)
    private Depot depot;

    /**
     * Quantité totale en stock
     */
    @Builder.Default
    @Column(name = "quantite_totale", precision = 15, scale = 4, nullable = false)
    private BigDecimal quantiteTotale = BigDecimal.ZERO;

    /**
     * Valeur totale du stock
     */
    @Builder.Default
    @Column(name = "valeur_totale", precision = 15, scale = 2, nullable = false)
    private BigDecimal valeurTotale = BigDecimal.ZERO;

    /**
     * Coût Moyen Unitaire Pondéré actuel
     * CMUP = Valeur Totale / Quantité Totale
     */
    @Builder.Default
    @Column(name = "cmup_actuel", precision = 15, scale = 4, nullable = false)
    private BigDecimal cmupActuel = BigDecimal.ZERO;

    /**
     * Dernier coût d'entrée
     */
    @Column(name = "dernier_cout_entree", precision = 15, scale = 4)
    private BigDecimal dernierCoutEntree;

    /**
     * Date du dernier mouvement
     */
    @Column(name = "date_dernier_mouvement")
    private LocalDateTime dateDernierMouvement;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    /**
     * Recalcule le CMUP après une entrée de stock
     * Nouvelle CMUP = (Ancienne Valeur + Nouvelle Valeur) / (Ancienne Quantité +
     * Nouvelle Quantité)
     */
    public void recalculerCmupEntree(BigDecimal nouvelleQuantite, BigDecimal nouveauCoutUnitaire) {
        BigDecimal nouvelleValeur = nouvelleQuantite.multiply(nouveauCoutUnitaire);
        BigDecimal nouvelleValeurTotale = this.valeurTotale.add(nouvelleValeur);
        BigDecimal nouvelleQuantiteTotale = this.quantiteTotale.add(nouvelleQuantite);

        if (nouvelleQuantiteTotale.compareTo(BigDecimal.ZERO) > 0) {
            this.cmupActuel = nouvelleValeurTotale.divide(nouvelleQuantiteTotale, 4, java.math.RoundingMode.HALF_UP);
        }

        this.valeurTotale = nouvelleValeurTotale;
        this.quantiteTotale = nouvelleQuantiteTotale;
        this.dernierCoutEntree = nouveauCoutUnitaire;
        this.dateDernierMouvement = LocalDateTime.now();
    }

    /**
     * Met à jour après une sortie de stock
     * Le CMUP ne change pas pour les sorties, seulement les quantités et valeurs
     */
    public void mettreAJourSortie(BigDecimal quantiteSortie) {
        BigDecimal valeurSortie = quantiteSortie.multiply(this.cmupActuel);
        this.quantiteTotale = this.quantiteTotale.subtract(quantiteSortie);
        this.valeurTotale = this.valeurTotale.subtract(valeurSortie);

        if (this.quantiteTotale.compareTo(BigDecimal.ZERO) < 0) {
            this.quantiteTotale = BigDecimal.ZERO;
        }
        if (this.valeurTotale.compareTo(BigDecimal.ZERO) < 0) {
            this.valeurTotale = BigDecimal.ZERO;
        }

        this.dateDernierMouvement = LocalDateTime.now();
    }
}
