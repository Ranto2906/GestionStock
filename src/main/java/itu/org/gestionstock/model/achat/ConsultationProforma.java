package itu.org.gestionstock.model.achat;

import itu.org.gestionstock.model.auth.Utilisateur;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Consultation Pro-forma - Demande de devis auprès de plusieurs fournisseurs
 * Permet la comparaison et sélection du meilleur fournisseur
 */
@Entity
@Table(name = "consultation_proforma")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ConsultationProforma {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_consultation")
    private Long idConsultation;

    @Column(name = "numero_consultation", length = 50, nullable = false, unique = true)
    private String numeroConsultation;

    @Column(name = "objet", length = 200, nullable = false)
    private String objet;

    @Column(name = "date_consultation")
    private LocalDate dateConsultation;

    @Column(name = "date_limite_reponse", nullable = false)
    private LocalDate dateLimiteReponse;

    @Builder.Default
    @Column(name = "statut", length = 30)
    private String statut = "EN_COURS"; // EN_COURS, CLOTUREE, ANNULEE

    @Builder.Default
    @Column(name = "critere_selection", length = 50)
    private String critereSelection = "MOINS_DISANT"; // MOINS_DISANT, MIEUX_DISANT, AUTRE

    @Column(name = "selection_justification", columnDefinition = "TEXT")
    private String selectionJustification; // Obligatoire si != MOINS_DISANT

    @Builder.Default
    @Column(name = "nb_fournisseurs_consultes")
    private Integer nbFournisseursConsultes = 0;

    @Builder.Default
    @Column(name = "nb_reponses_recues")
    private Integer nbReponsesRecues = 0;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "closed_at")
    private LocalDateTime closedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_demande_achat", nullable = false)
    private DemandeAchat demandeAchat;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "createur_id", nullable = false)
    private Utilisateur createur;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "validateur_selection_id")
    private Utilisateur validateurSelection; // Responsable Achats si sélection != moins-disant

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (dateConsultation == null) {
            dateConsultation = LocalDate.now();
        }
    }

    /**
     * Vérifie si une justification est requise pour la sélection
     */
    public boolean requiresJustification() {
        return !"MOINS_DISANT".equals(critereSelection);
    }
}
