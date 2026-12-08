package itu.org.gestionstock.model.kpi;
import itu.org.gestionstock.model.organisation.Site;
import itu.org.gestionstock.model.auth.Utilisateur;
import itu.org.gestionstock.model.fournisseur.Fournisseur;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "kpi_achats")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class KpiAchats {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_kpi_achats")
    private Long idKpiAchats;

    @Column(name = "periode", nullable = false)
    private LocalDate periode;

    @Column(name = "nb_demandes")
    private Integer nbDemandes;

    @Column(name = "nb_commandes")
    private Integer nbCommandes;

    @Column(name = "delai_moyen_da_bc", precision = 10, scale = 2)
    private BigDecimal delaiMoyenDaBc;

    @Column(name = "taux_conformite_reception", precision = 5, scale = 2)
    private BigDecimal tauxConformiteReception;

    @Column(name = "taux_litiges_facture", precision = 5, scale = 2)
    private BigDecimal tauxLitigesFacture;

    @Column(name = "montant_achats", precision = 15, scale = 2)
    private BigDecimal montantAchats;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "acheteur_id")
    private Utilisateur acheteur;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fournisseur_id")
    private Fournisseur fournisseur;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "site_id")
    private Site site;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
