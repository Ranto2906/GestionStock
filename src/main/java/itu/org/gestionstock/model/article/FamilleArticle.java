package itu.org.gestionstock.model.article;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "famille_article")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FamilleArticle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_famille_article")
    private Long idFamilleArticle;

    @Column(name = "code", length = 20, nullable = false, unique = true)
    private String code;

    @Column(name = "nom", length = 100, nullable = false)
    private String nom;

    @Builder.Default
    @Column(name = "tracabilite_lot_obligatoire")
    private Boolean tracabiliteLotObligatoire = false;

    @Builder.Default
    @Column(name = "methode_valorisation", length = 10)
    private String methodeValorisation = "FIFO";

    @Builder.Default
    @Column(name = "dluo_obligatoire")
    private Boolean dluoObligatoire = false;

    @Builder.Default
    @Column(name = "dlc_obligatoire")
    private Boolean dlcObligatoire = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    private FamilleArticle parent;
}
