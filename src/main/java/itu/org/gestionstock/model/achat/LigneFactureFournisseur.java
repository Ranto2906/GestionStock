package itu.org.gestionstock.model.achat;

import itu.org.gestionstock.model.article.Article;
import itu.org.gestionstock.model.finance.FactureFournisseur;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

/**
 * Ligne Facture Fournisseur - Détail des lignes pour le 3-way match
 */
@Entity
@Table(name = "ligne_facture_fournisseur")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LigneFactureFournisseur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_ligne_facture")
    private Long idLigneFacture;

    @Column(name = "quantite_facturee", precision = 15, scale = 4, nullable = false)
    private BigDecimal quantiteFacturee;

    @Column(name = "prix_unitaire", precision = 15, scale = 4, nullable = false)
    private BigDecimal prixUnitaire;

    @Builder.Default
    @Column(name = "remise_ligne", precision = 5, scale = 2)
    private BigDecimal remiseLigne = BigDecimal.ZERO;

    @Column(name = "taux_tva", precision = 5, scale = 2)
    private BigDecimal tauxTva;

    @Column(name = "montant_ht", precision = 15, scale = 2)
    private BigDecimal montantHt;

    @Column(name = "montant_tva", precision = 15, scale = 2)
    private BigDecimal montantTva;

    @Column(name = "montant_ttc", precision = 15, scale = 2)
    private BigDecimal montantTtc;

    @Column(name = "commentaire", columnDefinition = "TEXT")
    private String commentaire;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_facture_fournisseur", nullable = false)
    private FactureFournisseur factureFournisseur;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_article", nullable = false)
    private Article article;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_ligne_bc")
    private LigneBonCommande ligneBc;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_ligne_reception")
    private LigneReception ligneReception;

    /**
     * Calcule les montants de la ligne
     */
    @PrePersist
    @PreUpdate
    protected void calculateMontants() {
        // Montant HT
        BigDecimal montantBrut = quantiteFacturee.multiply(prixUnitaire);
        if (remiseLigne != null && remiseLigne.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal remise = montantBrut.multiply(remiseLigne).divide(BigDecimal.valueOf(100));
            montantHt = montantBrut.subtract(remise);
        } else {
            montantHt = montantBrut;
        }
        
        // Montant TVA
        if (tauxTva != null && tauxTva.compareTo(BigDecimal.ZERO) > 0) {
            montantTva = montantHt.multiply(tauxTva).divide(BigDecimal.valueOf(100));
        } else {
            montantTva = BigDecimal.ZERO;
        }
        
        // Montant TTC
        montantTtc = montantHt.add(montantTva != null ? montantTva : BigDecimal.ZERO);
    }
}
