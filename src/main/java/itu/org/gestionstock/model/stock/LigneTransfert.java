package itu.org.gestionstock.model.stock;
import itu.org.gestionstock.model.article.Article;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "ligne_transfert")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LigneTransfert {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_ligne_transfert")
    private Long idLigneTransfert;

    @Column(name = "lot_numero", length = 100)
    private String lotNumero;

    @Column(name = "quantite", precision = 15, scale = 4, nullable = false)
    private BigDecimal quantite;

    @Column(name = "cout_unitaire", precision = 15, scale = 4)
    private BigDecimal coutUnitaire;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "emplacement_destination_id")
    private Emplacement emplacementDestination;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "emplacement_origine_id")
    private Emplacement emplacementOrigine;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "article_id")
    private Article article;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "transfert_id")
    private TransfertStock transfert;
}
