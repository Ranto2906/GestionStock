package itu.org.gestionstock.service.finance;

import itu.org.gestionstock.model.finance.Caisse;
import itu.org.gestionstock.model.organisation.Site;
import itu.org.gestionstock.repository.finance.CaisseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class CaisseService {

    private final CaisseRepository caisseRepository;

    public List<Caisse> findAll() {
        return caisseRepository.findAll();
    }

    public Optional<Caisse> findById(Long id) {
        return caisseRepository.findById(id);
    }

    public Optional<Caisse> findByCodeCaisse(String codeCaisse) {
        return caisseRepository.findByCodeCaisse(codeCaisse);
    }

    public List<Caisse> findBySite(Site site) {
        return caisseRepository.findBySite(site);
    }

    public List<Caisse> findBySiteId(Long siteId) {
        return caisseRepository.findBySiteIdSite(siteId);
    }

    public List<Caisse> findByStatut(String statut) {
        return caisseRepository.findByStatut(statut);
    }

    public Caisse save(Caisse caisse) {
        return caisseRepository.save(caisse);
    }

    public void deleteById(Long id) {
        caisseRepository.deleteById(id);
    }

    public boolean existsByCodeCaisse(String codeCaisse) {
        return caisseRepository.existsByCodeCaisse(codeCaisse);
    }
}
