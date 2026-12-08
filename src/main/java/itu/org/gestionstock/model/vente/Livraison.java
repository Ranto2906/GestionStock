package itu.org.gestionstock.model.vente;
import itu.org.gestionstock.model.stock.Depot;
import itu.org.gestionstock.model.auth.Utilisateur;
import itu.org.gestionstock.model.client.Client;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "livraison")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Livraison {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_livraison")
    private Long idLivraison;

    @Column(name = "numero_livraison", length = 50, nullable = false, unique = true)
    private String numeroLivraison;

    @Builder.Default
    @Column(name = "statut", length = 30)
    private String statut = "EN_PREPARATION";

    @Column(name = "date_livraison")
    private LocalDate dateLivraison;

    @Column(name = "transporteur", length = 100)
    private String transporteur;

    @Column(name = "numero_colis", length = 100)
    private String numeroColis;

    @Column(name = "adresse_livraison", columnDefinition = "TEXT")
    private String adresseLivraison;

    @Column(name = "commentaire", columnDefinition = "TEXT")
    private String commentaire;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "magasinier_id")
    private Utilisateur magasinier;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "depot_id")
    private Depot depot;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "client_id")
    private Client client;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "commande_id")
    private CommandeClient commande;

    /**
     * Lignes de livraison (chargées à la demande, non persistées via cette relation)
     */
    @Transient
    @Builder.Default
    private List<LigneLivraison> lignes = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (dateLivraison == null) {
            dateLivraison = LocalDate.now();
        }
    }
}
