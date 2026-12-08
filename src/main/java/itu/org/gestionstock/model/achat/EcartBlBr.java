package itu.org.gestionstock.model.achat;

import itu.org.gestionstock.model.article.Article;
import itu.org.gestionstock.model.auth.Utilisateur;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Écart BL vs BR - Traçabilité obligatoire des écarts entre BL fournisseur et BR interne
 */
@Entity
@Table(name = "ecart_bl_br")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EcartBlBr {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_ecart")
    private Long idEcart;

    @Column(name = "type_ecart", length = 30, nullable = false)
    private String typeEcart; // QUANTITE, QUALITE, ARTICLE_MANQUANT, ARTICLE_NON_COMMANDE

    @Column(name = "quantite_bl", precision = 15, scale = 4)
    private BigDecimal quantiteBl;

    @Column(name = "quantite_br", precision = 15, scale = 4)
    private BigDecimal quantiteBr;

    @Column(name = "ecart_quantite", precision = 15, scale = 4)
    private BigDecimal ecartQuantite;

    @Column(name = "motif_ecart", columnDefinition = "TEXT", nullable = false)
    private String motifEcart;

    @Column(name = "action_corrective", columnDefinition = "TEXT")
    private String actionCorrective;

    @Builder.Default
    @Column(name = "statut", length = 30)
    private String statut = "OUVERT"; // OUVERT, EN_TRAITEMENT, RESOLU, CLOTURE

    @Column(name = "date_resolution")
    private LocalDate dateResolution;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_ligne_bl")
    private LigneBlFournisseur ligneBl;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_ligne_reception")
    private LigneReception ligneReception;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_article", nullable = false)
    private Article article;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "constate_par", nullable = false)
    private Utilisateur constatePar;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "resolu_par")
    private Utilisateur resoluPar;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        // Calcul automatique de l'écart
        if (quantiteBl != null && quantiteBr != null) {
            ecartQuantite = quantiteBl.subtract(quantiteBr);
        }
    }
}
