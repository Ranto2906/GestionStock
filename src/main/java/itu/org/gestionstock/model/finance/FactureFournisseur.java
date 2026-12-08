package itu.org.gestionstock.model.finance;
import itu.org.gestionstock.model.achat.Reception;
import itu.org.gestionstock.model.achat.BonCommande;
import itu.org.gestionstock.model.fournisseur.Fournisseur;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "facture_fournisseur", uniqueConstraints = {
        @UniqueConstraint(columnNames = { "numero_facture", "id_fournisseur" })
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FactureFournisseur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_facture_fournisseur")
    private Long idFactureFournisseur;

    @Column(name = "numero_facture", length = 100, nullable = false)
    private String numeroFacture;

    @Column(name = "date_facture")
    private LocalDate dateFacture;

    @Column(name = "date_echeance")
    private LocalDate dateEcheance;

    @Column(name = "montant_ht", precision = 15, scale = 2)
    private BigDecimal montantHt;

    @Column(name = "montant_tva", precision = 15, scale = 2)
    private BigDecimal montantTva;

    @Column(name = "montant_ttc", precision = 15, scale = 2)
    private BigDecimal montantTtc;

    @Builder.Default
    @Column(name = "statut", length = 30)
    private String statut = "EN_ATTENTE";

    @Column(name = "statut_3way_match", length = 20)
    private String statut3wayMatch;

    @Column(name = "date_rapprochement")
    private LocalDate dateRapprochement;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_bon_commande", nullable = false)
    private BonCommande bonCommande;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_fournisseur", nullable = false)
    private Fournisseur fournisseur;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reception_id")
    private Reception reception;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (dateFacture == null) {
            dateFacture = LocalDate.now();
        }
    }
}
