package itu.org.gestionstock.dto.achat;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO pour l'affichage d'une demande d'achat
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DemandeAchatResponseDTO {

    private Long id;
    private String numeroDA;
    private String statut;
    private String motif;
    private String niveauUrgence;
    private LocalDate dateSouhaitee;
    private BigDecimal montantEstime;
    private LocalDateTime dateCreation;
    
    // Informations du département
    private Long departementId;
    private String departementNom;
    
    // Informations du dépôt
    private Long depotId;
    private String depotNom;
    
    // Informations du créateur
    private Long createurId;
    private String createurNom;
    
    // Lignes
    private List<LigneDemandeAchatResponseDTO> lignes;
    
    // Historique d'approbation
    private List<ApprobationDTO> approbations;
    
    // Vérification stock (si effectuée)
    private VerificationStockDTO verificationStock;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LigneDemandeAchatResponseDTO {
        private Long id;
        private Long articleId;
        private String articleCode;
        private String articleDesignation;
        private BigDecimal quantite;
        private String unite;
        private BigDecimal prixEstime;
        private BigDecimal montantLigne;
        private String description;
        private String justification;
        // Stock disponible au moment de la demande
        private BigDecimal stockDisponible;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ApprobationDTO {
        private Long id;
        private String niveau;
        private String decision;
        private String commentaire;
        private LocalDateTime dateDecision;
        private String approbateurNom;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class VerificationStockDTO {
        private Long id;
        private String resultat;
        private BigDecimal quantiteEnStock;
        private String avisAcheteur;
        private String justificationAchat;
        private LocalDateTime dateVerification;
        private String magasinierNom;
    }
}
