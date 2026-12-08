package itu.org.gestionstock.model.kpi;
import itu.org.gestionstock.model.organisation.Site;
import itu.org.gestionstock.model.auth.Utilisateur;
import itu.org.gestionstock.model.client.Client;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "kpi_ventes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class KpiVentes {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_kpi_ventes")
    private Long idKpiVentes;

    @Column(name = "periode", nullable = false)
    private LocalDate periode;

    @Column(name = "ca_ht", precision = 15, scale = 2)
    private BigDecimal caHt;

    @Column(name = "ca_ttc", precision = 15, scale = 2)
    private BigDecimal caTtc;

    @Column(name = "marge_brute", precision = 15, scale = 2)
    private BigDecimal margeBrute;

    @Column(name = "taux_marge", precision = 5, scale = 2)
    private BigDecimal tauxMarge;

    @Column(name = "nb_commandes")
    private Integer nbCommandes;

    @Column(name = "taux_annulation", precision = 5, scale = 2)
    private BigDecimal tauxAnnulation;

    @Column(name = "montant_remises", precision = 15, scale = 2)
    private BigDecimal montantRemises;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "client_id")
    private Client client;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "commercial_id")
    private Utilisateur commercial;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "site_id")
    private Site site;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
