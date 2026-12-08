package itu.org.gestionstock.dto.stock;

import itu.org.gestionstock.model.article.Article;
import lombok.*;
import java.math.BigDecimal;

/**
 * DTO pour afficher un résumé de l'état du stock d'un article
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StockItemDTO {

    private Article article;
    private BigDecimal quantiteDisponible;
    private BigDecimal quantiteReservee;
    private BigDecimal cmup;
    private BigDecimal valeurStock;
    private String methodeValorisation;

    /**
     * Indicateurs d'état
     */
    private Boolean enRupture;
    private Boolean sousSeuilReappro;
}
