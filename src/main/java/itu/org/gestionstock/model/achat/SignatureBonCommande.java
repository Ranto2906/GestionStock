package itu.org.gestionstock.model.achat;

import itu.org.gestionstock.model.auth.Utilisateur;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

/**
 * Signature sur Bon de Commande - Traçabilité des signatures apposées
 * Gère la double signature obligatoire (DG, DAF)
 */
@Entity
@Table(name = "signature_bon_commande", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"id_bon_commande", "signataire_id", "type_signature"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SignatureBonCommande {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_signature")
    private Long idSignature;

    @Column(name = "type_signature", length = 30, nullable = false)
    private String typeSignature; // APPROBATION, CO_SIGNATURE, VALIDATION_FINALE

    @Column(name = "ordre_signature", nullable = false)
    private Integer ordreSignature;

    @Column(name = "date_signature")
    private LocalDateTime dateSignature;

    @Column(name = "commentaire", columnDefinition = "TEXT")
    private String commentaire;

    @Column(name = "signature_electronique", columnDefinition = "TEXT")
    private String signatureElectronique; // Hash ou référence signature

    @Column(name = "ip_address", length = 45)
    private String ipAddress;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_bon_commande", nullable = false)
    private BonCommande bonCommande;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "signataire_id", nullable = false)
    private Utilisateur signataire;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_habilitation")
    private HabilitationSignature habilitation;

    @PrePersist
    protected void onCreate() {
        if (dateSignature == null) {
            dateSignature = LocalDateTime.now();
        }
    }
}
