package itu.org.gestionstock.model.vente;

import itu.org.gestionstock.model.auth.Utilisateur;
import itu.org.gestionstock.model.client.Client;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "commande_client")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CommandeClient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_commande_client")
    private Long idCommandeClient;

    @Column(name = "numero_commande", length = 50, nullable = false, unique = true)
    private String numeroCommande;

    @Builder.Default
    @Column(name = "statut", length = 30)
    private String statut = "BROUILLON";

    @Column(name = "date_commande")
    private LocalDate dateCommande;

    @Column(name = "date_livraison_souhaitee")
    private LocalDate dateLivraisonSouhaitee;

    @Column(name = "date_livraison_confirmee")
    private LocalDate dateLivraisonConfirmee;

    @Column(name = "montant_ht", precision = 15, scale = 2)
    private BigDecimal montantHt;

    @Column(name = "montant_tva", precision = 15, scale = 2)
    private BigDecimal montantTva;

    @Column(name = "montant_ttc", precision = 15, scale = 2)
    private BigDecimal montantTtc;

    @Column(name = "taux_remise", precision = 5, scale = 2)
    private BigDecimal tauxRemise;

    @Column(name = "adresse_livraison", columnDefinition = "TEXT")
    private String adresseLivraison;

    @Column(name = "commentaire", columnDefinition = "TEXT")
    private String commentaire;

    @Column(name = "motif_annulation", columnDefinition = "TEXT")
    private String motifAnnulation;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "validateur_remise")
    private Utilisateur validateurRemise;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "commercial_id")
    private Utilisateur commercial;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "client_id")
    private Client client;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "devis_client_id")
    private DevisClient devisClient;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (dateCommande == null) {
            dateCommande = LocalDate.now();
        }
    }
}
