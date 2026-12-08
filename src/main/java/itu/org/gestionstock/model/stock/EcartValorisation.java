package itu.org.gestionstock.model.stock;

import itu.org.gestionstock.model.article.Article;
import itu.org.gestionstock.model.auth.Utilisateur;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Entité pour gérer les écarts de valorisation entre différentes méthodes
 * Permet le suivi des variations de coût et l'analyse des écarts de marge
 */
@Entity
@Table(name = "ecart_valorisation")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EcartValorisation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_ecart_valorisation")
    private Long idEcartValorisation;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_article", nullable = false)
    private Article article;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_depot")
    private Depot depot;

    /**
     * Période de calcul
     */
    @Column(name = "date_calcul", nullable = false)
    private LocalDate dateCalcul;

    @Column(name = "mois", nullable = false)
    private Integer mois;

    @Column(name = "annee", nullable = false)
    private Integer annee;

    /**
     * Quantité en stock au moment du calcul
     */
    @Column(name = "quantite_stock", precision = 15, scale = 4, nullable = false)
    private BigDecimal quantiteStock;

    /**
     * Valorisations selon chaque méthode
     */
    @Column(name = "valeur_fifo", precision = 18, scale = 2)
    private BigDecimal valeurFifo;

    @Column(name = "valeur_lifo", precision = 18, scale = 2)
    private BigDecimal valeurLifo;

    @Column(name = "valeur_cmup", precision = 18, scale = 2)
    private BigDecimal valeurCmup;

    /**
     * Écarts calculés (par rapport au CMUP comme référence)
     */
    @Column(name = "ecart_fifo_cmup", precision = 18, scale = 2)
    private BigDecimal ecartFifoCmup;

    @Column(name = "ecart_lifo_cmup", precision = 18, scale = 2)
    private BigDecimal ecartLifoCmup;

    @Column(name = "ecart_fifo_lifo", precision = 18, scale = 2)
    private BigDecimal ecartFifoLifo;

    /**
     * Pourcentages d'écart
     */
    @Column(name = "pct_ecart_fifo_cmup", precision = 8, scale = 4)
    private BigDecimal pctEcartFifoCmup;

    @Column(name = "pct_ecart_lifo_cmup", precision = 8, scale = 4)
    private BigDecimal pctEcartLifoCmup;

    /**
     * Coûts unitaires
     */
    @Column(name = "cout_fifo", precision = 15, scale = 4)
    private BigDecimal coutFifo;

    @Column(name = "cout_lifo", precision = 15, scale = 4)
    private BigDecimal coutLifo;

    @Column(name = "cout_cmup", precision = 15, scale = 4)
    private BigDecimal coutCmup;

    /**
     * Variation par rapport à la période précédente
     */
    @Column(name = "variation_cout_cmup", precision = 15, scale = 4)
    private BigDecimal variationCoutCmup;

    @Column(name = "pct_variation_cout", precision = 8, scale = 4)
    private BigDecimal pctVariationCout;

    /**
     * Indicateurs de marge
     */
    @Column(name = "prix_vente_moyen", precision = 15, scale = 4)
    private BigDecimal prixVenteMoyen;

    @Column(name = "marge_brute_cmup", precision = 18, scale = 2)
    private BigDecimal margeBruteCmup;

    @Column(name = "marge_brute_fifo", precision = 18, scale = 2)
    private BigDecimal margeBruteFifo;

    @Column(name = "ecart_marge", precision = 18, scale = 2)
    private BigDecimal ecartMarge;

    /**
     * Type de calcul
     */
    @Column(name = "type_calcul", length = 30)
    private String typeCalcul; // QUOTIDIEN, MENSUEL, CLOTURE

    /**
     * Référence à la clôture si applicable
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_valorisation_stock")
    private ValorisationStock valorisationStock;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_utilisateur")
    private Utilisateur utilisateur;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (dateCalcul == null) {
            dateCalcul = LocalDate.now();
        }
        calculerEcarts();
    }

    /**
     * Calcule les écarts entre méthodes de valorisation
     */
    public void calculerEcarts() {
        // Écarts par rapport au CMUP
        if (valeurCmup != null && valeurFifo != null) {
            ecartFifoCmup = valeurFifo.subtract(valeurCmup);
            if (valeurCmup.compareTo(BigDecimal.ZERO) > 0) {
                pctEcartFifoCmup = ecartFifoCmup.multiply(new BigDecimal("100"))
                        .divide(valeurCmup, 4, java.math.RoundingMode.HALF_UP);
            }
        }

        if (valeurCmup != null && valeurLifo != null) {
            ecartLifoCmup = valeurLifo.subtract(valeurCmup);
            if (valeurCmup.compareTo(BigDecimal.ZERO) > 0) {
                pctEcartLifoCmup = ecartLifoCmup.multiply(new BigDecimal("100"))
                        .divide(valeurCmup, 4, java.math.RoundingMode.HALF_UP);
            }
        }

        // Écart FIFO vs LIFO
        if (valeurFifo != null && valeurLifo != null) {
            ecartFifoLifo = valeurFifo.subtract(valeurLifo);
        }

        // Écart de marge si prix de vente disponible
        if (prixVenteMoyen != null && quantiteStock != null && quantiteStock.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal valeurVente = prixVenteMoyen.multiply(quantiteStock);
            if (valeurCmup != null) {
                margeBruteCmup = valeurVente.subtract(valeurCmup);
            }
            if (valeurFifo != null) {
                margeBruteFifo = valeurVente.subtract(valeurFifo);
            }
            if (margeBruteCmup != null && margeBruteFifo != null) {
                ecartMarge = margeBruteFifo.subtract(margeBruteCmup);
            }
        }
    }
}
