package itu.org.gestionstock.model.finance;

import itu.org.gestionstock.model.auth.Utilisateur;
import itu.org.gestionstock.model.organisation.Departement;
import itu.org.gestionstock.model.organisation.EntiteLegale;
import itu.org.gestionstock.model.organisation.Site;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "budget", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"code_budget", "annee", "mois"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Budget {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_budget")
    private Long idBudget;

    @Column(name = "code_budget", length = 50, nullable = false)
    private String codeBudget;

    @Column(name = "libelle", length = 200, nullable = false)
    private String libelle;

    @Column(name = "annee", nullable = false)
    private Integer annee;

    @Column(name = "mois")
    private Integer mois; // NULL = budget annuel

    @Column(name = "montant_alloue", precision = 15, scale = 2, nullable = false)
    private BigDecimal montantAlloue;

    @Builder.Default
    @Column(name = "montant_consomme", precision = 15, scale = 2)
    private BigDecimal montantConsomme = BigDecimal.ZERO;

    @Builder.Default
    @Column(name = "montant_engage", precision = 15, scale = 2)
    private BigDecimal montantEngage = BigDecimal.ZERO;

    // Colonne calculée - lecture seule
    @Column(name = "montant_disponible", precision = 15, scale = 2, insertable = false, updatable = false)
    private BigDecimal montantDisponible;

    @Builder.Default
    @Column(name = "statut", length = 30)
    private String statut = "ACTIF";

    @Column(name = "date_debut")
    private LocalDate dateDebut;

    @Column(name = "date_fin")
    private LocalDate dateFin;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_entite_legale")
    private EntiteLegale entiteLegale;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_departement")
    private Departement departement;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_site")
    private Site site;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "responsable_id")
    private Utilisateur responsable;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    /**
     * Vérifie si le budget a suffisamment de fonds disponibles
     */
    public boolean hasFundsAvailable(BigDecimal montant) {
        BigDecimal disponible = montantAlloue
            .subtract(montantConsomme != null ? montantConsomme : BigDecimal.ZERO)
            .subtract(montantEngage != null ? montantEngage : BigDecimal.ZERO);
        return disponible.compareTo(montant) >= 0;
    }

    /**
     * Calcule le montant disponible
     */
    public BigDecimal calculateMontantDisponible() {
        return montantAlloue
            .subtract(montantConsomme != null ? montantConsomme : BigDecimal.ZERO)
            .subtract(montantEngage != null ? montantEngage : BigDecimal.ZERO);
    }
}
