package itu.org.gestionstock.repository.kpi;

import itu.org.gestionstock.model.stock.Depot;
import itu.org.gestionstock.model.kpi.KpiStock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface KpiStockRepository extends JpaRepository<KpiStock, Long> {
    List<KpiStock> findByDepot(Depot depot);

    List<KpiStock> findByDepotIdDepot(Long depotId);

    List<KpiStock> findByPeriode(LocalDate periode);

    List<KpiStock> findByPeriodeBetween(LocalDate dateDebut, LocalDate dateFin);
}
