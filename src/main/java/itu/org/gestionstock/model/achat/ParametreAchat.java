package itu.org.gestionstock.model.achat;

import itu.org.gestionstock.model.auth.Utilisateur;
import itu.org.gestionstock.model.organisation.EntiteLegale;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

/**
 * Paramètre Achat - Configuration des tolérances et seuils du module Achats
 */
@Entity
@Table(name = "parametre_achat", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"code_parametre", "id_entite_legale"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ParametreAchat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_parametre")
    private Long idParametre;

    @Column(name = "code_parametre", length = 50, nullable = false)
    private String codeParametre;

    @Column(name = "libelle", length = 200, nullable = false)
    private String libelle;

    @Column(name = "valeur", length = 500, nullable = false)
    private String valeur;

    @Builder.Default
    @Column(name = "type_valeur", length = 20)
    private String typeValeur = "TEXT"; // TEXT, NUMBER, BOOLEAN, JSON

    @Column(name = "categorie", length = 50)
    private String categorie; // TOLERANCE, SEUIL, WORKFLOW, GENERAL

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Builder.Default
    @Column(name = "modifiable")
    private Boolean modifiable = true;

    @Builder.Default
    @Column(name = "actif")
    private Boolean actif = true;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_entite_legale")
    private EntiteLegale entiteLegale; // NULL = global

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "modifie_par")
    private Utilisateur modifiePar;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    /**
     * Récupère la valeur comme BigDecimal
     */
    public java.math.BigDecimal getValeurAsNumber() {
        try {
            return new java.math.BigDecimal(valeur);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /**
     * Récupère la valeur comme Boolean
     */
    public Boolean getValeurAsBoolean() {
        return "true".equalsIgnoreCase(valeur) || "1".equals(valeur);
    }
}
