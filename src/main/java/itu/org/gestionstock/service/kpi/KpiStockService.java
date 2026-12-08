package itu.org.gestionstock.service.kpi;

import itu.org.gestionstock.model.kpi.KpiStock;
import itu.org.gestionstock.model.stock.Depot;
import itu.org.gestionstock.repository.kpi.KpiStockRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class KpiStockService {

    private final KpiStockRepository kpiStockRepository;

    public List<KpiStock> findAll() {
        return kpiStockRepository.findAll();
    }

    public Optional<KpiStock> findById(Long id) {
        return kpiStockRepository.findById(id);
    }

    public List<KpiStock> findByPeriode(LocalDate periode) {
        return kpiStockRepository.findByPeriode(periode);
    }

    public List<KpiStock> findByDepot(Depot depot) {
        return kpiStockRepository.findByDepot(depot);
    }

    public List<KpiStock> findByDepotId(Long depotId) {
        return kpiStockRepository.findByDepotIdDepot(depotId);
    }

    public List<KpiStock> findByPeriodeBetween(LocalDate dateDebut, LocalDate dateFin) {
        return kpiStockRepository.findByPeriodeBetween(dateDebut, dateFin);
    }

    public KpiStock save(KpiStock kpiStock) {
        return kpiStockRepository.save(kpiStock);
    }

    public void deleteById(Long id) {
        kpiStockRepository.deleteById(id);
    }
}
