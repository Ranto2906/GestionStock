package itu.org.gestionstock.repository.client;

import itu.org.gestionstock.model.client.TypeClient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TypeClientRepository extends JpaRepository<TypeClient, Long> {
    Optional<TypeClient> findByCode(String code);

    Optional<TypeClient> findByLibelle(String libelle);
}
