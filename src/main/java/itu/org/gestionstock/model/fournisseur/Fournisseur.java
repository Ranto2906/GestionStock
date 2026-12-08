package itu.org.gestionstock.model.fournisseur;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "fournisseur")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Fournisseur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_fournisseur")
    private Long idFournisseur;

    @Column(name = "code_fournisseur", length = 50, nullable = false, unique = true)
    private String codeFournisseur;

    @Column(name = "raison_sociale", length = 200, nullable = false)
    private String raisonSociale;

    @Column(name = "type_fournisseur", length = 50)
    private String typeFournisseur;

    @Column(name = "adresse", columnDefinition = "TEXT")
    private String adresse;

    @Column(name = "ville", length = 50)
    private String ville;

    @Column(name = "code_postal", length = 10)
    private String codePostal;

    @Column(name = "pays", length = 50)
    private String pays;

    @Column(name = "contact_nom", length = 100)
    private String contactNom;

    @Column(name = "contact_email", length = 100)
    private String contactEmail;

    @Column(name = "contact_telephone", length = 20)
    private String contactTelephone;

    @Column(name = "conditions_paiement", length = 50)
    private String conditionsPaiement;

    @Column(name = "delai_livraison")
    private Integer delaiLivraison;

    @Builder.Default
    @Column(name = "actif")
    private Boolean actif = true;
}
