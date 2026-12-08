package itu.org.gestionstock.model.finance;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "paiement_fournisseur")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaiementFournisseur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_paiement_fournisseur")
    private Long idPaiementFournisseur;

    @Column(name = "numero_paiement", length = 50, nullable = false, unique = true)
    private String numeroPaiement;

    @Column(name = "date_paiement")
    private LocalDate datePaiement;

    @Column(name = "montant", precision = 15, scale = 2, nullable = false)
    private BigDecimal montant;

    @Column(name = "mode_paiement", length = 30)
    private String modePaiement;

    @Column(name = "reference_paiement", length = 100)
    private String referencePaiement;

    @Builder.Default
    @Column(name = "statut", length = 30)
    private String statut = "VALIDE";

    @Column(name = "commentaire", columnDefinition = "TEXT")
    private String commentaire;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_facture_fournisseur", nullable = false)
    private FactureFournisseur factureFournisseur;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_caisse")
    private Caisse caisse;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (datePaiement == null) {
            datePaiement = LocalDate.now();
        }
    }
}
