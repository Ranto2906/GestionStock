package itu.org.gestionstock.dto.stock;

import lombok.*;
import java.math.BigDecimal;
import java.util.List;

/**
 * DTO pour les résultats d'une opération de sortie
 * Contient le détail des lots utilisés selon FIFO/FEFO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResultatSortieDTO {

    private Boolean success;
    private String message;

    /**
     * Numéro du mouvement généré
     */
    private String numeroMouvement;

    /**
     * Quantité totale sortie
     */
    private BigDecimal quantiteSortie;

    /**
     * Coût moyen de la sortie
     */
    private BigDecimal coutMoyen;

    /**
     * Valeur totale de la sortie
     */
    private BigDecimal valeurTotale;

    /**
     * Détail des lots utilisés pour la sortie
     */
    private List<DetailSortieLotDTO> detailsLotsUtilises;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DetailSortieLotDTO {
        private String numeroLot;
        private BigDecimal quantitePrise;
        private BigDecimal coutUnitaire;
        private BigDecimal valeur;
        private BigDecimal quantiteRestanteApres;
    }
}
