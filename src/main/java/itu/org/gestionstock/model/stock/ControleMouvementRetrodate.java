package itu.org.gestionstock.model.stock;

import itu.org.gestionstock.model.auth.Utilisateur;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Contrôle des mouvements rétrodatés
 * Gère les autorisations et le suivi des mouvements hors période courante
 */
@Entity
@Table(name = "controle_mouvement_retrodate")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ControleMouvementRetrodate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_controle")
    private Long idControle;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_mouvement_stock")
    private MouvementStock mouvementStock;

    /**
     * Date demandée pour le mouvement (date rétroactive)
     */
    @Column(name = "date_mouvement_demandee", nullable = false)
    private LocalDate dateMouvementDemandee;

    /**
     * Date réelle de saisie
     */
    @Column(name = "date_saisie", nullable = false)
    private LocalDateTime dateSaisie;

    /**
     * Période concernée
     */
    @Column(name = "mois_concerne", nullable = false)
    private Integer moisConcerne;

    @Column(name = "annee_concernee", nullable = false)
    private Integer anneeConcernee;

    /**
     * Indique si la période est clôturée
     */
    @Column(name = "periode_cloturee")
    private Boolean periodeCloturee;

    /**
     * Statut de la demande
     */
    @Column(name = "statut", length = 30, nullable = false)
    private String statut; // EN_ATTENTE, APPROUVE, REJETE, ANNULE

    /**
     * Justification du mouvement rétrodaté
     */
    @Column(name = "justification", columnDefinition = "TEXT")
    private String justification;

    /**
     * Motif de rejet si applicable
     */
    @Column(name = "motif_rejet", columnDefinition = "TEXT")
    private String motifRejet;

    /**
     * Impact sur la valorisation
     */
    @Column(name = "impact_valeur_stock", precision = 18, scale = 2)
    private BigDecimal impactValeurStock;

    @Column(name = "cmup_avant_ajustement", precision = 15, scale = 4)
    private BigDecimal cmupAvantAjustement;

    @Column(name = "cmup_apres_ajustement", precision = 15, scale = 4)
    private BigDecimal cmupApresAjustement;

    /**
     * Utilisateurs
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_demandeur", nullable = false)
    private Utilisateur demandeur;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_validateur")
    private Utilisateur validateur;

    @Column(name = "date_validation")
    private LocalDateTime dateValidation;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        dateSaisie = LocalDateTime.now();
        if (statut == null) {
            statut = "EN_ATTENTE";
        }
    }

    /**
     * Vérifie si le mouvement nécessite une approbation
     */
    public boolean necessiteApprobation() {
        return Boolean.TRUE.equals(periodeCloturee) ||
                dateMouvementDemandee.isBefore(LocalDate.now().minusMonths(1));
    }

    /**
     * Approuve le mouvement rétrodaté
     */
    public void approuver(Utilisateur validateur, String commentaire) {
        this.validateur = validateur;
        this.dateValidation = LocalDateTime.now();
        this.statut = "APPROUVE";
    }

    /**
     * Rejette le mouvement rétrodaté
     */
    public void rejeter(Utilisateur validateur, String motif) {
        this.validateur = validateur;
        this.dateValidation = LocalDateTime.now();
        this.statut = "REJETE";
        this.motifRejet = motif;
    }
}
