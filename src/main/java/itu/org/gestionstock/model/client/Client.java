package itu.org.gestionstock.model.client;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "client")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Client {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_client")
    private Long idClient;

    @Column(name = "code_client", length = 50, nullable = false, unique = true)
    private String codeClient;

    @Column(name = "raison_sociale", length = 200, nullable = false)
    private String raisonSociale;

    @Column(name = "adresse_facturation", columnDefinition = "TEXT")
    private String adresseFacturation;

    @Column(name = "adresse_livraison", columnDefinition = "TEXT")
    private String adresseLivraison;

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

    @Column(name = "plafond_credit", precision = 15, scale = 2)
    private BigDecimal plafondCredit;

    @Builder.Default
    @Column(name = "actif")
    private Boolean actif = true;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_type_client", nullable = false)
    private TypeClient typeClient;
}
