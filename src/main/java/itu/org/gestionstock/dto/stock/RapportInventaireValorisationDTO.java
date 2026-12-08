package itu.org.gestionstock.dto.stock;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * DTO pour le rapport inventaire vs valorisation
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RapportInventaireValorisationDTO {

    private LocalDate dateRapport;
    private Long depotId;
    private String nomDepot;

    /**
     * Totaux inventaire
     */
    private BigDecimal valeurInventaireTheorique;
    private BigDecimal valeurInventairePhysique;
    private BigDecimal ecartInventaire;
    private BigDecimal pctEcartInventaire;

    /**
     * Statistiques
     */
    private Integer nbArticlesInventories;
    private Integer nbArticlesAvecEcart;
    private Integer nbArticlesSurplus;
    private Integer nbArticlesManquants;

    /**
     * Détail des écarts
     */
    private List<EcartInventaireDTO> ecarts;

    /**
     * Impact financier par méthode de valorisation
     */
    private BigDecimal impactFifo;
    private BigDecimal impactLifo;
    private BigDecimal impactCmup;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class EcartInventaireDTO {
        private Long articleId;
        private String codeArticle;
        private String designation;
        private String numeroLot;

        private BigDecimal quantiteTheorique;
        private BigDecimal quantitePhysique;
        private BigDecimal ecartQuantite;

        private BigDecimal coutUnitaire;
        private BigDecimal valeurEcart;

        private String typeEcart; // SURPLUS, MANQUANT
        private String causePresumee; // VOL, CASSE, ERREUR_SAISIE, PEREMPTION, INCONNU

        private LocalDate dateDernierMouvement;
        private String dernierMouvementPar;
    }
}
