package itu.org.gestionstock.model.achat;

import itu.org.gestionstock.model.auth.Utilisateur;
import itu.org.gestionstock.model.fournisseur.Fournisseur;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Pro-forma Fournisseur - Devis reçu d'un fournisseur dans le cadre d'une consultation
 * Permet la comparaison multi-fournisseurs et la sélection du moins-disant
 */
@Entity
@Table(name = "proforma_fournisseur", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"id_consultation", "id_fournisseur"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProformaFournisseur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_proforma")
    private Long idProforma;

    @Column(name = "numero_proforma", length = 100)
    private String numeroProforma; // Numéro du fournisseur

    @Column(name = "reference_interne", length = 50, nullable = false, unique = true)
    private String referenceInterne; // Numéro interne système

    @Column(name = "date_proforma")
    private LocalDate dateProforma;

    @Column(name = "date_validite")
    private LocalDate dateValidite;

    @Column(name = "delai_livraison_jours")
    private Integer delaiLivraisonJours;

    @Column(name = "conditions_paiement", length = 100)
    private String conditionsPaiement;

    @Column(name = "incoterm", length = 20)
    private String incoterm;

    @Column(name = "montant_ht", precision = 15, scale = 2)
    private BigDecimal montantHt;

    @Column(name = "montant_tva", precision = 15, scale = 2)
    private BigDecimal montantTva;

    @Column(name = "montant_ttc", precision = 15, scale = 2)
    private BigDecimal montantTtc;

    @Builder.Default
    @Column(name = "devise", length = 3)
    private String devise = "MGA";

    @Builder.Default
    @Column(name = "taux_change", precision = 15, scale = 6)
    private BigDecimal tauxChange = BigDecimal.ONE;

    @Column(name = "montant_converti", precision = 15, scale = 2)
    private BigDecimal montantConverti; // Montant en devise de référence

    @Builder.Default
    @Column(name = "statut", length = 30)
    private String statut = "RECU"; // RECU, SELECTIONNE, REJETE

    @Column(name = "rang_prix")
    private Integer rangPrix; // 1 = moins cher, 2, 3...

    @Builder.Default
    @Column(name = "est_moins_disant")
    private Boolean estMoinsDisant = false;

    @Builder.Default
    @Column(name = "est_selectionne")
    private Boolean estSelectionne = false;

    @Column(name = "motif_selection", columnDefinition = "TEXT")
    private String motifSelection; // Obligatoire si sélectionné et non moins-disant

    @Column(name = "motif_rejet", columnDefinition = "TEXT")
    private String motifRejet;

    @Column(name = "piece_jointe_url", columnDefinition = "TEXT")
    private String pieceJointeUrl;

    @Column(name = "commentaire", columnDefinition = "TEXT")
    private String commentaire;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_consultation", nullable = false)
    private ConsultationProforma consultation;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_fournisseur", nullable = false)
    private Fournisseur fournisseur;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "saisi_par", nullable = false)
    private Utilisateur saisiPar;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (dateProforma == null) {
            dateProforma = LocalDate.now();
        }
    }

    /**
     * Vérifie si une justification est requise pour sélectionner ce pro-forma
     * (si ce n'est pas le moins-disant)
     */
    public boolean requiresSelectionJustification() {
        return !Boolean.TRUE.equals(estMoinsDisant);
    }
}
