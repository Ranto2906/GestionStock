package itu.org.gestionstock.model.achat;
import itu.org.gestionstock.model.stock.Depot;
import itu.org.gestionstock.model.organisation.Site;
import itu.org.gestionstock.model.organisation.Departement;
import itu.org.gestionstock.model.auth.Utilisateur;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "demande_achat")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DemandeAchat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_demande_achat")
    private Long idDemandeAchat;

    @Column(name = "numero_da", length = 50, nullable = false, unique = true)
    private String numeroDa;

    @Column(name = "priorite", length = 20)
    private String priorite;

    @Column(name = "motif", columnDefinition = "TEXT")
    private String motif;

    @Column(name = "date_demande")
    private LocalDate dateDemande;

    @Column(name = "date_besoin")
    private LocalDate dateBesoin;

    @Column(name = "montant_estime", precision = 15, scale = 2)
    private BigDecimal montantEstime;

    @Builder.Default
    @Column(name = "statut", length = 30)
    private String statut = "BROUILLON";

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_departement", nullable = false)
    private Departement departement;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_site", nullable = false)
    private Site site;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_depot", nullable = false)
    private Depot depot;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "demandeur_id")
    private Utilisateur demandeur;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "valide_par")
    private Utilisateur validePar;

    @OneToMany(mappedBy = "demandeAchat", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    private List<LigneDemandeAchat> lignes = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (dateDemande == null) {
            dateDemande = LocalDate.now();
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
