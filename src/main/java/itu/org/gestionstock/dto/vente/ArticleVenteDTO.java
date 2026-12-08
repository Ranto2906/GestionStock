package itu.org.gestionstock.dto.vente;

import lombok.*;
import java.math.BigDecimal;

/**
 * DTO pour afficher les articles disponibles à la vente avec leur prix valorisé
 * Le prix de vente est basé sur le coût valorisé (FIFO/CMUP) + marge
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ArticleVenteDTO {

    private Long idArticle;
    private String codeArticle;
    private String designation;
    private String unite;
    private String famille;

    /**
     * Stock disponible total (tous dépôts)
     */
    private BigDecimal stockDisponible;

    /**
     * Coût unitaire valorisé (selon méthode FIFO/CMUP)
     */
    private BigDecimal coutValorise;

    /**
     * Méthode de valorisation utilisée
     */
    private String methodeValorisation;

    /**
     * Taux de marge en pourcentage (défini par famille ou par défaut)
     */
    private BigDecimal tauxMarge;

    /**
     * Prix de vente HT calculé = coutValorise * (1 + tauxMarge/100)
     */
    private BigDecimal prixVenteHT;

    /**
     * Prix de vente TTC = prixVenteHT * (1 + tauxTVA/100)
     */
    private BigDecimal prixVenteTTC;

    /**
     * Taux de TVA applicable
     */
    private BigDecimal tauxTVA;

    /**
     * Indicateurs
     */
    private Boolean disponible;
    private Boolean enRupture;
}
