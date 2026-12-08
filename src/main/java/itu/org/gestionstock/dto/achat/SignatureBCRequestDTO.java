package itu.org.gestionstock.dto.achat;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.*;

/**
 * DTO pour la signature d'un bon de commande
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SignatureBCRequestDTO {

    @NotNull(message = "Le type de signature est obligatoire")
    @Pattern(regexp = "DG|DAF", message = "Type de signature invalide (DG ou DAF)")
    private String typeSignature;

    @NotNull(message = "L'action est obligatoire")
    @Pattern(regexp = "SIGNER|REFUSER", message = "Action invalide (SIGNER ou REFUSER)")
    private String action;

    private String commentaire;

    // Obligatoire en cas de refus
    private String motifRefus;
}
