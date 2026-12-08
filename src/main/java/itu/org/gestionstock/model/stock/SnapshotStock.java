package itu.org.gestionstock.model.stock;
import itu.org.gestionstock.model.article.Article;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "snapshot_stock", uniqueConstraints = {
        @UniqueConstraint(columnNames = { "date_snapshot", "depot_id", "article_id" })
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SnapshotStock {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_snapshot_stock")
    private Long idSnapshotStock;

    @Column(name = "date_snapshot", nullable = false)
    private LocalDate dateSnapshot;

    @Column(name = "quantite_disponible", precision = 15, scale = 4)
    private BigDecimal quantiteDisponible;

    @Column(name = "quantite_reservee", precision = 15, scale = 4)
    private BigDecimal quantiteReservee;

    @Column(name = "valeur_stock", precision = 15, scale = 2)
    private BigDecimal valeurStock;

    @Column(name = "cout_moyen", precision = 15, scale = 4)
    private BigDecimal coutMoyen;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "article_id")
    private Article article;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "depot_id")
    private Depot depot;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
