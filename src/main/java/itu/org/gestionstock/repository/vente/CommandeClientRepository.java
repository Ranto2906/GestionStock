package itu.org.gestionstock.repository.vente;

import itu.org.gestionstock.model.client.Client;
import itu.org.gestionstock.model.vente.CommandeClient;
import itu.org.gestionstock.model.auth.Utilisateur;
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
public interface CommandeClientRepository extends JpaRepository<CommandeClient, Long> {
    Optional<CommandeClient> findByNumeroCommande(String numeroCommande);

    List<CommandeClient> findByClient(Client client);

    List<CommandeClient> findByClientIdClient(Long clientId);

    Page<CommandeClient> findByClientIdClient(Long clientId, Pageable pageable);

    List<CommandeClient> findByCommercial(Utilisateur commercial);

    List<CommandeClient> findByCommercialIdUtilisateur(Long commercialId);

    List<CommandeClient> findByStatut(String statut);

    Page<CommandeClient> findByStatut(String statut, Pageable pageable);

    List<CommandeClient> findByStatutIn(List<String> statuts);

    List<CommandeClient> findByDateCommandeBetween(LocalDate dateDebut, LocalDate dateFin);

    boolean existsByNumeroCommande(String numeroCommande);

    @Query("SELECT COUNT(c) FROM CommandeClient c WHERE c.numeroCommande LIKE :prefix%")
    long countByNumeroCommandeStartingWith(@Param("prefix") String prefix);

    long countByStatut(String statut);

    long countByDateLivraisonSouhaiteeBeforeAndStatutIn(LocalDate date, List<String> statuts);
}
