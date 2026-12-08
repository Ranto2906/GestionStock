package itu.org.gestionstock.model.achat;
import itu.org.gestionstock.model.article.Article;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "ligne_demande_achat")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LigneDemandeAchat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_ligne_demande_achat")
    private Long idLigneDemandeAchat;

    @Column(name = "quantite_demandee", precision = 15, scale = 4, nullable = false)
    private BigDecimal quantiteDemandee;

    @Builder.Default
    @Column(name = "quantite_commandee", precision = 15, scale = 4)
    private BigDecimal quantiteCommandee = BigDecimal.ZERO;

    @Builder.Default
    @Column(name = "quantite_recue", precision = 15, scale = 4)
    private BigDecimal quantiteRecue = BigDecimal.ZERO;

    @Column(name = "prix_estime", precision = 15, scale = 4)
    private BigDecimal prixEstime;

    @Column(name = "unite", length = 20)
    private String unite;

    @Column(name = "commentaire", columnDefinition = "TEXT")
    private String commentaire;

    @Column(name = "created_at")
    private LocalDate createdAt;

    @Column(name = "updated_at")
    private LocalDate updatedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_demande_achat", nullable = false)
    private DemandeAchat demandeAchat;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_article", nullable = false)
    private Article article;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDate.now();
    }
}
