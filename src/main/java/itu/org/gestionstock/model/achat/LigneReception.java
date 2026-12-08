package itu.org.gestionstock.model.achat;
import itu.org.gestionstock.model.stock.Emplacement;
import itu.org.gestionstock.model.article.Article;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "ligne_reception")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LigneReception {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_ligne_reception")
    private Long idLigneReception;

    @Column(name = "quantite_recue", precision = 15, scale = 4, nullable = false)
    private BigDecimal quantiteRecue;

    @Column(name = "quantite_conforme", precision = 15, scale = 4)
    private BigDecimal quantiteConforme;

    @Builder.Default
    @Column(name = "quantite_rebut", precision = 15, scale = 4)
    private BigDecimal quantiteRebut = BigDecimal.ZERO;

    @Column(name = "cout_unitaire", precision = 15, scale = 4)
    private BigDecimal coutUnitaire;

    @Column(name = "lot_numero", length = 100)
    private String lotNumero;

    @Column(name = "date_peremption")
    private LocalDate datePeremption;

    @Column(name = "commentaire", columnDefinition = "TEXT")
    private String commentaire;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_reception", nullable = false)
    private Reception reception;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_ligne_bon_commande", nullable = false)
    private LigneBonCommande ligneBonCommande;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_article", nullable = false)
    private Article article;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_emplacement", nullable = false)
    private Emplacement emplacement;
}
