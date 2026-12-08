package itu.org.gestionstock.dto.stock;

import itu.org.gestionstock.model.stock.enums.TypeMouvement;
import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;

/**
 * DTO pour les opérations de sortie de stock
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SortieStockDTO {

    @NotNull(message = "L'article est obligatoire")
    private Long articleId;

    @NotNull(message = "Le dépôt est obligatoire")
    private Long depotId;

    /**
     * Emplacement source (optionnel, sera déterminé automatiquement selon
     * FIFO/FEFO)
     */
    private Long emplacementId;

    @NotNull(message = "La quantité est obligatoire")
    @DecimalMin(value = "0.0001", message = "La quantité doit être positive")
    private BigDecimal quantite;

    /**
     * Numéro de lot spécifique (optionnel)
     * Si non spécifié, le système utilisera FIFO/FEFO
     */
    private String numeroLot;

    /**
     * Type de mouvement de sortie
     */
    @NotNull(message = "Le type de mouvement est obligatoire")
    private TypeMouvement typeMouvement;

    /**
     * Référence du document source (BL, Commande client, etc.)
     */
    private String referenceDocument;

    /**
     * ID du document d'origine
     */
    private Long origineId;

    /**
     * Origine du mouvement
     */
    private String origine;

    /**
     * Commentaire
     */
    private String commentaire;

    /**
     * Forcer l'utilisation d'un lot spécifique (ignorer FIFO)
     */
    @Builder.Default
    private Boolean forcerLot = false;
}
