package itu.org.gestionstock.repository.stock;

import itu.org.gestionstock.model.stock.Depot;
import itu.org.gestionstock.model.stock.Emplacement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EmplacementRepository extends JpaRepository<Emplacement, Long> {
    Optional<Emplacement> findByCodeEmplacement(String codeEmplacement);

    List<Emplacement> findByDepot(Depot depot);

    List<Emplacement> findByDepotIdDepot(Long depotId);

    List<Emplacement> findByDepotAndActifTrue(Depot depot);

    List<Emplacement> findByZone(String zone);

    List<Emplacement> findByActifTrue();

    boolean existsByCodeEmplacement(String codeEmplacement);
}
