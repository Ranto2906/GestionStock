package itu.org.gestionstock.model.organisation;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "type_site")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TypeSite {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_type_site")
    private Long idTypeSite;

    @Column(name = "nom_type_site", length = 50)
    private String nomTypeSite;

    @Column(name = "code", length = 50)
    private String code;
}
