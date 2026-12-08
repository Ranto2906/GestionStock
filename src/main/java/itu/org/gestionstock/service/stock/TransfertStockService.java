package itu.org.gestionstock.service.stock;

import itu.org.gestionstock.model.stock.TransfertStock;
import itu.org.gestionstock.model.stock.Depot;
import itu.org.gestionstock.model.auth.Utilisateur;
import itu.org.gestionstock.repository.stock.TransfertStockRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class TransfertStockService {

    private final TransfertStockRepository transfertStockRepository;

    public List<TransfertStock> findAll() {
        return transfertStockRepository.findAll();
    }

    public Optional<TransfertStock> findById(Long id) {
        return transfertStockRepository.findById(id);
    }

    public Optional<TransfertStock> findByNumero(String numero) {
        return transfertStockRepository.findByNumeroTransfert(numero);
    }

    public List<TransfertStock> findByDepotOrigine(Depot depotOrigine) {
        return transfertStockRepository.findByDepotOrigine(depotOrigine);
    }

    public List<TransfertStock> findByDepotOrigineId(Long depotOrigineId) {
        return transfertStockRepository.findByDepotOrigineIdDepot(depotOrigineId);
    }

    public List<TransfertStock> findByDepotDestination(Depot depotDestination) {
        return transfertStockRepository.findByDepotDestination(depotDestination);
    }

    public List<TransfertStock> findByDepotDestinationId(Long depotDestinationId) {
        return transfertStockRepository.findByDepotDestinationIdDepot(depotDestinationId);
    }

    public List<TransfertStock> findByStatut(String statut) {
        return transfertStockRepository.findByStatut(statut);
    }

    public List<TransfertStock> findByDemandeur(Utilisateur demandeur) {
        return transfertStockRepository.findByDemandeur(demandeur);
    }

    public List<TransfertStock> findByDemandeurId(Long demandeurId) {
        return transfertStockRepository.findByDemandeurIdUtilisateur(demandeurId);
    }

    public List<TransfertStock> findByPeriode(LocalDate dateDebut, LocalDate dateFin) {
        return transfertStockRepository.findByDateDemandeBetween(dateDebut, dateFin);
    }

    public TransfertStock save(TransfertStock transfertStock) {
        return transfertStockRepository.save(transfertStock);
    }

    public void deleteById(Long id) {
        transfertStockRepository.deleteById(id);
    }

    public boolean existsByNumero(String numero) {
        return transfertStockRepository.existsByNumeroTransfert(numero);
    }
}
