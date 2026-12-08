package itu.org.gestionstock.model.finance;
import itu.org.gestionstock.model.organisation.Site;
import itu.org.gestionstock.model.auth.Utilisateur;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "caisse")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Caisse {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_caisse")
    private Long idCaisse;

    @Column(name = "code_caisse", length = 50, nullable = false, unique = true)
    private String codeCaisse;

    @Column(name = "libelle", length = 100, nullable = false)
    private String libelle;

    @Builder.Default
    @Column(name = "solde_actuel", precision = 15, scale = 2)
    private BigDecimal soldeActuel = BigDecimal.ZERO;

    @Builder.Default
    @Column(name = "solde_initial", precision = 15, scale = 2)
    private BigDecimal soldeInitial = BigDecimal.ZERO;

    @Column(name = "date_ouverture")
    private LocalDate dateOuverture;

    @Column(name = "date_fermeture")
    private LocalDate dateFermeture;

    @Builder.Default
    @Column(name = "statut", length = 30)
    private String statut = "OUVERTE";

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_site")
    private Site site;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "responsable_id")
    private Utilisateur responsable;
}
