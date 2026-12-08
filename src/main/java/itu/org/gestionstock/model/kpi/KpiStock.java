package itu.org.gestionstock.model.kpi;
import itu.org.gestionstock.model.stock.Depot;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "kpi_stock")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class KpiStock {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_kpi_stock")
    private Long idKpiStock;

    @Column(name = "periode", nullable = false)
    private LocalDate periode;

    @Column(name = "valeur_stock_total", precision = 15, scale = 2)
    private BigDecimal valeurStockTotal;

    @Column(name = "rotation_stock", precision = 10, scale = 2)
    private BigDecimal rotationStock;

    @Column(name = "taux_precision", precision = 5, scale = 2)
    private BigDecimal tauxPrecision;

    @Column(name = "valeur_obsolescence", precision = 15, scale = 2)
    private BigDecimal valeurObsolescence;

    @Column(name = "productivite_picking", precision = 10, scale = 2)
    private BigDecimal productivitePicking;

    @Column(name = "taux_erreurs_picking", precision = 5, scale = 2)
    private BigDecimal tauxErreursPicking;

    @Column(name = "delai_reception", precision = 10, scale = 2)
    private BigDecimal delaiReception;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "depot_id")
    private Depot depot;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
