package itu.org.gestionstock.dto.stock;

import itu.org.gestionstock.model.stock.enums.TypeMouvement;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO pour afficher l'état complet du stock d'un article
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EtatStockDTO {

    private Long articleId;
    private String codeArticle;
    private String designationArticle;
    private String familleArticle;
    private String uniteStock;

    /**
     * Quantités globales
     */
    private BigDecimal quantiteTotale;
    private BigDecimal quantiteDisponible;
    private BigDecimal quantiteReservee;
    private BigDecimal quantiteBloquee;

    /**
     * Seuils
     */
    private BigDecimal seuilReappro;
    private BigDecimal stockSecurite;
    private BigDecimal stockMax;

    /**
     * Valorisation
     */
    private ValorisationDTO valorisation;

    /**
     * Détail par lot (pour FIFO/FEFO)
     */
    private List<DetailLotDTO> detailsParLot;

    /**
     * Détail par dépôt
     */
    private List<DetailDepotDTO> detailsParDepot;

    /**
     * Derniers mouvements
     */
    private List<MouvementDTO> derniersMouvements;

    /**
     * Indicateurs
     */
    private Boolean enRupture;
    private Boolean sousSeuilReappro;
    private Boolean surstock;
    private Integer joursDeStock; // Rotation

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DetailLotDTO {
        private Long lotId;
        private String numeroLot;
        private String numeroSerie;
        private LocalDate dateEntree;
        private LocalDate datePeremption;
        private BigDecimal quantiteRestante;
        private BigDecimal coutUnitaire;
        private BigDecimal valeur;
        private String statut;
        private Boolean estExpire;
        private Long joursAvantExpiration;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DetailDepotDTO {
        private Long depotId;
        private String codeDepot;
        private String nomDepot;
        private BigDecimal quantiteDisponible;
        private BigDecimal quantiteReservee;
        private BigDecimal valeurStock;
        private BigDecimal coutMoyen;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MouvementDTO {
        private Long mouvementId;
        private String numeroMouvement;
        private LocalDateTime dateMouvement;
        private TypeMouvement typeMouvement;
        private String sens;
        private BigDecimal quantite;
        private BigDecimal coutUnitaire;
        private BigDecimal valeur;
        private String referenceDocument;
        private String utilisateur;
    }
}
