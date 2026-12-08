package itu.org.gestionstock.model.organisation;
import itu.org.gestionstock.model.auth.Utilisateur;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "site")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Site {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_site")
    private Long idSite;

    @Column(name = "code", length = 20, nullable = false, unique = true)
    private String code;

    @Column(name = "nom", length = 100, nullable = false)
    private String nom;

    @Column(name = "adresse", columnDefinition = "TEXT")
    private String adresse;

    @Builder.Default
    @Column(name = "active")
    private Boolean active = true;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "responsable_id")
    private Utilisateur responsable;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_type_site", nullable = false)
    private TypeSite typeSite;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_entite_legale", nullable = false)
    private EntiteLegale entiteLegale;
}
