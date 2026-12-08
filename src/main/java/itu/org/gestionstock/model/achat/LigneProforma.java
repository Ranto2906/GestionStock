package itu.org.gestionstock.model.achat;

import itu.org.gestionstock.model.article.Article;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

/**
 * Ligne de Pro-forma - Détail des articles d'un pro-forma fournisseur
 */
@Entity
@Table(name = "ligne_proforma")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LigneProforma {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_ligne_proforma")
    private Long idLigneProforma;

    @Column(name = "quantite", precision = 15, scale = 4, nullable = false)
    private BigDecimal quantite;

    @Column(name = "prix_unitaire", precision = 15, scale = 4, nullable = false)
    private BigDecimal prixUnitaire;

    @Builder.Default
    @Column(name = "remise_ligne", precision = 5, scale = 2)
    private BigDecimal remiseLigne = BigDecimal.ZERO;

    @Column(name = "taux_tva", precision = 5, scale = 2)
    private BigDecimal tauxTva;

    @Column(name = "montant_ligne", precision = 15, scale = 2)
    private BigDecimal montantLigne;

    @Column(name = "delai_specifique_jours")
    private Integer delaiSpecifiqueJours;

    @Column(name = "commentaire", columnDefinition = "TEXT")
    private String commentaire;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_proforma", nullable = false)
    private ProformaFournisseur proforma;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_article", nullable = false)
    private Article article;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_ligne_da")
    private LigneDemandeAchat ligneDa; // Lien vers ligne DA d'origine

    /**
     * Calcule le montant de la ligne
     */
    public BigDecimal calculateMontantLigne() {
        BigDecimal montant = quantite.multiply(prixUnitaire);
        if (remiseLigne != null && remiseLigne.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal remise = montant.multiply(remiseLigne).divide(BigDecimal.valueOf(100));
            montant = montant.subtract(remise);
        }
        return montant;
    }

    @PrePersist
    @PreUpdate
    protected void calculateMontant() {
        montantLigne = calculateMontantLigne();
    }
}
