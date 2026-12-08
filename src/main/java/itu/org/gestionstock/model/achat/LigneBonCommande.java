package itu.org.gestionstock.model.achat;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "ligne_bon_commande")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LigneBonCommande {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_ligne_bon_commande")
    private Long idLigneBonCommande;

    @Column(name = "quantite_commandee", precision = 15, scale = 4, nullable = false)
    private BigDecimal quantiteCommandee;

    @Builder.Default
    @Column(name = "quantite_recue", precision = 15, scale = 4)
    private BigDecimal quantiteRecue = BigDecimal.ZERO;

    @Column(name = "prix_unitaire", precision = 15, scale = 4, nullable = false)
    private BigDecimal prixUnitaire;

    @Builder.Default
    @Column(name = "remise", precision = 5, scale = 2)
    private BigDecimal remise = BigDecimal.ZERO;

    @Column(name = "taux_tva", precision = 5, scale = 2)
    private BigDecimal tauxTva;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ligne_da_id", nullable = false)
    private LigneDemandeAchat ligneDa;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_bon_commande", nullable = false)
    private BonCommande bonCommande;
}
