package itu.org.gestionstock.service.inventaire;

import itu.org.gestionstock.model.inventaire.ComptageInventaire;
import itu.org.gestionstock.model.inventaire.DetailPlanInventaire;
import itu.org.gestionstock.model.inventaire.PlanInventaire;
import itu.org.gestionstock.model.auth.Utilisateur;
import itu.org.gestionstock.repository.inventaire.ComptageInventaireRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class ComptageInventaireService {

    private final ComptageInventaireRepository comptageInventaireRepository;

    public List<ComptageInventaire> findAll() {
        return comptageInventaireRepository.findAll();
    }

    public Optional<ComptageInventaire> findById(Long id) {
        return comptageInventaireRepository.findById(id);
    }

    public List<ComptageInventaire> findByPlan(PlanInventaire plan) {
        return comptageInventaireRepository.findByPlan(plan);
    }

    public List<ComptageInventaire> findByPlanId(Long planId) {
        return comptageInventaireRepository.findByPlanIdPlanInventaire(planId);
    }

    public List<ComptageInventaire> findByDetailPlan(DetailPlanInventaire detailPlan) {
        return comptageInventaireRepository.findByDetailPlan(detailPlan);
    }

    public List<ComptageInventaire> findByDetailPlanId(Long detailPlanId) {
        return comptageInventaireRepository.findByDetailPlanIdDetailPlanInventaire(detailPlanId);
    }

    public List<ComptageInventaire> findByCompteur(Utilisateur compteur) {
        return comptageInventaireRepository.findByCompteur(compteur);
    }

    public List<ComptageInventaire> findByCompteurId(Long compteurId) {
        return comptageInventaireRepository.findByCompteurIdUtilisateur(compteurId);
    }

    public List<ComptageInventaire> findByPeriode(LocalDate dateDebut, LocalDate dateFin) {
        return comptageInventaireRepository.findByDateComptageBetween(dateDebut, dateFin);
    }

    public ComptageInventaire save(ComptageInventaire comptageInventaire) {
        return comptageInventaireRepository.save(comptageInventaire);
    }

    public void deleteById(Long id) {
        comptageInventaireRepository.deleteById(id);
    }
}
