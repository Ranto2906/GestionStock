package itu.org.gestionstock.repository.organisation;

import itu.org.gestionstock.model.organisation.TypeSite;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TypeSiteRepository extends JpaRepository<TypeSite, Long> {
    Optional<TypeSite> findByCode(String code);

    Optional<TypeSite> findByNomTypeSite(String nomTypeSite);
}
