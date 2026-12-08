package itu.org.gestionstock.model.vente;

import itu.org.gestionstock.model.auth.Utilisateur;
import itu.org.gestionstock.model.client.Client;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Entité représentant un devis client (proforma).
 * Conforme au CDC Module Vente - Section 4.2
 * 
 * Statuts possibles :
 * - BROUILLON : Devis en cours d'édition
 * - ENVOYE : Devis envoyé au client
 * - ACCEPTE : Client a accepté le devis
 * - REFUSE : Client a refusé le devis
 * - EXPIRE : Date de validité dépassée
 * - CONVERTI : Transformé en commande
 */
@Entity
@Table(name = "devis_clients", indexes = {
    @Index(name = "idx_devis_client_numero", columnList = "numero_devis"),
    @Index(name = "idx_devis_client_statut", columnList = "statut"),
    @Index(name = "idx_devis_client_date", columnList = "date_devis"),
    @Index(name = "idx_devis_client_client_id", columnList = "client_id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DevisClient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_devis_client")
    private Long idDevisClient;

    @Column(name = "numero_devis", length = 50, nullable = false, unique = true)
    private String numeroDevis;

    @Builder.Default
    @Column(name = "statut", length = 30, nullable = false)
    private String statut = "BROUILLON";

    @Column(name = "date_devis", nullable = false)
    private LocalDate dateDevis;

    @Column(name = "date_validite")
    private LocalDate dateValidite;

    @Column(name = "montant_ht", precision = 15, scale = 2)
    private BigDecimal montantHt;

    @Column(name = "montant_tva", precision = 15, scale = 2)
    private BigDecimal montantTva;

    @Column(name = "montant_ttc", precision = 15, scale = 2)
    private BigDecimal montantTtc;

    @Builder.Default
    @Column(name = "taux_remise", precision = 5, scale = 2)
    private BigDecimal tauxRemise = BigDecimal.ZERO;

    @Column(name = "commentaire", columnDefinition = "TEXT")
    private String commentaire;

    /**
     * Indique si une remise exceptionnelle a été accordée
     * (remise ligne > 10% ou remise globale > 5%)
     */
    @Builder.Default
    @Column(name = "remise_exceptionnelle")
    private Boolean remiseExceptionnelle = false;

    /**
     * Motif de la remise exceptionnelle si applicable
     */
    @Column(name = "motif_remise", length = 500)
    private String motifRemise;

    // ==================== TRAÇABILITÉ ====================

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "client_id", nullable = false)
    private Client client;

    /**
     * Commercial ayant créé le devis
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private Utilisateur createdBy;

    /**
     * Dernier utilisateur ayant modifié le devis
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "updated_by")
    private Utilisateur updatedBy;

    /**
     * Responsable ayant validé la remise exceptionnelle
     * Requis si remise_exceptionnelle = true
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "validateur_remise_id")
    private Utilisateur validateurRemise;

    // ==================== LIFECYCLE ====================

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (dateDevis == null) {
            dateDevis = LocalDate.now();
        }
        if (dateValidite == null) {
            // Validité par défaut : 30 jours
            dateValidite = dateDevis.plusDays(30);
        }
        if (tauxRemise == null) {
            tauxRemise = BigDecimal.ZERO;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // ==================== MÉTHODES MÉTIER ====================

    /**
     * Vérifie si le devis est modifiable
     */
    public boolean isModifiable() {
        return "BROUILLON".equals(statut);
    }

    /**
     * Vérifie si le devis peut être envoyé
     */
    public boolean isEnvoyable() {
        return "BROUILLON".equals(statut) && montantTtc != null && montantTtc.compareTo(BigDecimal.ZERO) > 0;
    }

    /**
     * Vérifie si le devis peut être converti en commande
     */
    public boolean isConvertible() {
        return "ACCEPTE".equals(statut);
    }

    /**
     * Vérifie si le devis est expiré
     */
    public boolean isExpire() {
        return dateValidite != null && LocalDate.now().isAfter(dateValidite) && !"ACCEPTE".equals(statut);
    }

    /**
     * Vérifie si une remise nécessite une validation
     * Selon CDC : remise ligne > 10% ou remise globale > 5%
     */
    public boolean necessiteValidationRemise() {
        return tauxRemise != null && tauxRemise.compareTo(new BigDecimal("5")) > 0;
    }
}
