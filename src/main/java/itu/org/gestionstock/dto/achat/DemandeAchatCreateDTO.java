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
 * DTO pour la création d'une demande d'achat
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DemandeAchatCreateDTO {

    @NotNull(message = "Le département est obligatoire")
    private Long departementId;

    @NotNull(message = "Le dépôt de destination est obligatoire")
    private Long depotId;

    private String motif;

    @NotNull(message = "Le niveau d'urgence est obligatoire")
    @Pattern(regexp = "NORMAL|URGENT|TRES_URGENT", message = "Niveau d'urgence invalide")
    private String niveauUrgence;

    @Future(message = "La date souhaitée doit être dans le futur")
    private LocalDate dateSouhaitee;

    @NotEmpty(message = "Au moins une ligne est obligatoire")
    private List<LigneDemandeAchatDTO> lignes;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LigneDemandeAchatDTO {
        
        @NotNull(message = "L'article est obligatoire")
        private Long articleId;

        @NotNull(message = "La quantité est obligatoire")
        @Positive(message = "La quantité doit être positive")
        private BigDecimal quantite;

        private BigDecimal prixEstime;

        private String description;
        
        private String justification;
    }
}
