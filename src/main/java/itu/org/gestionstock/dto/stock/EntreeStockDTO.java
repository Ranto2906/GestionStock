package itu.org.gestionstock.dto.stock;

import itu.org.gestionstock.model.stock.enums.TypeMouvement;
import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * DTO pour les opérations d'entrée de stock
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EntreeStockDTO {

    @NotNull(message = "L'article est obligatoire")
    private Long articleId;

    @NotNull(message = "Le dépôt est obligatoire")
    private Long depotId;

    @NotNull(message = "L'emplacement est obligatoire")
    private Long emplacementId;

    @NotNull(message = "La quantité est obligatoire")
    @DecimalMin(value = "0.0001", message = "La quantité doit être positive")
    private BigDecimal quantite;

    @NotNull(message = "Le coût unitaire est obligatoire")
    @DecimalMin(value = "0", message = "Le coût unitaire ne peut pas être négatif")
    private BigDecimal coutUnitaire;

    /**
     * Numéro de lot (obligatoire si traçabilité lot activée sur la famille)
     */
    private String numeroLot;

    /**
     * Numéro de série (pour articles sérialisés)
     */
    private String numeroSerie;

    /**
     * Date de péremption (obligatoire si DLC/DLUO activée)
     */
    private LocalDate datePeremption;

    /**
     * Date de fabrication
     */
    private LocalDate dateFabrication;

    /**
     * Type de mouvement d'entrée
     */
    @NotNull(message = "Le type de mouvement est obligatoire")
    private TypeMouvement typeMouvement;

    /**
     * Référence du document source (BC, BL, etc.)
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
}
