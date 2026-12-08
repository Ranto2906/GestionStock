package itu.org.gestionstock.model.vente;
import itu.org.gestionstock.model.article.Article;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "ligne_devis_clients")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LigneDevisClient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_ligne_devis_client")
    private Long idLigneDevisClient;

    @Column(name = "quantite", precision = 15, scale = 4, nullable = false)
    private BigDecimal quantite;

    @Column(name = "prix_unitaire", precision = 15, scale = 4, nullable = false)
    private BigDecimal prixUnitaire;

    @Builder.Default
    @Column(name = "remise_ligne", precision = 5, scale = 2)
    private BigDecimal remiseLigne = BigDecimal.ZERO;

    @Column(name = "taux_tva", precision = 5, scale = 2)
    private BigDecimal tauxTva;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "article_id")
    private Article article;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "devis_client_id")
    private DevisClient devisClient;
}
