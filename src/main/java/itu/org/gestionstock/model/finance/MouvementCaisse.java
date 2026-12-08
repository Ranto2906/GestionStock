package itu.org.gestionstock.model.finance;
import itu.org.gestionstock.model.auth.Utilisateur;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "mouvement_caisse")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MouvementCaisse {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_mouvement_caisse")
    private Long idMouvementCaisse;

    @Column(name = "numero_mouvement", length = 50, nullable = false, unique = true)
    private String numeroMouvement;

    @Column(name = "type_mouvement", length = 30)
    private String typeMouvement;

    @Column(name = "montant", precision = 15, scale = 2, nullable = false)
    private BigDecimal montant;

    @Column(name = "sens", length = 1)
    private String sens; // 'E' pour Entrée, 'S' pour Sortie

    @Column(name = "date_mouvement")
    private LocalDateTime dateMouvement;

    @Column(name = "reference_document", length = 100)
    private String referenceDocument;

    @Column(name = "motif", columnDefinition = "TEXT")
    private String motif;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_caisse", nullable = false)
    private Caisse caisse;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_utilisateur")
    private Utilisateur utilisateur;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_paiement_client")
    private PaiementClient paiementClient;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_paiement_fournisseur")
    private PaiementFournisseur paiementFournisseur;

    @PrePersist
    protected void onCreate() {
        dateMouvement = LocalDateTime.now();
    }
}
