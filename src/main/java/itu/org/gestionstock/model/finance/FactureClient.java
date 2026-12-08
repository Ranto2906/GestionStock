package itu.org.gestionstock.model.finance;
import itu.org.gestionstock.model.vente.Livraison;
import itu.org.gestionstock.model.vente.CommandeClient;
import itu.org.gestionstock.model.auth.Utilisateur;
import itu.org.gestionstock.model.client.Client;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "facture_client")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FactureClient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_facture_client")
    private Long idFactureClient;

    @Column(name = "numero_facture", length = 50, nullable = false, unique = true)
    private String numeroFacture;

    @Column(name = "date_facture")
    private LocalDate dateFacture;

    @Column(name = "date_echeance")
    private LocalDate dateEcheance;

    @Column(name = "montant_ht", precision = 15, scale = 2)
    private BigDecimal montantHt;

    @Column(name = "montant_tva", precision = 15, scale = 2)
    private BigDecimal montantTva;

    @Column(name = "montant_ttc", precision = 15, scale = 2)
    private BigDecimal montantTtc;

    /**
     * Champ transient pour stocker le montant payé (calculé à partir des paiements)
     * Non persisté en base, à renseigner par le service/controller
     */
    @Transient
    @Builder.Default
    private BigDecimal montantPaye = BigDecimal.ZERO;

    /**
     * Taux de remise globale (non persisté, initialisé à 0 pour éviter erreurs de template)
     */
    @Transient
    @Builder.Default
    private BigDecimal tauxRemise = BigDecimal.ZERO;

    @Builder.Default
    @Column(name = "statut", length = 30)
    private String statut = "EMISE";

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "comptable_id")
    private Utilisateur comptable;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "client_id")
    private Client client;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "livraison_id")
    private Livraison livraison;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "commande_id")
    private CommandeClient commande;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (dateFacture == null) {
            dateFacture = LocalDate.now();
        }
    }
}
