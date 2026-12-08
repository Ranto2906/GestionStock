package itu.org.gestionstock.model.article;
import itu.org.gestionstock.model.auth.Utilisateur;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Table(name = "lot_article")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LotArticle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_lot_article")
    private Long idLotArticle;

    @Column(name = "numero_lot", length = 50)
    private String numeroLot;

    @Column(name = "numero_serie", length = 50)
    private String numeroSerie;

    @Column(name = "date_fabrication")
    private LocalDate dateFabrication;

    @Column(name = "date_reception")
    private LocalDate dateReception;

    @Column(name = "dlc")
    private LocalDate dlc;

    @Column(name = "dluo")
    private LocalDate dluo;

    @Column(name = "ddm")
    private LocalDate ddm;

    @Column(name = "statut", length = 50)
    private String statut;

    @Column(name = "created_at")
    private LocalDate createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private Utilisateur createdBy;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDate.now();
    }
}
