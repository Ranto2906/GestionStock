package itu.org.gestionstock.model.stock;
import itu.org.gestionstock.model.article.LotArticle;
import itu.org.gestionstock.model.article.Article;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "stock")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Stock {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_stock")
    private Long idStock;

    @Column(name = "date_peremption")
    private LocalDate datePeremption;

    @Builder.Default
    @Column(name = "quantite_disponible", precision = 15, scale = 4, nullable = false)
    private BigDecimal quantiteDisponible = BigDecimal.ZERO;

    @Builder.Default
    @Column(name = "quantite_reservee", precision = 15, scale = 4, nullable = false)
    private BigDecimal quantiteReservee = BigDecimal.ZERO;

    @Builder.Default
    @Column(name = "quantite_bloquee", precision = 15, scale = 4, nullable = false)
    private BigDecimal quantiteBloquee = BigDecimal.ZERO;

    @Column(name = "cout_unitaire", precision = 15, scale = 4)
    private BigDecimal coutUnitaire;

    @Column(name = "date_entree")
    private LocalDate dateEntree;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_emplacement", nullable = false)
    private Emplacement emplacement;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_depot", nullable = false)
    private Depot depot;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_article", nullable = false)
    private Article article;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_lot_article", nullable = false)
    private LotArticle lotArticle;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (dateEntree == null) {
            dateEntree = LocalDate.now();
        }
    }
}
