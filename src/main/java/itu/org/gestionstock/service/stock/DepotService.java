package itu.org.gestionstock.service.stock;

import itu.org.gestionstock.model.stock.Depot;
import itu.org.gestionstock.model.organisation.Site;
import itu.org.gestionstock.repository.stock.DepotRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class DepotService {

    private final DepotRepository depotRepository;

    public List<Depot> findAll() {
        return depotRepository.findAll();
    }

    public Optional<Depot> findById(Long id) {
        return depotRepository.findById(id);
    }

    public Optional<Depot> findByCodeAndSite(String code, Site site) {
        return depotRepository.findByCodeAndSite(code, site);
    }

    public Optional<Depot> findByCodeAndSiteId(String code, Long siteId) {
        return depotRepository.findByCodeAndSiteIdSite(code, siteId);
    }

    public List<Depot> findBySite(Site site) {
        return depotRepository.findBySite(site);
    }

    public List<Depot> findBySiteId(Long siteId) {
        return depotRepository.findBySiteIdSite(siteId);
    }

    public List<Depot> findByTypeDepot(String typeDepot) {
        return depotRepository.findByTypeDepot(typeDepot);
    }

    public Depot save(Depot depot) {
        return depotRepository.save(depot);
    }

    public void deleteById(Long id) {
        depotRepository.deleteById(id);
    }
}
