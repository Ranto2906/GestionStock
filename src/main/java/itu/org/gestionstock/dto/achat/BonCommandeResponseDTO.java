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
 * DTO pour l'affichage d'un bon de commande
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BonCommandeResponseDTO {

    private Long id;
    private String numeroBC;
    private String statut;
    private LocalDate dateCommande;
    private LocalDate dateLivraisonPrevue;
    private BigDecimal montantHT;
    private BigDecimal montantTVA;
    private BigDecimal montantTotal;
    private String devise;
    
    // Fournisseur
    private Long fournisseurId;
    private String fournisseurNom;
    private String fournisseurAdresse;
    
    // DA associée
    private Long demandeAchatId;
    private String numeroDA;
    
    // Proforma sélectionné
    private Long proformaId;
    private String numeroProforma;
    
    // Engagement budgétaire
    private Long engagementId;
    private String numeroEngagement;
    private String statutEngagement;
    
    // Créateur
    private Long createurId;
    private String createurNom;
    
    // Lignes
    private List<LigneBCDTO> lignes;
    
    // Signatures
    private List<SignatureDTO> signatures;
    private boolean toutesSignaturesObtenues;
    private List<String> signaturesManquantes;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LigneBCDTO {
        private Long id;
        private Long articleId;
        private String articleCode;
        private String articleDesignation;
        private BigDecimal quantite;
        private String unite;
        private BigDecimal prixUnitaire;
        private BigDecimal montantLigne;
        private BigDecimal quantiteRecue;
        private BigDecimal quantiteFacturee;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SignatureDTO {
        private Long id;
        private String typeSignature;
        private String statut;
        private LocalDateTime dateSignature;
        private String signataireNom;
        private String commentaire;
        private String motifRefus;
    }
}
