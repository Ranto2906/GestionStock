package itu.org.gestionstock.service.inventaire;

import itu.org.gestionstock.model.inventaire.PlanInventaire;
import itu.org.gestionstock.model.stock.Depot;
import itu.org.gestionstock.repository.inventaire.PlanInventaireRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class PlanInventaireService {

    private final PlanInventaireRepository planInventaireRepository;

    public List<PlanInventaire> findAll() {
        return planInventaireRepository.findAll();
    }

    public Optional<PlanInventaire> findById(Long id) {
        return planInventaireRepository.findById(id);
    }

    public List<PlanInventaire> findByDepot(Depot depot) {
        return planInventaireRepository.findByDepot(depot);
    }

    public List<PlanInventaire> findByDepotId(Long depotId) {
        return planInventaireRepository.findByDepotIdDepot(depotId);
    }

    public List<PlanInventaire> findByStatut(String statut) {
        return planInventaireRepository.findByStatut(statut);
    }

    public List<PlanInventaire> findByTypeInventaire(String typeInventaire) {
        return planInventaireRepository.findByTypeInventaire(typeInventaire);
    }

    public List<PlanInventaire> findByAnnee(Integer annee) {
        return planInventaireRepository.findByAnnee(annee);
    }

    public List<PlanInventaire> findByAnneeAndMois(Integer annee, Integer mois) {
        return planInventaireRepository.findByAnneeAndMois(annee, mois);
    }

    public PlanInventaire save(PlanInventaire planInventaire) {
        return planInventaireRepository.save(planInventaire);
    }

    public void deleteById(Long id) {
        planInventaireRepository.deleteById(id);
    }
}
