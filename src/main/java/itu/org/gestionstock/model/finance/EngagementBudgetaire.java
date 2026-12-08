package itu.org.gestionstock.model.finance;

import itu.org.gestionstock.model.achat.DemandeAchat;
import itu.org.gestionstock.model.auth.Utilisateur;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "engagement_budgetaire")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EngagementBudgetaire {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_engagement")
    private Long idEngagement;

    @Column(name = "numero_engagement", length = 50, nullable = false, unique = true)
    private String numeroEngagement;

    @Column(name = "montant_engage", precision = 15, scale = 2, nullable = false)
    private BigDecimal montantEngage;

    @Builder.Default
    @Column(name = "montant_consomme", precision = 15, scale = 2)
    private BigDecimal montantConsomme = BigDecimal.ZERO;

    // Colonne calculée - lecture seule
    @Column(name = "montant_restant", precision = 15, scale = 2, insertable = false, updatable = false)
    private BigDecimal montantRestant;

    @Builder.Default
    @Column(name = "statut", length = 30)
    private String statut = "EN_ATTENTE"; // EN_ATTENTE, VALIDE, REJETE, ANNULE, CLOTURE

    @Column(name = "motif_rejet", columnDefinition = "TEXT")
    private String motifRejet;

    @Column(name = "date_engagement")
    private LocalDate dateEngagement;

    @Column(name = "date_validation")
    private LocalDate dateValidation;

    @Column(name = "date_cloture")
    private LocalDate dateCloture;

    @Column(name = "commentaire", columnDefinition = "TEXT")
    private String commentaire;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_budget", nullable = false)
    private Budget budget;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_demande_achat", nullable = false)
    private DemandeAchat demandeAchat;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "demandeur_id", nullable = false)
    private Utilisateur demandeur;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "validateur_finance_id")
    private Utilisateur validateurFinance;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (dateEngagement == null) {
            dateEngagement = LocalDate.now();
        }
    }

    /**
     * Calcule le montant restant disponible sur l'engagement
     */
    public BigDecimal calculateMontantRestant() {
        return montantEngage.subtract(montantConsomme != null ? montantConsomme : BigDecimal.ZERO);
    }

    /**
     * Vérifie si l'engagement peut être consommé pour un montant donné
     */
    public boolean canConsume(BigDecimal montant) {
        return "VALIDE".equals(statut) && calculateMontantRestant().compareTo(montant) >= 0;
    }
}
