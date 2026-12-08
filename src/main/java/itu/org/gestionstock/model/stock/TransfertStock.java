package itu.org.gestionstock.model.stock;
import itu.org.gestionstock.model.auth.Utilisateur;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "transfert_stock")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TransfertStock {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_transfert_stock")
    private Long idTransfertStock;

    @Column(name = "numero_transfert", length = 50, nullable = false, unique = true)
    private String numeroTransfert;

    @Builder.Default
    @Column(name = "statut", length = 30)
    private String statut = "DEMANDE";

    @Column(name = "date_demande")
    private LocalDate dateDemande;

    @Column(name = "date_validation")
    private LocalDate dateValidation;

    @Column(name = "date_expedition")
    private LocalDate dateExpedition;

    @Column(name = "date_reception")
    private LocalDate dateReception;

    @Column(name = "commentaire", columnDefinition = "TEXT")
    private String commentaire;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "validateur_id")
    private Utilisateur validateur;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "demandeur_id")
    private Utilisateur demandeur;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "depot_destination_id")
    private Depot depotDestination;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "depot_origine_id")
    private Depot depotOrigine;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (dateDemande == null) {
            dateDemande = LocalDate.now();
        }
    }
}
