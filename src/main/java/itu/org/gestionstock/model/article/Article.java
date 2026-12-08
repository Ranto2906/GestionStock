package itu.org.gestionstock.model.article;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "article")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Article {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_article")
    private Long idArticle;

    @Column(name = "code_article", length = 50, nullable = false, unique = true)
    private String codeArticle;

    @Column(name = "code_interne", length = 50)
    private String codeInterne;

    @Column(name = "designation", length = 200, nullable = false)
    private String designation;

    @Column(name = "unite_stock", length = 20, nullable = false)
    private String uniteStock;

    @Column(name = "unite_achat", length = 20)
    private String uniteAchat;

    @Column(name = "unite_vente", length = 20)
    private String uniteVente;

    @Builder.Default
    @Column(name = "coefficient_achat_stock", precision = 10, scale = 4)
    private BigDecimal coefficientAchatStock = BigDecimal.ONE;

    @Builder.Default
    @Column(name = "coefficient_stock_vente", precision = 10, scale = 4)
    private BigDecimal coefficientStockVente = BigDecimal.ONE;

    @Column(name = "poids", precision = 10, scale = 3)
    private BigDecimal poids;

    @Column(name = "volume", precision = 10, scale = 3)
    private BigDecimal volume;

    @Builder.Default
    @Column(name = "actif")
    private Boolean actif = true;

    @Column(name = "seuil_reappro", precision = 15, scale = 4)
    private BigDecimal seuilReappro;

    @Column(name = "stock_securite", precision = 15, scale = 4)
    private BigDecimal stockSecurite;

    @Column(name = "stock_max", precision = 15, scale = 4)
    private BigDecimal stockMax;

    @Column(name = "prix_achat", precision = 15, scale = 4)
    private BigDecimal prixAchat;

    @Column(name = "prix_vente", precision = 15, scale = 4)
    private BigDecimal prixVente;

    /**
     * Taux de TVA applicable à l'article (par défaut 20%)
     * Permet une TVA dynamique par article selon CDC Section 5.3.1
     */
    @Builder.Default
    @Column(name = "taux_tva", precision = 5, scale = 2)
    private BigDecimal tauxTva = new BigDecimal("20.00");

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_famille_article", nullable = false)
    private FamilleArticle familleArticle;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
