package itu.org.gestionstock.repository.client;

import itu.org.gestionstock.model.client.Client;
import itu.org.gestionstock.model.client.TypeClient;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ClientRepository extends JpaRepository<Client, Long> {
    Optional<Client> findByCodeClient(String codeClient);

    List<Client> findByActifTrue();

    Page<Client> findByActif(Boolean actif, Pageable pageable);

    List<Client> findByTypeClient(TypeClient typeClient);

    List<Client> findByTypeClientIdTypeClient(Long typeClientId);

    Page<Client> findByTypeClientIdTypeClient(Long typeClientId, Pageable pageable);

    List<Client> findByRaisonSocialeContainingIgnoreCase(String raisonSociale);

    List<Client> findByRaisonSocialeContainingIgnoreCaseOrCodeClientContainingIgnoreCase(String raisonSociale,
            String codeClient);

    Page<Client> findByRaisonSocialeContainingIgnoreCaseOrCodeClientContainingIgnoreCase(String raisonSociale,
            String codeClient, Pageable pageable);

    boolean existsByCodeClient(String codeClient);

    @Query("SELECT COUNT(c) FROM Client c WHERE c.codeClient LIKE :prefix%")
    long countByCodeClientStartingWith(@Param("prefix") String prefix);
}
