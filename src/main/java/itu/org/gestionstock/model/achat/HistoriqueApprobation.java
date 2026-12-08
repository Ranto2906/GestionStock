package itu.org.gestionstock.model.achat;

import itu.org.gestionstock.model.auth.Role;
import itu.org.gestionstock.model.auth.Utilisateur;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Historique des approbations - Table d'audit trail
 * Enregistre toutes les décisions d'approbation pour traçabilité complète
 */
@Entity
@Table(name = "historique_approbation")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HistoriqueApprobation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_historique")
    private Long idHistorique;

    @Column(name = "type_document", length = 30, nullable = false)
    private String typeDocument; // DA, BC, PROFORMA, FACTURE, ENGAGEMENT

    @Column(name = "document_id", nullable = false)
    private Long documentId;

    @Column(name = "numero_document", length = 50)
    private String numeroDocument;

    @Builder.Default
    @Column(name = "niveau_validation")
    private Integer niveauValidation = 1; // 1=N1, 2=N2, 3=N3

    @Column(name = "decision", length = 20, nullable = false)
    private String decision; // APPROUVE, REJETE, RETOURNE, ANNULE

    @Column(name = "commentaire", columnDefinition = "TEXT")
    private String commentaire;

    @Column(name = "motif_rejet", columnDefinition = "TEXT")
    private String motifRejet;

    @Column(name = "montant_document", precision = 15, scale = 2)
    private BigDecimal montantDocument;

    @Column(name = "date_decision")
    private LocalDateTime dateDecision;

    @Column(name = "ip_address", length = 45)
    private String ipAddress;

    @Column(name = "user_agent", columnDefinition = "TEXT")
    private String userAgent;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "approbateur_id", nullable = false)
    private Utilisateur approbateur;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_role_approbateur", nullable = false)
    private Role roleApprobateur;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "delegue_par")
    private Utilisateur deleguePar;

    @PrePersist
    protected void onCreate() {
        if (dateDecision == null) {
            dateDecision = LocalDateTime.now();
        }
    }
}
