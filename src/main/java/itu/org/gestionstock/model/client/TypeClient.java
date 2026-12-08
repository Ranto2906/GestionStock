package itu.org.gestionstock.model.client;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "type_client")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TypeClient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_type_client")
    private Long idTypeClient;

    @Column(name = "libelle", length = 50, nullable = false)
    private String libelle;

    @Column(name = "code", length = 50)
    private String code;
}
