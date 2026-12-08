package itu.org.gestionstock.dto.stock;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * DTO pour les rapports de valorisation
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RapportValorisationDTO {

    /**
     * Période du rapport
     */
    private Integer mois;
    private Integer annee;
    private LocalDate dateDebut;
    private LocalDate dateFin;

    /**
     * Totaux de valorisation
     */
    private BigDecimal valeurTotaleFifo;
    private BigDecimal valeurTotaleLifo;
    private BigDecimal valeurTotaleCmup;

    /**
     * Écarts globaux
     */
    private BigDecimal ecartTotalFifoCmup;
    private BigDecimal ecartTotalLifoCmup;
    private BigDecimal pctEcartFifoCmup;
    private BigDecimal pctEcartLifoCmup;

    /**
     * Statistiques
     */
    private Integer nbArticles;
    private Integer nbArticlesAvecEcart;
    private Integer nbArticlesEnRupture;
    private Integer nbLotsExpires;

    /**
     * Détail par article
     */
    private List<DetailArticleValorisationDTO> detailArticles;

    /**
     * Variations de coût
     */
    private List<VariationCoutDTO> variationsCout;

    /**
     * Analyse des marges
     */
    private BigDecimal margeBruteTotale;
    private BigDecimal ecartMargeTotale;
    private BigDecimal tauxMargeMoyen;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class DetailArticleValorisationDTO {
        private Long articleId;
        private String codeArticle;
        private String designation;
        private String famille;
        private String methodeValorisation;

        private BigDecimal quantiteStock;
        private String unite;

        private BigDecimal coutFifo;
        private BigDecimal coutLifo;
        private BigDecimal coutCmup;

        private BigDecimal valeurFifo;
        private BigDecimal valeurLifo;
        private BigDecimal valeurCmup;

        private BigDecimal ecartFifoCmup;
        private BigDecimal ecartLifoCmup;
        private BigDecimal pctEcart;

        /**
         * Variation par rapport au mois précédent
         */
        private BigDecimal variationCout;
        private BigDecimal pctVariationCout;

        /**
         * Indicateur de significativité de l'écart
         */
        private String niveauEcart; // FAIBLE, MOYEN, ELEVE
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class VariationCoutDTO {
        private Long articleId;
        private String codeArticle;
        private String designation;

        private BigDecimal coutPrecedent;
        private BigDecimal coutActuel;
        private BigDecimal variation;
        private BigDecimal pctVariation;

        private String sens; // HAUSSE, BAISSE, STABLE
        private LocalDate dateDernierMouvement;
    }
}
