package itu.org.gestionstock.service.stock;

import itu.org.gestionstock.model.stock.AjustementStock;
import itu.org.gestionstock.model.stock.Depot;
import itu.org.gestionstock.model.auth.Utilisateur;
import itu.org.gestionstock.repository.stock.AjustementStockRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class AjustementStockService {

    private final AjustementStockRepository ajustementStockRepository;

    public List<AjustementStock> findAll() {
        return ajustementStockRepository.findAll();
    }

    public Optional<AjustementStock> findById(Long id) {
        return ajustementStockRepository.findById(id);
    }

    public Optional<AjustementStock> findByNumeroAjustement(String numeroAjustement) {
        return ajustementStockRepository.findByNumeroAjustement(numeroAjustement);
    }

    public List<AjustementStock> findByDepot(Depot depot) {
        return ajustementStockRepository.findByDepot(depot);
    }

    public List<AjustementStock> findByDepotId(Long depotId) {
        return ajustementStockRepository.findByDepotIdDepot(depotId);
    }

    public List<AjustementStock> findByStatut(String statut) {
        return ajustementStockRepository.findByStatut(statut);
    }

    public List<AjustementStock> findByTypeAjustement(String typeAjustement) {
        return ajustementStockRepository.findByTypeAjustement(typeAjustement);
    }

    public List<AjustementStock> findByDemandeur(Utilisateur demandeur) {
        return ajustementStockRepository.findByDemandeur(demandeur);
    }

    public List<AjustementStock> findByDemandeurId(Long demandeurId) {
        return ajustementStockRepository.findByDemandeurIdUtilisateur(demandeurId);
    }

    public List<AjustementStock> findByPeriode(LocalDate dateDebut, LocalDate dateFin) {
        return ajustementStockRepository.findByDateDemandeBetween(dateDebut, dateFin);
    }

    public AjustementStock save(AjustementStock ajustementStock) {
        return ajustementStockRepository.save(ajustementStock);
    }

    public void deleteById(Long id) {
        ajustementStockRepository.deleteById(id);
    }

    public boolean existsByNumeroAjustement(String numeroAjustement) {
        return ajustementStockRepository.existsByNumeroAjustement(numeroAjustement);
    }
}
