package itu.org.gestionstock.model.achat;

import itu.org.gestionstock.model.auth.Utilisateur;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 3-Way Match - Rapprochement BC / BR / Facture
 * Détecte les écarts entre commande, réception et facturation
 */
@Entity
@Table(name = "three_way_match")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ThreeWayMatch {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_match")
    private Long idMatch;

    @Column(name = "date_rapprochement")
    private LocalDateTime dateRapprochement;

    @Builder.Default
    @Column(name = "statut_match", length = 30)
    private String statutMatch = "EN_COURS"; // EN_COURS, CONFORME, ECART_DETECTE, VALIDE_MANUELLEMENT

    // Quantités
    @Column(name = "quantite_commandee", precision = 15, scale = 4)
    private BigDecimal quantiteCommandee;

    @Column(name = "quantite_recue", precision = 15, scale = 4)
    private BigDecimal quantiteRecue;

    @Column(name = "quantite_facturee", precision = 15, scale = 4)
    private BigDecimal quantiteFacturee;

    @Column(name = "ecart_quantite_bc_br", precision = 15, scale = 4)
    private BigDecimal ecartQuantiteBcBr;

    @Column(name = "ecart_quantite_br_facture", precision = 15, scale = 4)
    private BigDecimal ecartQuantiteBrFacture;

    // Prix
    @Column(name = "prix_commande", precision = 15, scale = 4)
    private BigDecimal prixCommande;

    @Column(name = "prix_facture", precision = 15, scale = 4)
    private BigDecimal prixFacture;

    @Column(name = "ecart_prix", precision = 15, scale = 4)
    private BigDecimal ecartPrix;

    @Column(name = "ecart_prix_pourcentage", precision = 5, scale = 2)
    private BigDecimal ecartPrixPourcentage;

    // Montants
    @Column(name = "montant_commande", precision = 15, scale = 2)
    private BigDecimal montantCommande;

    @Column(name = "montant_reception", precision = 15, scale = 2)
    private BigDecimal montantReception;

    @Column(name = "montant_facture", precision = 15, scale = 2)
    private BigDecimal montantFacture;

    @Column(name = "ecart_montant", precision = 15, scale = 2)
    private BigDecimal ecartMontant;

    // Validation
    @Builder.Default
    @Column(name = "tolerance_prix_depassee")
    private Boolean tolerancePrixDepassee = false;

    @Builder.Default
    @Column(name = "tolerance_quantite_depassee")
    private Boolean toleranceQuantiteDepassee = false;

    @Builder.Default
    @Column(name = "validation_requise")
    private Boolean validationRequise = false;

    @Column(name = "motif_ecart", columnDefinition = "TEXT")
    private String motifEcart;

    @Column(name = "commentaire_validation", columnDefinition = "TEXT")
    private String commentaireValidation;

    @Column(name = "date_validation")
    private LocalDateTime dateValidation;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_ligne_bc", nullable = false)
    private LigneBonCommande ligneBc;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_ligne_reception")
    private LigneReception ligneReception;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_ligne_facture")
    private LigneFactureFournisseur ligneFacture;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "valide_par")
    private Utilisateur validePar;

    @PrePersist
    protected void onCreate() {
        if (dateRapprochement == null) {
            dateRapprochement = LocalDateTime.now();
        }
    }

    /**
     * Calcule tous les écarts et détermine le statut du match
     */
    public void calculateEcarts(BigDecimal tolerancePrix, BigDecimal toleranceQuantite) {
        // Écarts quantité
        if (quantiteCommandee != null && quantiteRecue != null) {
            ecartQuantiteBcBr = quantiteCommandee.subtract(quantiteRecue);
        }
        if (quantiteRecue != null && quantiteFacturee != null) {
            ecartQuantiteBrFacture = quantiteRecue.subtract(quantiteFacturee);
        }

        // Écart prix
        if (prixCommande != null && prixFacture != null) {
            ecartPrix = prixFacture.subtract(prixCommande);
            if (prixCommande.compareTo(BigDecimal.ZERO) > 0) {
                ecartPrixPourcentage = ecartPrix.multiply(BigDecimal.valueOf(100))
                    .divide(prixCommande, 2, java.math.RoundingMode.HALF_UP);
            }
        }

        // Écart montant
        if (montantCommande != null && montantFacture != null) {
            ecartMontant = montantFacture.subtract(montantCommande);
        }

        // Vérification des tolérances
        if (tolerancePrix != null && ecartPrixPourcentage != null) {
            tolerancePrixDepassee = ecartPrixPourcentage.abs().compareTo(tolerancePrix) > 0;
        }
        if (toleranceQuantite != null && ecartQuantiteBrFacture != null) {
            toleranceQuantiteDepassee = ecartQuantiteBrFacture.abs().compareTo(toleranceQuantite) > 0;
        }

        // Détermination du statut
        validationRequise = Boolean.TRUE.equals(tolerancePrixDepassee) || Boolean.TRUE.equals(toleranceQuantiteDepassee);
        
        if (!validationRequise) {
            statutMatch = "CONFORME";
        } else {
            statutMatch = "ECART_DETECTE";
        }
    }
}
