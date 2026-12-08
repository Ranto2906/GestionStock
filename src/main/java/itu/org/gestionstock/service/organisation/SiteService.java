package itu.org.gestionstock.service.organisation;

import itu.org.gestionstock.model.organisation.Site;
import itu.org.gestionstock.model.organisation.EntiteLegale;
import itu.org.gestionstock.model.organisation.TypeSite;
import itu.org.gestionstock.repository.organisation.SiteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class SiteService {

    private final SiteRepository siteRepository;

    public List<Site> findAll() {
        return siteRepository.findAll();
    }

    public Optional<Site> findById(Long id) {
        return siteRepository.findById(id);
    }

    public Optional<Site> findByCode(String code) {
        return siteRepository.findByCode(code);
    }

    public List<Site> findAllActifs() {
        return siteRepository.findByActiveTrue();
    }

    public List<Site> findByTypeSite(TypeSite typeSite) {
        return siteRepository.findByTypeSite(typeSite);
    }

    public List<Site> findByTypeSiteId(Long typeSiteId) {
        return siteRepository.findByTypeSiteIdTypeSite(typeSiteId);
    }

    public List<Site> findByEntiteLegale(EntiteLegale entiteLegale) {
        return siteRepository.findByEntiteLegale(entiteLegale);
    }

    public List<Site> findByEntiteLegaleId(Long entiteLegaleId) {
        return siteRepository.findByEntiteLegaleIdEntiteLegale(entiteLegaleId);
    }

    public Site save(Site site) {
        return siteRepository.save(site);
    }

    public void deleteById(Long id) {
        siteRepository.deleteById(id);
    }

    public boolean existsByCode(String code) {
        return siteRepository.existsByCode(code);
    }
}
