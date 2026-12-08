package itu.org.gestionstock.model.organisation;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "entite_legale")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EntiteLegale {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_entite_legale")
    private Long idEntiteLegale;

    @Column(name = "code", length = 20, nullable = false, unique = true)
    private String code;

    @Column(name = "nom", length = 100, nullable = false)
    private String nom;

    @Column(name = "adresse", columnDefinition = "TEXT")
    private String adresse;

    @Column(name = "ville", length = 50)
    private String ville;

    @Column(name = "code_postal", length = 10)
    private String codePostal;

    @Column(name = "pays", length = 50)
    private String pays;

    @Builder.Default
    @Column(name = "active")
    private Boolean active = true;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
