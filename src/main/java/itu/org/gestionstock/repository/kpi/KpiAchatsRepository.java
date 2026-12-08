package itu.org.gestionstock.repository.kpi;

import itu.org.gestionstock.model.fournisseur.Fournisseur;
import itu.org.gestionstock.model.kpi.KpiAchats;
import itu.org.gestionstock.model.organisation.Site;
import itu.org.gestionstock.model.auth.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface KpiAchatsRepository extends JpaRepository<KpiAchats, Long> {
    List<KpiAchats> findByPeriode(LocalDate periode);

    List<KpiAchats> findByPeriodeBetween(LocalDate dateDebut, LocalDate dateFin);

    List<KpiAchats> findByAcheteur(Utilisateur acheteur);

    List<KpiAchats> findByAcheteurIdUtilisateur(Long acheteurId);

    List<KpiAchats> findByFournisseur(Fournisseur fournisseur);

    List<KpiAchats> findByFournisseurIdFournisseur(Long fournisseurId);

    List<KpiAchats> findBySite(Site site);

    List<KpiAchats> findBySiteIdSite(Long siteId);
}
