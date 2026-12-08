package itu.org.gestionstock.repository.finance;

import itu.org.gestionstock.model.finance.Caisse;
import itu.org.gestionstock.model.finance.FactureClient;
import itu.org.gestionstock.model.finance.PaiementClient;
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
public interface PaiementClientRepository extends JpaRepository<PaiementClient, Long> {
    Optional<PaiementClient> findByNumeroPaiement(String numeroPaiement);

    List<PaiementClient> findByStatut(String statut);

    List<PaiementClient> findByFactureClient(FactureClient factureClient);

    List<PaiementClient> findByFactureClientIdFactureClient(Long factureClientId);

    List<PaiementClient> findByCaisse(Caisse caisse);

    List<PaiementClient> findByCaisseIdCaisse(Long caisseId);

    List<PaiementClient> findByModePaiement(String modePaiement);

    List<PaiementClient> findByDatePaiementBetween(LocalDate dateDebut, LocalDate dateFin);

    Page<PaiementClient> findByDatePaiementBetween(LocalDate dateDebut, LocalDate dateFin, Pageable pageable);

    @Query("SELECT p FROM PaiementClient p WHERE p.factureClient.client.idClient = :clientId")
    Page<PaiementClient> findByClientIdClient(@Param("clientId") Long clientId, Pageable pageable);

    List<PaiementClient> findByDatePaiement(LocalDate date);

    boolean existsByNumeroPaiement(String numeroPaiement);

    @Query("SELECT COUNT(p) FROM PaiementClient p WHERE p.numeroPaiement LIKE :prefix%")
    long countByNumeroPaiementStartingWith(@Param("prefix") String prefix);

    @Query("SELECT COALESCE(SUM(p.montant), 0) FROM PaiementClient p WHERE p.statut <> :statut")
    BigDecimal sumMontantByStatutNot(@Param("statut") String statut);

    @Query("SELECT COALESCE(SUM(p.montant), 0) FROM PaiementClient p WHERE p.modePaiement = :mode")
    BigDecimal sumMontantByModePaiement(@Param("mode") String mode);

    @Query("SELECT COALESCE(SUM(p.montant), 0) FROM PaiementClient p WHERE p.modePaiement = :mode AND p.datePaiement BETWEEN :dateDebut AND :dateFin")
    BigDecimal sumMontantByModePaiementAndPeriode(@Param("mode") String mode, @Param("dateDebut") LocalDate dateDebut,
            @Param("dateFin") LocalDate dateFin);

    @Query("SELECT COALESCE(SUM(p.montant), 0) FROM PaiementClient p WHERE p.factureClient.client.idClient = :clientId AND p.statut <> 'ANNULE'")
    BigDecimal sumMontantByClientId(@Param("clientId") Long clientId);

    @Query("SELECT p FROM PaiementClient p WHERE p.factureClient.client.idClient = :clientId")
    List<PaiementClient> findAllByClientIdClient(@Param("clientId") Long clientId);
}
