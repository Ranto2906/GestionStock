package itu.org.gestionstock.model.stock;

import itu.org.gestionstock.model.article.Article;
import itu.org.gestionstock.model.article.LotArticle;
import itu.org.gestionstock.model.stock.enums.MethodeValorisation;
import itu.org.gestionstock.model.stock.enums.TypeMouvement;
import itu.org.gestionstock.model.auth.Utilisateur;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Entité enrichie pour les mouvements de stock avec valorisation
 * Chaque mouvement doit être tracé: référence document, date/heure,
 * utilisateur, dépôt, emplacement, quantités, coût
 */
@Entity
@Table(name = "mouvement_stock_valorise")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MouvementStockValorise {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_mouvement_valorise")
    private Long idMouvementValorise;

    /**
     * Numérotation automatique + non réutilisable
     */
    @Column(name = "numero_mouvement", length = 50, nullable = false, unique = true)
    private String numeroMouvement;

    @Column(name = "reference_document", length = 100, nullable = false)
    private String referenceDocument;

    @Enumerated(EnumType.STRING)
    @Column(name = "type_mouvement", length = 30, nullable = false)
    private TypeMouvement typeMouvement;

    @Column(name = "sens", length = 1, nullable = false)
    private String sens; // 'E' pour Entrée, 'S' pour Sortie

    @Column(name = "quantite", precision = 15, scale = 4, nullable = false)
    private BigDecimal quantite;

    /**
     * Coût unitaire au moment du mouvement
     */
    @Column(name = "cout_unitaire_mouvement", precision = 15, scale = 4, nullable = false)
    private BigDecimal coutUnitaireMouvement;

    /**
     * Valeur totale du mouvement (quantité × coût unitaire)
     */
    @Column(name = "valeur_mouvement", precision = 15, scale = 2, nullable = false)
    private BigDecimal valeurMouvement;

    /**
     * Méthode de valorisation utilisée pour ce mouvement
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "methode_valorisation", length = 10)
    private MethodeValorisation methodeValorisation;

    /**
     * Stock avant le mouvement
     */
    @Column(name = "quantite_avant", precision = 15, scale = 4)
    private BigDecimal quantiteAvant;

    /**
     * Stock après le mouvement
     */
    @Column(name = "quantite_apres", precision = 15, scale = 4)
    private BigDecimal quantiteApres;

    /**
     * Coût moyen pondéré avant le mouvement
     */
    @Column(name = "cmup_avant", precision = 15, scale = 4)
    private BigDecimal cmupAvant;

    /**
     * Coût moyen pondéré après le mouvement
     */
    @Column(name = "cmup_apres", precision = 15, scale = 4)
    private BigDecimal cmupApres;

    @Column(name = "date_mouvement", nullable = false)
    private LocalDateTime dateMouvement;

    @Column(name = "commentaire", columnDefinition = "TEXT")
    private String commentaire;

    /**
     * Origine du mouvement (BC, BL, Inventaire, etc.)
     */
    @Column(name = "origine", length = 50)
    private String origine;

    /**
     * ID du document d'origine (id_bon_commande, id_livraison, etc.)
     */
    @Column(name = "origine_id")
    private Long origineId;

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
    @JoinColumn(name = "id_lot_article")
    private LotArticle lotArticle;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_utilisateur", nullable = false)
    private Utilisateur utilisateur;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (dateMouvement == null) {
            dateMouvement = LocalDateTime.now();
        }
        // Calculer automatiquement la valeur
        if (quantite != null && coutUnitaireMouvement != null) {
            valeurMouvement = quantite.multiply(coutUnitaireMouvement);
        }
    }
}
