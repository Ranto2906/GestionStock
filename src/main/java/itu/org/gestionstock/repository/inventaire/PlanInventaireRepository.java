package itu.org.gestionstock.repository.inventaire;

import itu.org.gestionstock.model.stock.Depot;
import itu.org.gestionstock.model.inventaire.PlanInventaire;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PlanInventaireRepository extends JpaRepository<PlanInventaire, Long> {
    List<PlanInventaire> findByDepot(Depot depot);

    List<PlanInventaire> findByDepotIdDepot(Long depotId);

    List<PlanInventaire> findByStatut(String statut);

    List<PlanInventaire> findByTypeInventaire(String typeInventaire);

    List<PlanInventaire> findByAnneeAndMois(Integer annee, Integer mois);

    List<PlanInventaire> findByAnnee(Integer annee);
}
