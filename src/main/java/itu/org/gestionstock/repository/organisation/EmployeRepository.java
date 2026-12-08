package itu.org.gestionstock.repository.organisation;

import itu.org.gestionstock.model.organisation.Employe;
import itu.org.gestionstock.model.organisation.Departement;
import itu.org.gestionstock.model.organisation.Site;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EmployeRepository extends JpaRepository<Employe, Long> {
    Optional<Employe> findByPersonneIdPersonne(Long personneId);

    Optional<Employe> findByUtilisateurIdUtilisateur(Long utilisateurId);

    List<Employe> findByDepartement(Departement departement);

    List<Employe> findByDepartementIdDepartement(Long departementId);

    List<Employe> findBySite(Site site);

    List<Employe> findBySiteIdSite(Long siteId);

    List<Employe> findByDateFinContratIsNull();
}
