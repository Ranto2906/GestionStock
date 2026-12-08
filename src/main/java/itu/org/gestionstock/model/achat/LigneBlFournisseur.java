package itu.org.gestionstock.model.achat;

import itu.org.gestionstock.model.article.Article;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Ligne de Bon de Livraison Fournisseur - Détail des articles livrés
 */
@Entity
@Table(name = "ligne_bl_fournisseur")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LigneBlFournisseur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_ligne_bl")
    private Long idLigneBl;

    @Column(name = "quantite_bl", precision = 15, scale = 4, nullable = false)
    private BigDecimal quantiteBl;

    @Column(name = "lot_numero", length = 100)
    private String lotNumero;

    @Column(name = "date_peremption")
    private LocalDate datePeremption;

    @Column(name = "commentaire", columnDefinition = "TEXT")
    private String commentaire;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_bl_fournisseur", nullable = false)
    private BonLivraisonFournisseur blFournisseur;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_article", nullable = false)
    private Article article;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_ligne_bc")
    private LigneBonCommande ligneBc;
}
