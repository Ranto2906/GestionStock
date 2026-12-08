package itu.org.gestionstock.dto.stock;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.*;

import java.math.BigDecimal;

/**
 * DTO pour les ajustements d'inventaire
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AjustementStockDTO {

    @NotNull(message = "L'article est obligatoire")
    private Long articleId;

    @NotNull(message = "Le dépôt est obligatoire")
    private Long depotId;

    private Long emplacementId;

    @NotNull(message = "La quantité physique est obligatoire")
    @PositiveOrZero(message = "La quantité physique doit être positive ou nulle")
    private BigDecimal quantitePhysique;

    private BigDecimal quantiteTheorique;

    private String motif;
    private String referenceDocument;
    private String commentaire;
}
