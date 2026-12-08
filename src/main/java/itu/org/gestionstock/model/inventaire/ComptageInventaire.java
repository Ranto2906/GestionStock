package itu.org.gestionstock.model.inventaire;
import itu.org.gestionstock.model.auth.Utilisateur;
import itu.org.gestionstock.model.stock.Emplacement;
import itu.org.gestionstock.model.article.Article;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "comptage_inventaire", uniqueConstraints = {
        @UniqueConstraint(columnNames = { "detail_plan_id", "article_id", "lot_numero", "compteur_id" })
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ComptageInventaire {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_comptage_inventaire")
    private Long idComptageInventaire;

    @Column(name = "lot_numero", length = 100)
    private String lotNumero;

    @Column(name = "quantite_theorique", precision = 15, scale = 4)
    private BigDecimal quantiteTheorique;

    @Column(name = "quantite_comptee", precision = 15, scale = 4)
    private BigDecimal quantiteComptee;

    @Column(name = "date_comptage")
    private LocalDate dateComptage;

    @Column(name = "heure_comptage")
    private LocalTime heureComptage;

    @Column(name = "appareil", length = 50)
    private String appareil;

    @Column(name = "commentaire", columnDefinition = "TEXT")
    private String commentaire;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "controleur_id")
    private Utilisateur controleur;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "compteur_id")
    private Utilisateur compteur;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "emplacement_id")
    private Emplacement emplacement;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "article_id")
    private Article article;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "detail_plan_id")
    private DetailPlanInventaire detailPlan;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "plan_id")
    private PlanInventaire plan;

    @PrePersist
    protected void onCreate() {
        if (dateComptage == null) {
            dateComptage = LocalDate.now();
        }
        if (heureComptage == null) {
            heureComptage = LocalTime.now();
        }
    }
}
