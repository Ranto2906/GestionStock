package itu.org.gestionstock.model.inventaire;
import itu.org.gestionstock.model.auth.Utilisateur;
import itu.org.gestionstock.model.stock.Depot;
import itu.org.gestionstock.model.article.Article;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "ecart_inventaire")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EcartInventaire {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_ecart_inventaire")
    private Long idEcartInventaire;

    @Column(name = "quantite_theorique", precision = 15, scale = 4)
    private BigDecimal quantiteTheorique;

    @Column(name = "quantite_physique", precision = 15, scale = 4)
    private BigDecimal quantitePhysique;

    @Column(name = "ecart_quantite", precision = 15, scale = 4)
    private BigDecimal ecartQuantite;

    @Column(name = "cout_unitaire", precision = 15, scale = 4)
    private BigDecimal coutUnitaire;

    @Column(name = "valeur_ecart", precision = 15, scale = 2)
    private BigDecimal valeurEcart;

    @Column(name = "taux_ecart", precision = 5, scale = 2)
    private BigDecimal tauxEcart;

    @Column(name = "classe_ecart", length = 30)
    private String classeEcart;

    @Column(name = "cause_ecart", length = 100)
    private String causeEcart;

    @Column(name = "action_corrective", columnDefinition = "TEXT")
    private String actionCorrective;

    @Column(name = "date_cloture")
    private LocalDate dateCloture;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "responsable_action")
    private Utilisateur responsableAction;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "depot_id")
    private Depot depot;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "article_id")
    private Article article;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "comptage_id")
    private ComptageInventaire comptage;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
