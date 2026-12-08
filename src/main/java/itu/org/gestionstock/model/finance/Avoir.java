package itu.org.gestionstock.model.finance;
import itu.org.gestionstock.model.auth.Utilisateur;
import itu.org.gestionstock.model.client.Client;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "avoir")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Avoir {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_avoir")
    private Long idAvoir;

    @Column(name = "numero_avoir", length = 50, nullable = false, unique = true)
    private String numeroAvoir;

    @Column(name = "motif", length = 100)
    private String motif;

    @Column(name = "montant_ht", precision = 15, scale = 2)
    private BigDecimal montantHt;

    @Column(name = "montant_tva", precision = 15, scale = 2)
    private BigDecimal montantTva;

    @Column(name = "montant_ttc", precision = 15, scale = 2)
    private BigDecimal montantTtc;

    @Builder.Default
    @Column(name = "statut", length = 30)
    private String statut = "EMIS";

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private Utilisateur createdBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "client_id")
    private Client client;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "facture_id")
    private FactureClient facture;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
