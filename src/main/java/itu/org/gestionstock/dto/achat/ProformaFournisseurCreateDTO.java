package itu.org.gestionstock.dto.achat;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * DTO pour l'enregistrement d'un proforma fournisseur
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProformaFournisseurCreateDTO {

    @NotNull(message = "La consultation est obligatoire")
    private Long consultationId;

    @NotNull(message = "Le fournisseur est obligatoire")
    private Long fournisseurId;

    @NotBlank(message = "Le numéro de proforma est obligatoire")
    private String numeroProforma;

    @NotNull(message = "La date du proforma est obligatoire")
    private LocalDate dateProforma;

    @NotNull(message = "La date de validité est obligatoire")
    @Future(message = "La date de validité doit être dans le futur")
    private LocalDate dateValidite;

    @NotNull(message = "Le délai de livraison est obligatoire")
    @Positive(message = "Le délai de livraison doit être positif")
    private Integer delaiLivraison;

    private String conditionsPaiement;
    
    private String remarques;

    private BigDecimal montantHt;
    
    private BigDecimal montantTva;
    
    private BigDecimal montantTtc;
    
    private String devise;

    private List<LigneProformaCreateDTO> lignes;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LigneProformaCreateDTO {
        
        @NotNull(message = "L'article est obligatoire")
        private Long articleId;

        @NotNull(message = "La quantité est obligatoire")
        @Positive(message = "La quantité doit être positive")
        private BigDecimal quantite;

        @NotNull(message = "Le prix unitaire est obligatoire")
        @Positive(message = "Le prix unitaire doit être positif")
        private BigDecimal prixUnitaire;

        private String remarque;
    }
}
