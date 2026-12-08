package itu.org.gestionstock.model.stock;

import itu.org.gestionstock.model.article.Article;
import itu.org.gestionstock.model.article.LotArticle;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Table de stock avec valorisation intégrée
 * Gère le stock FIFO avec les entrées chronologiques
 */
@Entity
@Table(name = "stock_fifo")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StockFifo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_stock_fifo")
    private Long idStockFifo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_article", nullable = false)
    private Article article;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_depot", nullable = false)
    private Depot depot;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_emplacement")
    private Emplacement emplacement;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_lot_article")
    private LotArticle lotArticle;

    /**
     * Référence du mouvement d'entrée qui a créé cette ligne
     */
    @Column(name = "reference_entree", length = 100)
    private String referenceEntree;

    /**
     * Date d'entrée en stock (utilisée pour FIFO/LIFO)
     */
    @Column(name = "date_entree", nullable = false)
    private LocalDateTime dateEntree;

    /**
     * Date de péremption (utilisée pour FEFO)
     */
    @Column(name = "date_peremption")
    private LocalDate datePeremption;

    /**
     * Quantité initiale entrée
     */
    @Column(name = "quantite_initiale", precision = 15, scale = 4, nullable = false)
    private BigDecimal quantiteInitiale;

    /**
     * Quantité restante disponible
     */
    @Column(name = "quantite_restante", precision = 15, scale = 4, nullable = false)
    private BigDecimal quantiteRestante;

    /**
     * Coût unitaire d'acquisition
     */
    @Column(name = "cout_unitaire", precision = 15, scale = 4, nullable = false)
    private BigDecimal coutUnitaire;

    /**
     * Valeur restante en stock
     */
    @Column(name = "valeur_restante", precision = 15, scale = 2)
    private BigDecimal valeurRestante;

    /**
     * Indique si cette entrée est complètement épuisée
     */
    @Builder.Default
    @Column(name = "est_epuise")
    private Boolean estEpuise = false;

    /**
     * Numéro d'ordre pour FIFO (plus petit = plus ancien)
     */
    @Column(name = "ordre_fifo")
    private Long ordreFifo;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (dateEntree == null) {
            dateEntree = LocalDateTime.now();
        }
        // Calculer la valeur restante
        if (quantiteRestante != null && coutUnitaire != null) {
            valeurRestante = quantiteRestante.multiply(coutUnitaire);
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
        // Mettre à jour la valeur restante
        if (quantiteRestante != null && coutUnitaire != null) {
            valeurRestante = quantiteRestante.multiply(coutUnitaire);
        }
        // Marquer comme épuisé si quantité = 0
        if (quantiteRestante != null && quantiteRestante.compareTo(BigDecimal.ZERO) <= 0) {
            estEpuise = true;
        }
    }
}
