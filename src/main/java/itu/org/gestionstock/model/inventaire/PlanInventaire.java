package itu.org.gestionstock.model.inventaire;
import itu.org.gestionstock.model.auth.Utilisateur;
import itu.org.gestionstock.model.stock.Depot;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "plan_inventaire")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PlanInventaire {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_plan_inventaire")
    private Long idPlanInventaire;

    @Column(name = "type_inventaire", length = 30)
    private String typeInventaire;

    @Column(name = "annee")
    private Integer annee;

    @Column(name = "mois")
    private Integer mois;

    @Builder.Default
    @Column(name = "statut", length = 30)
    private String statut = "PLANIFIE";

    @Column(name = "date_debut_prevue")
    private LocalDate dateDebutPrevue;

    @Column(name = "date_fin_prevue")
    private LocalDate dateFinPrevue;

    @Column(name = "date_debut_reelle")
    private LocalDate dateDebutReelle;

    @Column(name = "date_fin_reelle")
    private LocalDate dateFinReelle;

    @Column(name = "frequence_jours")
    private Integer frequenceJours;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "responsable_id")
    private Utilisateur responsable;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "depot_id")
    private Depot depot;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
