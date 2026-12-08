package itu.org.gestionstock.model.achat;
import itu.org.gestionstock.model.fournisseur.Fournisseur;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "devis_achat")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DevisAchat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_devis_achat")
    private Long idDevisAchat;

    @Column(name = "numero_devis", length = 50, nullable = false, unique = true)
    private String numeroDevis;

    @Builder.Default
    @Column(name = "statut", length = 30)
    private String statut = "BROUILLON";

    @Column(name = "date_devis")
    private LocalDate dateDevis;

    @Column(name = "date_validite")
    private LocalDate dateValidite;

    @Column(name = "montant_ht", precision = 15, scale = 2)
    private BigDecimal montantHt;

    @Column(name = "montant_tva", precision = 15, scale = 2)
    private BigDecimal montantTva;

    @Column(name = "montant_ttc", precision = 15, scale = 2)
    private BigDecimal montantTtc;

    @Column(name = "taux_remise", precision = 5, scale = 2)
    private BigDecimal tauxRemise;

    @Column(name = "conditions_paiement", length = 50)
    private String conditionsPaiement;

    @Column(name = "commentaire", columnDefinition = "TEXT")
    private String commentaire;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fournisseur_id")
    private Fournisseur fournisseur;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (dateDevis == null) {
            dateDevis = LocalDate.now();
        }
    }
}
