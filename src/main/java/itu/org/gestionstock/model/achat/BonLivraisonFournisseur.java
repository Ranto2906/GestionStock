package itu.org.gestionstock.model.achat;

import itu.org.gestionstock.model.auth.Utilisateur;
import itu.org.gestionstock.model.fournisseur.Fournisseur;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Bon de Livraison Fournisseur (BL) - Document externe du fournisseur
 * Différent du Bon de Réception (BR) qui est le document interne
 */
@Entity
@Table(name = "bon_livraison_fournisseur", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"numero_bl_fournisseur", "id_fournisseur"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BonLivraisonFournisseur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_bl_fournisseur")
    private Long idBlFournisseur;

    @Column(name = "numero_bl_fournisseur", length = 100, nullable = false)
    private String numeroBlFournisseur; // Numéro du fournisseur

    @Column(name = "reference_interne", length = 50, nullable = false, unique = true)
    private String referenceInterne; // Numéro interne système

    @Column(name = "date_bl", nullable = false)
    private LocalDate dateBl;

    @Column(name = "date_reception_bl")
    private LocalDate dateReceptionBl;

    @Column(name = "transporteur", length = 100)
    private String transporteur;

    @Column(name = "numero_tracking", length = 100)
    private String numeroTracking;

    @Column(name = "poids_total", precision = 10, scale = 3)
    private BigDecimal poidsTotal;

    @Column(name = "nombre_colis")
    private Integer nombreColis;

    @Column(name = "commentaire", columnDefinition = "TEXT")
    private String commentaire;

    @Column(name = "piece_jointe_url", columnDefinition = "TEXT")
    private String pieceJointeUrl;

    @Builder.Default
    @Column(name = "statut", length = 30)
    private String statut = "RECU"; // RECU, CONTROLE, ECART_DETECTE, VALIDE

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_bon_commande", nullable = false)
    private BonCommande bonCommande;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_fournisseur", nullable = false)
    private Fournisseur fournisseur;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "recu_par", nullable = false)
    private Utilisateur recuPar;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (dateReceptionBl == null) {
            dateReceptionBl = LocalDate.now();
        }
    }
}
