package itu.org.gestionstock.dto.achat;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.*;

/**
 * DTO pour l'approbation/rejet d'une demande
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApprobationRequestDTO {

    @NotNull(message = "La décision est obligatoire")
    @Pattern(regexp = "APPROUVE|REJETE", message = "Décision invalide (APPROUVE ou REJETE)")
    private String decision;

    private String commentaire;

    // Obligatoire en cas de rejet
    private String motifRejet;
}
