package itu.org.gestionstock.model.finance;

import itu.org.gestionstock.model.article.Article;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "ligne_facture_client")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LigneFactureClient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_ligne_facture_client")
    private Long idLigneFactureClient;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_facture_client", nullable = false)
    private FactureClient factureClient;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_article", nullable = false)
    private Article article;

    @Column(name = "quantite", precision = 15, scale = 3, nullable = false)
    private BigDecimal quantite;

    @Column(name = "prix_unitaire", precision = 15, scale = 2, nullable = false)
    private BigDecimal prixUnitaire;

    @Column(name = "remise_ligne", precision = 5, scale = 2)
    @Builder.Default
    private BigDecimal remiseLigne = BigDecimal.ZERO;

    @Column(name = "taux_tva", precision = 5, scale = 2)
    @Builder.Default
    private BigDecimal tauxTva = new BigDecimal("20.00");

    @Column(name = "montant_ht", precision = 15, scale = 2)
    private BigDecimal montantHt;

    @Column(name = "montant_tva", precision = 15, scale = 2)
    private BigDecimal montantTva;

    @Column(name = "montant_ttc", precision = 15, scale = 2)
    private BigDecimal montantTtc;

    /**
     * Calcule les montants de la ligne
     */
    @PrePersist
    @PreUpdate
    public void calculerMontants() {
        if (quantite != null && prixUnitaire != null) {
            BigDecimal base = prixUnitaire.multiply(quantite);

            // Appliquer la remise
            if (remiseLigne != null && remiseLigne.compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal remise = base.multiply(remiseLigne).divide(new BigDecimal("100"), 2,
                        java.math.RoundingMode.HALF_UP);
                base = base.subtract(remise);
            }

            this.montantHt = base;

            // Calculer TVA
            if (tauxTva != null && tauxTva.compareTo(BigDecimal.ZERO) > 0) {
                this.montantTva = base.multiply(tauxTva).divide(new BigDecimal("100"), 2,
                        java.math.RoundingMode.HALF_UP);
            } else {
                this.montantTva = BigDecimal.ZERO;
            }

            this.montantTtc = this.montantHt.add(this.montantTva);
        }
    }
}
