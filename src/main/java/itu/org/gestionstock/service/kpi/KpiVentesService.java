package itu.org.gestionstock.service.kpi;

import itu.org.gestionstock.model.kpi.KpiVentes;
import itu.org.gestionstock.model.client.Client;
import itu.org.gestionstock.model.organisation.Site;
import itu.org.gestionstock.repository.kpi.KpiVentesRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class KpiVentesService {

    private final KpiVentesRepository kpiVentesRepository;

    public List<KpiVentes> findAll() {
        return kpiVentesRepository.findAll();
    }

    public Optional<KpiVentes> findById(Long id) {
        return kpiVentesRepository.findById(id);
    }

    public List<KpiVentes> findByPeriode(LocalDate periode) {
        return kpiVentesRepository.findByPeriode(periode);
    }

    public List<KpiVentes> findByClient(Client client) {
        return kpiVentesRepository.findByClient(client);
    }

    public List<KpiVentes> findByClientId(Long clientId) {
        return kpiVentesRepository.findByClientIdClient(clientId);
    }

    public List<KpiVentes> findBySite(Site site) {
        return kpiVentesRepository.findBySite(site);
    }

    public List<KpiVentes> findBySiteId(Long siteId) {
        return kpiVentesRepository.findBySiteIdSite(siteId);
    }

    public List<KpiVentes> findByPeriodeBetween(LocalDate dateDebut, LocalDate dateFin) {
        return kpiVentesRepository.findByPeriodeBetween(dateDebut, dateFin);
    }

    public KpiVentes save(KpiVentes kpiVentes) {
        return kpiVentesRepository.save(kpiVentes);
    }

    public void deleteById(Long id) {
        kpiVentesRepository.deleteById(id);
    }
}
