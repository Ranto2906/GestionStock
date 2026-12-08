package itu.org.gestionstock.repository.finance;

import itu.org.gestionstock.model.finance.Avoir;
import itu.org.gestionstock.model.client.Client;
import itu.org.gestionstock.model.finance.FactureClient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AvoirRepository extends JpaRepository<Avoir, Long> {
    Optional<Avoir> findByNumeroAvoir(String numeroAvoir);

    List<Avoir> findByStatut(String statut);

    List<Avoir> findByClient(Client client);

    List<Avoir> findByClientIdClient(Long clientId);

    List<Avoir> findByFacture(FactureClient facture);

    List<Avoir> findByFactureIdFactureClient(Long factureId);

    boolean existsByNumeroAvoir(String numeroAvoir);
}
