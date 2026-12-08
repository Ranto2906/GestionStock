package itu.org.gestionstock.model.stock;
import itu.org.gestionstock.model.article.Article;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "ligne_ajustement")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LigneAjustement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_ligne_ajustement")
    private Long idLigneAjustement;

    @Column(name = "lot_numero", length = 100)
    private String lotNumero;

    @Column(name = "quantite_theorique", precision = 15, scale = 4)
    private BigDecimal quantiteTheorique;

    @Column(name = "quantite_physique", precision = 15, scale = 4)
    private BigDecimal quantitePhysique;

    @Column(name = "ecart", precision = 15, scale = 4)
    private BigDecimal ecart;

    @Column(name = "cout_unitaire", precision = 15, scale = 4)
    private BigDecimal coutUnitaire;

    @Column(name = "valeur_ecart", precision = 15, scale = 2)
    private BigDecimal valeurEcart;

    @Column(name = "commentaire", columnDefinition = "TEXT")
    private String commentaire;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "emplacement_id")
    private Emplacement emplacement;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "article_id")
    private Article article;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ajustement_id")
    private AjustementStock ajustement;
}
