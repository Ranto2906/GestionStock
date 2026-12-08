package itu.org.gestionstock.model.achat;
import itu.org.gestionstock.model.auth.Utilisateur;
import itu.org.gestionstock.model.fournisseur.Fournisseur;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "bon_commande")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BonCommande {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_bon_commande")
    private Long idBonCommande;

    @Column(name = "numero_bc", length = 50, nullable = false, unique = true)
    private String numeroBc;

    @Builder.Default
    @Column(name = "statut", length = 30)
    private String statut = "BROUILLON";

    @Column(name = "date_commande")
    private LocalDate dateCommande;

    @Column(name = "date_livraison_prevue")
    private LocalDate dateLivraisonPrevue;

    @Column(name = "conditions_paiement", length = 50)
    private String conditionsPaiement;

    @Column(name = "incoterm", length = 20)
    private String incoterm;

    @Column(name = "montant_total", precision = 15, scale = 2)
    private BigDecimal montantTotal;

    @Column(name = "montant_tva", precision = 15, scale = 2)
    private BigDecimal montantTva;

    @Builder.Default
    @Column(name = "devise", length = 3)
    private String devise = "EUR";

    @Column(name = "date_validation")
    private LocalDateTime dateValidation;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_demande_achat")
    private DemandeAchat demandeAchat;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_fournisseur", nullable = false)
    private Fournisseur fournisseur;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_proforma")
    private ProformaFournisseur proforma;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "valide_par")
    private Utilisateur validePar;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (dateCommande == null) {
            dateCommande = LocalDate.now();
        }
    }
}
