package itu.org.gestionstock.model.achat;

import itu.org.gestionstock.model.auth.Role;
import itu.org.gestionstock.model.auth.Utilisateur;
import itu.org.gestionstock.model.organisation.EntiteLegale;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Habilitation de signature - Autorisations pour signer des documents (BC, chèques, etc.)
 * Gère les signataires habilités selon les montants et types de documents
 */
@Entity
@Table(name = "habilitation_signature")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HabilitationSignature {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_habilitation")
    private Long idHabilitation;

    @Column(name = "type_document", length = 30, nullable = false)
    private String typeDocument; // BC, DA, CHEQUE, VIREMENT

    @Builder.Default
    @Column(name = "montant_min", precision = 15, scale = 2)
    private BigDecimal montantMin = BigDecimal.ZERO;

    @Column(name = "montant_max", precision = 15, scale = 2)
    private BigDecimal montantMax;

    @Builder.Default
    @Column(name = "signature_obligatoire")
    private Boolean signatureObligatoire = true;

    @Builder.Default
    @Column(name = "ordre_signature")
    private Integer ordreSignature = 1; // 1 = première signature, 2 = co-signature

    @Column(name = "date_debut", nullable = false)
    private LocalDate dateDebut;

    @Column(name = "date_fin")
    private LocalDate dateFin;

    @Builder.Default
    @Column(name = "actif")
    private Boolean actif = true;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_utilisateur", nullable = false)
    private Utilisateur utilisateur;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_role", nullable = false)
    private Role role;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_entite_legale")
    private EntiteLegale entiteLegale;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "accorde_par", nullable = false)
    private Utilisateur accordePar;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    /**
     * Vérifie si l'habilitation est valide pour un montant donné
     */
    public boolean isValidForAmount(BigDecimal montant) {
        if (!Boolean.TRUE.equals(actif)) return false;
        
        LocalDate today = LocalDate.now();
        if (today.isBefore(dateDebut)) return false;
        if (dateFin != null && today.isAfter(dateFin)) return false;
        
        if (montant.compareTo(montantMin) < 0) return false;
        if (montantMax != null && montant.compareTo(montantMax) > 0) return false;
        
        return true;
    }
}
