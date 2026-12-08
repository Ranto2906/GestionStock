package itu.org.gestionstock.repository.finance;

import itu.org.gestionstock.model.finance.Caisse;
import itu.org.gestionstock.model.organisation.Site;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CaisseRepository extends JpaRepository<Caisse, Long> {
    Optional<Caisse> findByCodeCaisse(String codeCaisse);

    List<Caisse> findByStatut(String statut);

    List<Caisse> findBySite(Site site);

    List<Caisse> findBySiteIdSite(Long siteId);

    boolean existsByCodeCaisse(String codeCaisse);
}
