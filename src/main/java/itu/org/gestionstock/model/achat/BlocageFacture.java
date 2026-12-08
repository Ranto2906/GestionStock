package itu.org.gestionstock.model.achat;

import itu.org.gestionstock.model.auth.Utilisateur;
import itu.org.gestionstock.model.finance.FactureFournisseur;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Blocage Facture - Gestion des blocages automatiques et manuels
 * Applique la séparation des tâches (réceptionnaire ≠ validateur facture)
 */
@Entity
@Table(name = "blocage_facture")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BlocageFacture {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_blocage")
    private Long idBlocage;

    @Column(name = "type_blocage", length = 50, nullable = false)
    private String typeBlocage; // ECART_PRIX, ECART_QUANTITE, RECEPTION_INCOMPLETE, SEPARATION_TACHES

    @Column(name = "motif", columnDefinition = "TEXT", nullable = false)
    private String motif;

    @Column(name = "montant_ecart", precision = 15, scale = 2)
    private BigDecimal montantEcart;

    @Builder.Default
    @Column(name = "statut", length = 30)
    private String statut = "ACTIF"; // ACTIF, LEVE, FORCE

    @Column(name = "date_blocage")
    private LocalDateTime dateBlocage;

    @Column(name = "date_levee")
    private LocalDateTime dateLevee;

    @Column(name = "commentaire_levee", columnDefinition = "TEXT")
    private String commentaireLevee;

    @Builder.Default
    @Column(name = "bloque_par_systeme")
    private Boolean bloqueParSysteme = true;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_facture_fournisseur", nullable = false)
    private FactureFournisseur factureFournisseur;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "leve_par")
    private Utilisateur levePar;

    @PrePersist
    protected void onCreate() {
        if (dateBlocage == null) {
            dateBlocage = LocalDateTime.now();
        }
    }
}
