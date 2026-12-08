package itu.org.gestionstock.repository.stock;

import itu.org.gestionstock.model.stock.Depot;
import itu.org.gestionstock.model.stock.TransfertStock;
import itu.org.gestionstock.model.auth.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface TransfertStockRepository extends JpaRepository<TransfertStock, Long> {
    Optional<TransfertStock> findByNumeroTransfert(String numeroTransfert);

    List<TransfertStock> findByStatut(String statut);

    List<TransfertStock> findByDepotOrigine(Depot depotOrigine);

    List<TransfertStock> findByDepotOrigineIdDepot(Long depotOrigineId);

    List<TransfertStock> findByDepotDestination(Depot depotDestination);

    List<TransfertStock> findByDepotDestinationIdDepot(Long depotDestinationId);

    List<TransfertStock> findByDemandeur(Utilisateur demandeur);

    List<TransfertStock> findByDemandeurIdUtilisateur(Long demandeurId);

    List<TransfertStock> findByDateDemandeBetween(LocalDate dateDebut, LocalDate dateFin);

    boolean existsByNumeroTransfert(String numeroTransfert);
}
