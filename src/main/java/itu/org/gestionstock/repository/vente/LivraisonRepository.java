package itu.org.gestionstock.repository.vente;

import itu.org.gestionstock.model.client.Client;
import itu.org.gestionstock.model.vente.CommandeClient;
import itu.org.gestionstock.model.stock.Depot;
import itu.org.gestionstock.model.vente.Livraison;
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
public interface LivraisonRepository extends JpaRepository<Livraison, Long> {
    Optional<Livraison> findByNumeroLivraison(String numeroLivraison);

    Page<Livraison> findByStatut(String statut, Pageable pageable);

    @Query("SELECT l FROM Livraison l WHERE l.statut = :statut")
    List<Livraison> findAllByStatut(@Param("statut") String statut);

    List<Livraison> findByClient(Client client);

    List<Livraison> findByClientIdClient(Long clientId);

    List<Livraison> findByCommande(CommandeClient commande);

    List<Livraison> findByCommandeIdCommandeClient(Long commandeId);

    Page<Livraison> findByCommandeIdCommandeClient(Long commandeId, Pageable pageable);

    List<Livraison> findByDepot(Depot depot);

    List<Livraison> findByDepotIdDepot(Long depotId);

    List<Livraison> findByDateLivraisonBetween(LocalDate dateDebut, LocalDate dateFin);

    boolean existsByNumeroLivraison(String numeroLivraison);

    @Query("SELECT COUNT(l) FROM Livraison l WHERE l.numeroLivraison LIKE :prefix%")
    long countByNumeroLivraisonStartingWith(@Param("prefix") String prefix);

    long countByStatut(String statut);

    @Query("SELECT COUNT(l) FROM Livraison l WHERE l.statut = 'LIVREE' AND l.dateLivraison >= :debut AND l.dateLivraison <= :fin")
    long countLivraisonsByPeriode(@Param("debut") LocalDate debut, @Param("fin") LocalDate fin);
}
