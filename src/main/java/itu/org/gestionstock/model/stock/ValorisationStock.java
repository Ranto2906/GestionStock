package itu.org.gestionstock.model.stock;

import itu.org.gestionstock.model.article.Article;
import itu.org.gestionstock.model.stock.enums.MethodeValorisation;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Entité pour stocker l'historique de valorisation du stock
 * Permet de suivre l'évolution des coûts selon la méthode choisie (FIFO, LIFO,
 * CMUP)
 * Clôture mensuelle : gel des coûts / mouvements rétrodatés sous contrôle
 */
@Entity
@Table(name = "valorisation_stock")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ValorisationStock {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_valorisation_stock")
    private Long idValorisationStock;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_article", nullable = false)
    private Article article;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_depot")
    private Depot depot;

    @Column(name = "date_valorisation", nullable = false)
    private LocalDate dateValorisation;

    @Enumerated(EnumType.STRING)
    @Column(name = "methode_valorisation", length = 10, nullable = false)
    private MethodeValorisation methodeValorisation;

    @Column(name = "quantite_stock", precision = 15, scale = 4, nullable = false)
    private BigDecimal quantiteStock;

    @Column(name = "cout_unitaire", precision = 15, scale = 4, nullable = false)
    private BigDecimal coutUnitaire;

    @Column(name = "valeur_stock", precision = 15, scale = 2, nullable = false)
    private BigDecimal valeurStock;

    @Column(name = "cout_moyen_pondere", precision = 15, scale = 4)
    private BigDecimal coutMoyenPondere;

    @Column(name = "cout_fifo", precision = 15, scale = 4)
    private BigDecimal coutFifo;

    @Column(name = "cout_lifo", precision = 15, scale = 4)
    private BigDecimal coutLifo;

    /**
     * Indique si cette valorisation est une clôture mensuelle (gelée)
     */
    @Builder.Default
    @Column(name = "est_cloture")
    private Boolean estCloture = false;

    @Column(name = "periode_cloture")
    private String periodeCloture; // Format YYYY-MM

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
}
