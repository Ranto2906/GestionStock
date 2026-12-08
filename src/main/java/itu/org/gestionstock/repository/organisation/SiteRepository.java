package itu.org.gestionstock.repository.organisation;

import itu.org.gestionstock.model.organisation.EntiteLegale;
import itu.org.gestionstock.model.organisation.Site;
import itu.org.gestionstock.model.organisation.TypeSite;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SiteRepository extends JpaRepository<Site, Long> {
    Optional<Site> findByCode(String code);

    List<Site> findByActiveTrue();

    List<Site> findByTypeSite(TypeSite typeSite);

    List<Site> findByTypeSiteIdTypeSite(Long typeSiteId);

    List<Site> findByEntiteLegale(EntiteLegale entiteLegale);

    List<Site> findByEntiteLegaleIdEntiteLegale(Long entiteLegaleId);

    boolean existsByCode(String code);
}
