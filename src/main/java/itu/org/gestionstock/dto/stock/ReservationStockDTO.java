package itu.org.gestionstock.dto.stock;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * DTO pour la demande de réservation de stock
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReservationStockDTO {

    private Long idReservation;
    private Long articleId;
    private Long depotId;
    private Long commandeClientId;
    private Long ligneCommandeId;

    private BigDecimal quantiteDemandee;
    private LocalDate dateExpiration;

    /**
     * Si true, utilise l'allocation FIFO/FEFO automatique
     */
    @Builder.Default
    private Boolean allocationAutomatique = true;

    /**
     * Forcer un lot spécifique
     */
    private String numeroLotForce;

    /**
     * Priorité de la réservation (1 = haute, 3 = basse)
     */
    @Builder.Default
    private Integer priorite = 2;

    private String commentaire;
}
