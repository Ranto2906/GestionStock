package itu.org.gestionstock.dto.vente;

import lombok.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * DTO pour la validation des devis clients.
 * Contient les alertes de stock et les contrôles de remise.
 * Conforme au CDC Module Vente - Section 4.2
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DevisValidationDTO {

    /**
     * Indique si le devis est valide (pas d'erreur bloquante)
     */
    @Builder.Default
    private boolean valide = true;

    /**
     * Liste des alertes (non bloquantes)
     */
    @Builder.Default
    private List<AlerteDTO> alertes = new ArrayList<>();

    /**
     * Liste des erreurs (bloquantes)
     */
    @Builder.Default
    private List<String> erreurs = new ArrayList<>();

    /**
     * Indique si une validation de remise est nécessaire
     */
    @Builder.Default
    private boolean validationRemiseRequise = false;

    /**
     * Détails sur la remise exceptionnelle
     */
    private RemiseValidationDTO remiseValidation;

    /**
     * Ajoute une alerte de stock
     */
    public void ajouterAlerteStock(Long articleId, String codeArticle, String designation,
                                    BigDecimal quantiteDemandee, BigDecimal stockDisponible) {
        AlerteDTO alerte = AlerteDTO.builder()
                .type(TypeAlerte.STOCK_INSUFFISANT)
                .articleId(articleId)
                .codeArticle(codeArticle)
                .designation(designation)
                .quantiteDemandee(quantiteDemandee)
                .stockDisponible(stockDisponible)
                .message(String.format("Stock insuffisant pour %s : demandé %.0f, disponible %.0f",
                        designation, quantiteDemandee, stockDisponible))
                .build();
        alertes.add(alerte);
    }

    /**
     * Ajoute une alerte de marge négative
     */
    public void ajouterAlerteMargeNegative(Long articleId, String codeArticle, 
                                           BigDecimal prixVente, BigDecimal coutAchat) {
        AlerteDTO alerte = AlerteDTO.builder()
                .type(TypeAlerte.MARGE_NEGATIVE)
                .articleId(articleId)
                .codeArticle(codeArticle)
                .message(String.format("Marge négative pour %s : prix vente %.2f < coût %.2f",
                        codeArticle, prixVente, coutAchat))
                .build();
        alertes.add(alerte);
    }

    /**
     * Vérifie si des alertes de stock existent
     */
    public boolean hasAlertesStock() {
        return alertes.stream()
                .anyMatch(a -> a.getType() == TypeAlerte.STOCK_INSUFFISANT);
    }

    /**
     * Vérifie si des alertes de marge existent
     */
    public boolean hasAlertesMargeNegative() {
        return alertes.stream()
                .anyMatch(a -> a.getType() == TypeAlerte.MARGE_NEGATIVE);
    }

    /**
     * Types d'alertes possibles
     */
    public enum TypeAlerte {
        STOCK_INSUFFISANT,
        MARGE_NEGATIVE,
        REMISE_EXCESSIVE,
        DATE_VALIDITE_COURTE
    }

    /**
     * DTO pour une alerte individuelle
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AlerteDTO {
        private TypeAlerte type;
        private Long articleId;
        private String codeArticle;
        private String designation;
        private BigDecimal quantiteDemandee;
        private BigDecimal stockDisponible;
        private String message;
    }

    /**
     * DTO pour la validation de remise
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RemiseValidationDTO {
        /**
         * Taux de remise globale demandé
         */
        private BigDecimal tauxRemiseGlobale;

        /**
         * Taux de remise ligne maximum
         */
        private BigDecimal tauxRemiseLigneMax;

        /**
         * Plafond remise globale selon rôle (Commercial = 5%, Resp = 15%)
         */
        private BigDecimal plafondRemiseGlobale;

        /**
         * Plafond remise ligne selon rôle (Commercial = 10%, Resp = 20%)
         */
        private BigDecimal plafondRemiseLigne;

        /**
         * Dépassement de plafond sur remise globale
         */
        private boolean depassementRemiseGlobale;

        /**
         * Dépassement de plafond sur remise ligne
         */
        private boolean depassementRemiseLigne;

        /**
         * Rôle minimum requis pour valider
         */
        private String roleRequis;
    }
}
