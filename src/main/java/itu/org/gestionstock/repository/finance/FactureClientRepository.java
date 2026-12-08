package itu.org.gestionstock.repository.finance;

import itu.org.gestionstock.model.client.Client;
import itu.org.gestionstock.model.vente.CommandeClient;
import itu.org.gestionstock.model.finance.FactureClient;
import itu.org.gestionstock.model.vente.Livraison;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface FactureClientRepository extends JpaRepository<FactureClient, Long> {
    Optional<FactureClient> findByNumeroFacture(String numeroFacture);

    List<FactureClient> findByStatut(String statut);

    Page<FactureClient> findByStatut(String statut, Pageable pageable);

    List<FactureClient> findByStatutIn(List<String> statuts);

    Page<FactureClient> findByStatutIn(List<String> statuts, Pageable pageable);

    List<FactureClient> findByClient(Client client);

    List<FactureClient> findByClientIdClient(Long clientId);

    Page<FactureClient> findByClientIdClient(Long clientId, Pageable pageable);

    List<FactureClient> findByClientIdClientAndStatutIn(Long clientId, List<String> statuts);

    List<FactureClient> findByCommande(CommandeClient commande);

    List<FactureClient> findByCommandeIdCommandeClient(Long commandeId);

    List<FactureClient> findByLivraison(Livraison livraison);

    List<FactureClient> findByDateFactureBetween(LocalDate dateDebut, LocalDate dateFin);

    List<FactureClient> findByDateEcheanceBefore(LocalDate date);

    boolean existsByNumeroFacture(String numeroFacture);

    @Query("SELECT COUNT(f) FROM FactureClient f WHERE f.numeroFacture LIKE :prefix%")
    long countByNumeroFactureStartingWith(@Param("prefix") String prefix);

    @Query("SELECT COALESCE(SUM(f.montantTtc), 0) FROM FactureClient f WHERE f.statut <> :statut")
    BigDecimal sumMontantTtcByStatutNot(@Param("statut") String statut);
}
