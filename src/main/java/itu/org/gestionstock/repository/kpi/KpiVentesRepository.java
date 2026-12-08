package itu.org.gestionstock.repository.kpi;

import itu.org.gestionstock.model.client.Client;
import itu.org.gestionstock.model.kpi.KpiVentes;
import itu.org.gestionstock.model.organisation.Site;
import itu.org.gestionstock.model.auth.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface KpiVentesRepository extends JpaRepository<KpiVentes, Long> {
    List<KpiVentes> findByPeriode(LocalDate periode);

    List<KpiVentes> findByPeriodeBetween(LocalDate dateDebut, LocalDate dateFin);

    List<KpiVentes> findByClient(Client client);

    List<KpiVentes> findByClientIdClient(Long clientId);

    List<KpiVentes> findByCommercial(Utilisateur commercial);

    List<KpiVentes> findByCommercialIdUtilisateur(Long commercialId);

    List<KpiVentes> findBySite(Site site);

    List<KpiVentes> findBySiteIdSite(Long siteId);
}
