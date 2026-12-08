package itu.org.gestionstock.model.stock;
import itu.org.gestionstock.model.auth.Utilisateur;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "ajustement_stock")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AjustementStock {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_ajustement_stock")
    private Long idAjustementStock;

    @Column(name = "numero_ajustement", length = 50, nullable = false, unique = true)
    private String numeroAjustement;

    @Column(name = "type_ajustement", length = 30)
    private String typeAjustement;

    @Builder.Default
    @Column(name = "statut", length = 30)
    private String statut = "DEMANDE";

    @Column(name = "date_demande")
    private LocalDate dateDemande;

    @Column(name = "date_validation")
    private LocalDate dateValidation;

    @Column(name = "montant_total", precision = 15, scale = 2)
    private BigDecimal montantTotal;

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
    @JoinColumn(name = "depot_id")
    private Depot depot;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (dateDemande == null) {
            dateDemande = LocalDate.now();
        }
    }
}
