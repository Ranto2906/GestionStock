package itu.org.gestionstock.service.kpi;

import itu.org.gestionstock.model.kpi.KpiAchats;
import itu.org.gestionstock.model.fournisseur.Fournisseur;
import itu.org.gestionstock.model.organisation.Site;
import itu.org.gestionstock.repository.kpi.KpiAchatsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class KpiAchatsService {

    private final KpiAchatsRepository kpiAchatsRepository;

    public List<KpiAchats> findAll() {
        return kpiAchatsRepository.findAll();
    }

    public Optional<KpiAchats> findById(Long id) {
        return kpiAchatsRepository.findById(id);
    }

    public List<KpiAchats> findByPeriode(LocalDate periode) {
        return kpiAchatsRepository.findByPeriode(periode);
    }

    public List<KpiAchats> findByFournisseur(Fournisseur fournisseur) {
        return kpiAchatsRepository.findByFournisseur(fournisseur);
    }

    public List<KpiAchats> findByFournisseurId(Long fournisseurId) {
        return kpiAchatsRepository.findByFournisseurIdFournisseur(fournisseurId);
    }

    public List<KpiAchats> findBySite(Site site) {
        return kpiAchatsRepository.findBySite(site);
    }

    public List<KpiAchats> findBySiteId(Long siteId) {
        return kpiAchatsRepository.findBySiteIdSite(siteId);
    }

    public List<KpiAchats> findByPeriodeBetween(LocalDate dateDebut, LocalDate dateFin) {
        return kpiAchatsRepository.findByPeriodeBetween(dateDebut, dateFin);
    }

    public KpiAchats save(KpiAchats kpiAchats) {
        return kpiAchatsRepository.save(kpiAchats);
    }

    public void deleteById(Long id) {
        kpiAchatsRepository.deleteById(id);
    }
}
