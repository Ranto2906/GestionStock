package itu.org.gestionstock.model.auth;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "regle_acces")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RegleAcces {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_regle_acces")
    private Long idRegleAcces;

    @Column(name = "module_", length = 50)
    private String module;

    @Column(name = "action", length = 50)
    private String action;

    @Column(name = "condition_type", length = 20)
    private String conditionType;

    @Column(name = "condition_valeur", columnDefinition = "TEXT")
    private String conditionValeur;

    @Column(name = "condition_operateur", length = 10)
    private String conditionOperateur;

    @Builder.Default
    @Column(name = "actif")
    private Boolean actif = true;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_role", nullable = false)
    private Role role;
}
