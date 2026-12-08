package itu.org.gestionstock.repository.organisation;

import itu.org.gestionstock.model.organisation.Departement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface DepartementRepository extends JpaRepository<Departement, Long> {
    Optional<Departement> findByNomDepartement(String nomDepartement);

    boolean existsByNomDepartement(String nomDepartement);
}
