package itu.org.gestionstock.repository.vente;

import itu.org.gestionstock.model.client.Client;
import itu.org.gestionstock.model.vente.DevisClient;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface DevisClientRepository extends JpaRepository<DevisClient, Long> {
    Optional<DevisClient> findByNumeroDevis(String numeroDevis);

    List<DevisClient> findByClient(Client client);

    List<DevisClient> findByClientIdClient(Long clientId);

    Page<DevisClient> findByClientIdClient(Long clientId, Pageable pageable);

    List<DevisClient> findByStatut(String statut);

    Page<DevisClient> findByStatut(String statut, Pageable pageable);

    List<DevisClient> findByDateDevisBetween(LocalDate dateDebut, LocalDate dateFin);

    List<DevisClient> findByDateValiditeBefore(LocalDate date);

    boolean existsByNumeroDevis(String numeroDevis);

    @Query("SELECT COUNT(d) FROM DevisClient d WHERE d.numeroDevis LIKE :prefix%")
    long countByNumeroDevisStartingWith(@Param("prefix") String prefix);
}
