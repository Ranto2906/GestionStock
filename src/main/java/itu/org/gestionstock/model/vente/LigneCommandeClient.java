package itu.org.gestionstock.model.vente;
import itu.org.gestionstock.model.article.Article;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "ligne_commande_client")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LigneCommandeClient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_ligne_commande_client")
    private Long idLigneCommandeClient;

    @Column(name = "quantite_commandee", precision = 15, scale = 4, nullable = false)
    private BigDecimal quantiteCommandee;

    @Builder.Default
    @Column(name = "quantite_livree", precision = 15, scale = 4)
    private BigDecimal quantiteLivree = BigDecimal.ZERO;

    @Builder.Default
    @Column(name = "quantite_facturee", precision = 15, scale = 4)
    private BigDecimal quantiteFacturee = BigDecimal.ZERO;

    @Column(name = "prix_unitaire", precision = 15, scale = 4, nullable = false)
    private BigDecimal prixUnitaire;

    @Builder.Default
    @Column(name = "remise_ligne", precision = 5, scale = 2)
    private BigDecimal remiseLigne = BigDecimal.ZERO;

    @Column(name = "taux_tva", precision = 5, scale = 2)
    private BigDecimal tauxTva;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ligne_devis_id")
    private LigneDevisClient ligneDevis;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "article_id")
    private Article article;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "commande_id")
    private CommandeClient commande;
}
