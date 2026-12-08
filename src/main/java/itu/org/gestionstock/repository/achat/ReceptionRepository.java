package itu.org.gestionstock.repository.achat;

import itu.org.gestionstock.model.achat.BonCommande;
import itu.org.gestionstock.model.stock.Depot;
import itu.org.gestionstock.model.fournisseur.Fournisseur;
import itu.org.gestionstock.model.achat.Reception;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface ReceptionRepository extends JpaRepository<Reception, Long> {
    Optional<Reception> findByNumeroReception(String numeroReception);

    List<Reception> findByStatut(String statut);

    List<Reception> findByBonCommande(BonCommande bonCommande);

    List<Reception> findByBonCommandeIdBonCommande(Long bonCommandeId);

    List<Reception> findByFournisseur(Fournisseur fournisseur);

    List<Reception> findByFournisseurIdFournisseur(Long fournisseurId);

    List<Reception> findByDepot(Depot depot);

    List<Reception> findByDepotIdDepot(Long depotId);

    List<Reception> findByDateReceptionBetween(LocalDate dateDebut, LocalDate dateFin);

    boolean existsByNumeroReception(String numeroReception);
}
