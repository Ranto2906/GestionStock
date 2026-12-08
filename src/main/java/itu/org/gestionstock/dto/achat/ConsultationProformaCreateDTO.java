package itu.org.gestionstock.dto.achat;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.util.List;

/**
 * DTO pour la création d'une consultation proforma
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConsultationProformaCreateDTO {

    @NotNull(message = "La demande d'achat est obligatoire")
    private Long demandeAchatId;

    @NotBlank(message = "L'objet est obligatoire")
    private String objet;

    @NotNull(message = "La date limite est obligatoire")
    @Future(message = "La date limite doit être dans le futur")
    private LocalDate dateLimiteReponse;

    private String conditionsParticulieres;

    private List<Long> fournisseurIds;
}
