package itu.org.gestionstock.model.stock;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "emplacement")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Emplacement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_emplacement")
    private Long idEmplacement;

    @Column(name = "code_emplacement", length = 50, nullable = false, unique = true)
    private String codeEmplacement;

    @Column(name = "zone", length = 50)
    private String zone;

    @Column(name = "allee", length = 10)
    private String allee;

    @Column(name = "etagere", length = 10)
    private String etagere;

    @Column(name = "niveau", length = 10)
    private String niveau;

    @Column(name = "capacite", precision = 15, scale = 2)
    private BigDecimal capacite;

    @Builder.Default
    @Column(name = "actif")
    private Boolean actif = true;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_depot", nullable = false)
    private Depot depot;
}
