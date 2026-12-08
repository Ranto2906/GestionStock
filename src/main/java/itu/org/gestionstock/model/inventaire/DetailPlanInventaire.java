package itu.org.gestionstock.model.inventaire;
import itu.org.gestionstock.model.article.FamilleArticle;
import itu.org.gestionstock.model.auth.Utilisateur;
import itu.org.gestionstock.model.stock.Emplacement;
import itu.org.gestionstock.model.article.Article;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Table(name = "detail_plan_inventaire")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DetailPlanInventaire {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_detail_plan_inventaire")
    private Long idDetailPlanInventaire;

    @Column(name = "date_prevue")
    private LocalDate datePrevue;

    @Column(name = "date_realisee")
    private LocalDate dateRealisee;

    @Builder.Default
    @Column(name = "statut", length = 30)
    private String statut = "A_REALISER";

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "compteur_id")
    private Utilisateur compteur;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "emplacement_id")
    private Emplacement emplacement;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "famille_id")
    private FamilleArticle famille;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "article_id")
    private Article article;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "plan_id")
    private PlanInventaire plan;
}
