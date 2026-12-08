package itu.org.gestionstock.repository.organisation;

import itu.org.gestionstock.model.organisation.EntiteLegale;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EntiteLegaleRepository extends JpaRepository<EntiteLegale, Long> {
    Optional<EntiteLegale> findByCode(String code);

    List<EntiteLegale> findByActiveTrue();

    List<EntiteLegale> findByPaysIgnoreCase(String pays);

    boolean existsByCode(String code);
}
