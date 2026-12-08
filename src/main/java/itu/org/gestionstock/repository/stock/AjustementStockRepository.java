package itu.org.gestionstock.repository.stock;

import itu.org.gestionstock.model.stock.AjustementStock;
import itu.org.gestionstock.model.stock.Depot;
import itu.org.gestionstock.model.auth.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface AjustementStockRepository extends JpaRepository<AjustementStock, Long> {
    Optional<AjustementStock> findByNumeroAjustement(String numeroAjustement);

    List<AjustementStock> findByStatut(String statut);

    List<AjustementStock> findByTypeAjustement(String typeAjustement);

    List<AjustementStock> findByDepot(Depot depot);

    List<AjustementStock> findByDepotIdDepot(Long depotId);

    List<AjustementStock> findByDemandeur(Utilisateur demandeur);

    List<AjustementStock> findByDemandeurIdUtilisateur(Long demandeurId);

    List<AjustementStock> findByDateDemandeBetween(LocalDate dateDebut, LocalDate dateFin);

    boolean existsByNumeroAjustement(String numeroAjustement);
}
