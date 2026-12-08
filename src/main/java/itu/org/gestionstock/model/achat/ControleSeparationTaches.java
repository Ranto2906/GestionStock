package itu.org.gestionstock.model.achat;

import itu.org.gestionstock.model.auth.Utilisateur;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

/**
 * Contrôle Séparation des Tâches - Audit de la conformité
 * Vérifie que les règles de séparation des tâches sont respectées
 */
@Entity
@Table(name = "controle_separation_taches")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ControleSeparationTaches {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_controle")
    private Long idControle;

    @Column(name = "type_controle", length = 50, nullable = false)
    private String typeControle; // DA_APPROBATION, BC_APPROBATION, RECEPTION_FACTURE, ACHAT_PAIEMENT

    @Column(name = "document_type", length = 30, nullable = false)
    private String documentType;

    @Column(name = "document_id", nullable = false)
    private Long documentId;

    @Column(name = "action1", length = 50, nullable = false)
    private String action1;

    @Column(name = "date_action1", nullable = false)
    private LocalDateTime dateAction1;

    @Column(name = "action2", length = 50)
    private String action2;

    @Column(name = "date_action2")
    private LocalDateTime dateAction2;

    @Builder.Default
    @Column(name = "conflit_detecte")
    private Boolean conflitDetecte = false;

    @Column(name = "description_conflit", columnDefinition = "TEXT")
    private String descriptionConflit;

    @Column(name = "action_corrective", columnDefinition = "TEXT")
    private String actionCorrective;

    @Builder.Default
    @Column(name = "statut", length = 30)
    private String statut = "EN_COURS"; // EN_COURS, CONFORME, VIOLATION, EXCEPTION_VALIDEE

    @Column(name = "date_controle")
    private LocalDateTime dateControle;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "utilisateur_action1", nullable = false)
    private Utilisateur utilisateurAction1;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "utilisateur_action2")
    private Utilisateur utilisateurAction2;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "valide_exception_par")
    private Utilisateur valideExceptionPar;

    @PrePersist
    protected void onCreate() {
        if (dateControle == null) {
            dateControle = LocalDateTime.now();
        }
    }

    /**
     * Vérifie si les deux actions sont effectuées par la même personne (violation)
     */
    public boolean checkSeparationViolation() {
        if (utilisateurAction1 != null && utilisateurAction2 != null) {
            conflitDetecte = utilisateurAction1.getIdUtilisateur().equals(utilisateurAction2.getIdUtilisateur());
            if (conflitDetecte) {
                statut = "VIOLATION";
                descriptionConflit = "Même utilisateur pour les deux actions: " + action1 + " et " + action2;
            } else {
                statut = "CONFORME";
            }
        }
        return conflitDetecte;
    }
}
