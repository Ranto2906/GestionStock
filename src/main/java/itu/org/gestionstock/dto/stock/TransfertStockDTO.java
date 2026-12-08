package itu.org.gestionstock.dto.stock;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

import java.math.BigDecimal;

/**
 * DTO pour les transferts de stock entre dépôts
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransfertStockDTO {

    @NotNull(message = "L'article est obligatoire")
    private Long articleId;

    @NotNull(message = "Le dépôt d'origine est obligatoire")
    private Long depotOrigineId;

    @NotNull(message = "Le dépôt de destination est obligatoire")
    private Long depotDestinationId;

    private Long emplacementOrigineId;
    private Long emplacementDestinationId;

    @NotNull(message = "La quantité est obligatoire")
    @Positive(message = "La quantité doit être positive")
    private BigDecimal quantite;

    private String motif;
    private String referenceDocument;
}
