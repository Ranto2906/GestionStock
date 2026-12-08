package itu.org.gestionstock.model.achat;
import itu.org.gestionstock.model.stock.Depot;
import itu.org.gestionstock.model.fournisseur.Fournisseur;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "reception")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Reception {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_reception")
    private Long idReception;

    @Column(name = "numero_reception", length = 50, nullable = false, unique = true)
    private String numeroReception;

    @Builder.Default
    @Column(name = "statut", length = 30)
    private String statut = "EN_COURS";

    @Column(name = "date_reception")
    private LocalDate dateReception;

    @Column(name = "transporteur", length = 100)
    private String transporteur;

    @Column(name = "numero_colis", length = 100)
    private String numeroColis;

    @Column(name = "commentaire", columnDefinition = "TEXT")
    private String commentaire;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_bon_commande", nullable = false)
    private BonCommande bonCommande;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_fournisseur", nullable = false)
    private Fournisseur fournisseur;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_depot", nullable = false)
    private Depot depot;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (dateReception == null) {
            dateReception = LocalDate.now();
        }
    }
}
