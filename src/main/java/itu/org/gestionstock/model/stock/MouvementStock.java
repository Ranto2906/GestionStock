package itu.org.gestionstock.model.stock;
import itu.org.gestionstock.model.article.LotArticle;
import itu.org.gestionstock.model.article.Article;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "mouvement_stock")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MouvementStock {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_mouvement_stock")
    private Long idMouvementStock;

    @Column(name = "reference_document", length = 100, nullable = false)
    private String referenceDocument;

    @Column(name = "type_mouvement", length = 30)
    private String typeMouvement;

    @Column(name = "quantite", precision = 15, scale = 4, nullable = false)
    private BigDecimal quantite;

    @Column(name = "sens", length = 1)
    private String sens; // 'E' pour Entrée, 'S' pour Sortie

    @Column(name = "cout_unitaire", precision = 15, scale = 4)
    private BigDecimal coutUnitaire;

    @Column(name = "valeur", precision = 15, scale = 2)
    private BigDecimal valeur;

    @Column(name = "date_mouvement")
    private LocalDateTime dateMouvement;

    @Column(name = "commentaire", columnDefinition = "TEXT")
    private String commentaire;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_article", nullable = false)
    private Article article;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_depot", nullable = false)
    private Depot depot;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_emplacement", nullable = false)
    private Emplacement emplacement;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_lot_article", nullable = false)
    private LotArticle lotArticle;

    @PrePersist
    protected void onCreate() {
        dateMouvement = LocalDateTime.now();
    }
}
