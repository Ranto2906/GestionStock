package itu.org.gestionstock.dto.stock;

import itu.org.gestionstock.model.stock.enums.MethodeValorisation;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO pour afficher les informations de valorisation
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ValorisationDTO {

    private Long articleId;
    private String codeArticle;
    private String designationArticle;
    private String uniteStock;

    private Long depotId;
    private String nomDepot;

    private BigDecimal quantiteTotale;

    /**
     * Coût selon la méthode FIFO
     */
    private BigDecimal coutFifo;

    /**
     * Coût selon la méthode LIFO
     */
    private BigDecimal coutLifo;

    /**
     * Coût Moyen Unitaire Pondéré
     */
    private BigDecimal coutCmup;

    /**
     * Valeur totale selon FIFO
     */
    private BigDecimal valeurFifo;

    /**
     * Valeur totale selon LIFO
     */
    private BigDecimal valeurLifo;

    /**
     * Valeur totale selon CMUP
     */
    private BigDecimal valeurCmup;

    /**
     * Méthode de valorisation configurée pour cet article
     */
    private MethodeValorisation methodeValorisation;

    /**
     * Coût et valeur selon la méthode configurée
     */
    private BigDecimal coutEffectif;
    private BigDecimal valeurEffective;

    /**
     * Dernier coût d'entrée
     */
    private BigDecimal dernierCoutEntree;
    private LocalDateTime dateDernierMouvement;

    /**
     * Indicateurs
     */
    private Boolean estEnRupture;
    private Boolean estSousSeuilReappro;
    private Boolean aLotsExpires;
    private Integer nombreLotsExpires;

    /**
     * Comparaison des méthodes
     */
    private BigDecimal ecartFifoVsCmup;
    private BigDecimal ecartLifoVsCmup;
}
