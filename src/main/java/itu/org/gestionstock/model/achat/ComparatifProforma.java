package itu.org.gestionstock.model.achat;

import itu.org.gestionstock.model.auth.Utilisateur;
import itu.org.gestionstock.model.fournisseur.Fournisseur;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Comparatif des Pro-forma - Snapshot pour audit de la comparaison
 * Conserve l'historique des comparaisons effectuées
 */
@Entity
@Table(name = "comparatif_proforma")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ComparatifProforma {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_comparatif")
    private Long idComparatif;

    @Column(name = "date_comparaison")
    private LocalDateTime dateComparaison;

    @Column(name = "criteres_utilises", columnDefinition = "JSONB")
    private String criteresUtilises; // Prix, délai, conditions... en JSON

    @Column(name = "resultat_comparaison", columnDefinition = "JSONB")
    private String resultatComparaison; // Classement détaillé en JSON

    @Column(name = "ecart_prix_pourcentage", precision = 5, scale = 2)
    private BigDecimal ecartPrixPourcentage; // Écart vs moins-disant

    @Column(name = "justification_ecart", columnDefinition = "TEXT")
    private String justificationEcart;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fournisseur_recommande_id")
    private Fournisseur fournisseurRecommande;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fournisseur_selectionne_id")
    private Fournisseur fournisseurSelectionne;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_consultation", nullable = false)
    private ConsultationProforma consultation;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "genere_par", nullable = false)
    private Utilisateur generePar;

    @PrePersist
    protected void onCreate() {
        if (dateComparaison == null) {
            dateComparaison = LocalDateTime.now();
        }
    }
}
