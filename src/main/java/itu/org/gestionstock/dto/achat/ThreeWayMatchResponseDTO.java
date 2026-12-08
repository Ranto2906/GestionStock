package itu.org.gestionstock.dto.achat;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO pour l'affichage du résultat d'un rapprochement 3 voies
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ThreeWayMatchResponseDTO {

    private Long id;
    private String statutMatch;
    private LocalDateTime dateMatch;
    
    // Documents concernés
    private Long factureId;
    private String numeroFacture;
    private Long bonCommandeId;
    private String numeroBC;
    private Long bonReceptionId;
    private String numeroBR;
    
    // Montants
    private BigDecimal montantFacture;
    private BigDecimal montantCommande;
    
    // Quantités
    private BigDecimal quantiteCommandee;
    private BigDecimal quantiteRecue;
    private BigDecimal quantiteFacturee;
    
    // Écarts
    private BigDecimal ecartPrix;
    private BigDecimal ecartPrixPourcentage;
    private BigDecimal ecartQuantite;
    private BigDecimal ecartQuantitePourcentage;
    private BigDecimal ecartMontant;
    
    // Tolérances
    private BigDecimal tolerancePrix;
    private BigDecimal toleranceQuantite;
    private boolean dansTolerances;
    
    // Validation
    private String executeurNom;
    private String validateurNom;
    private String justificationEcart;
    private LocalDateTime dateValidation;
    
    // Actions possibles
    private boolean peutValiderManuellement;
    private boolean peutRejeter;
}
