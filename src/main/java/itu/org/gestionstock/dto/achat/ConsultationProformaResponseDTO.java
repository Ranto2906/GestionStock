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
 * DTO pour l'affichage d'une consultation proforma avec comparatif
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConsultationProformaResponseDTO {

    private Long id;
    private String numeroConsultation;
    private String statut;
    private LocalDate dateLimite;
    private String description;
    private LocalDateTime dateCreation;
    
    // DA associée
    private Long demandeAchatId;
    private String numeroDA;
    
    // Liste des proformas reçus
    private List<ProformaDTO> proformas;
    
    // Comparatif automatique
    private ComparatifDTO comparatif;
    
    // Fournisseur sélectionné
    private Long fournisseurSelectId;
    private String fournisseurSelectNom;
    private String justificationSelection;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProformaDTO {
        private Long id;
        private Long fournisseurId;
        private String fournisseurNom;
        private String numeroProforma;
        private LocalDate dateProforma;
        private LocalDate dateValidite;
        private BigDecimal montantHT;
        private BigDecimal montantTVA;
        private BigDecimal montantTTC;
        private Integer delaiLivraison;
        private String conditionsPaiement;
        private String statut;
        private List<LigneProformaDTO> lignes;
        // Indicateurs du comparatif
        private boolean moinsDisant;
        private BigDecimal ecartMoinsDisant; // % par rapport au moins disant
        private Integer scoreGlobal;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LigneProformaDTO {
        private Long id;
        private Long articleId;
        private String articleDesignation;
        private BigDecimal quantite;
        private BigDecimal prixUnitaire;
        private BigDecimal montantLigne;
        private String remarque;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ComparatifDTO {
        private Long id;
        private LocalDateTime dateComparatif;
        private Long proformaMoinsDisantId;
        private String fournisseurMoinsDisant;
        private BigDecimal montantMoinsDisant;
        private BigDecimal ecartMaxPrix;
        private List<DetailComparatifDTO> details;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DetailComparatifDTO {
        private Long fournisseurId;
        private String fournisseurNom;
        private BigDecimal montantTotal;
        private Integer delaiLivraison;
        private Integer scorePrix;
        private Integer scoreDelai;
        private Integer scoreGlobal;
        private Integer rang;
        private String recommandation;
    }
}
