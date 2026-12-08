package itu.org.gestionstock.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * DTO pour le formulaire de création/modification de Demande d'Achat
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DemandeAchatFormDTO {

    private Long id;
    private String objet;
    private Long departementId;
    private Long siteId;
    private Long depotId;
    private String niveauUrgence;
    private LocalDate dateSouhaitee;
    private String justification;
    
    private List<LigneDemandeAchatDTO> lignes = new ArrayList<>();
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LigneDemandeAchatDTO {
        private Long id;
        private Long articleId;
        private BigDecimal quantite;
        private BigDecimal prixEstime;
        private String commentaire;
    }
}
