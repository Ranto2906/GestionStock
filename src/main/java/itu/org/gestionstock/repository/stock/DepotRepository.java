package itu.org.gestionstock.repository.stock;

import itu.org.gestionstock.model.stock.Depot;
import itu.org.gestionstock.model.organisation.Site;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DepotRepository extends JpaRepository<Depot, Long> {
    Optional<Depot> findByCodeAndSite(String code, Site site);

    Optional<Depot> findByCodeAndSiteIdSite(String code, Long siteId);

    List<Depot> findBySite(Site site);

    List<Depot> findBySiteIdSite(Long siteId);

    List<Depot> findByTypeDepot(String typeDepot);
}
