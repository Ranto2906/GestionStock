package itu.org.gestionstock.model.article;
import itu.org.gestionstock.model.auth.Utilisateur;
import itu.org.gestionstock.model.fournisseur.Fournisseur;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "prix_article")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PrixArticle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_prix_article")
    private Long idPrixArticle;

    @Column(name = "type_prix", length = 20)
    private String typePrix;

    @Column(name = "valeur", precision = 15, scale = 4, nullable = false)
    private BigDecimal valeur;

    @Builder.Default
    @Column(name = "devise", length = 3)
    private String devise = "EUR";

    @Column(name = "date_debut", nullable = false)
    private LocalDate dateDebut;

    @Column(name = "date_fin")
    private LocalDate dateFin;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private Utilisateur createdBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_article", nullable = false)
    private Article article;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_fournisseur", nullable = false)
    private Fournisseur fournisseur;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
