package itu.org.gestionstock.repository.stock;

import itu.org.gestionstock.model.stock.ControleMouvementRetrodate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ControleMouvementRetrodateRepository extends JpaRepository<ControleMouvementRetrodate, Long> {

    /**
     * Trouver les demandes en attente
     */
    List<ControleMouvementRetrodate> findByStatutOrderByCreatedAtDesc(String statut);

    /**
     * Trouver les demandes par période
     */
    List<ControleMouvementRetrodate> findByMoisConcerneAndAnneeConcernee(Integer mois, Integer annee);

    /**
     * Trouver les demandes d'un utilisateur
     */
    List<ControleMouvementRetrodate> findByDemandeurIdUtilisateurOrderByCreatedAtDesc(Long demandeurId);

    /**
     * Vérifier si un mouvement a une demande de contrôle
     */
    boolean existsByMouvementStockIdMouvementStock(Long mouvementId);

    /**
     * Demandes en attente pour une période clôturée
     */
    @Query("SELECT c FROM ControleMouvementRetrodate c WHERE c.periodeCloturee = true " +
            "AND c.statut = 'EN_ATTENTE' ORDER BY c.createdAt DESC")
    List<ControleMouvementRetrodate> findDemandesPeriodeCloturee();

    /**
     * Compter les demandes en attente
     */
    Long countByStatut(String statut);

    /**
     * Trouver les demandes récentes
     */
    @Query("SELECT c FROM ControleMouvementRetrodate c WHERE c.dateMouvementDemandee >= :dateDebut " +
            "ORDER BY c.createdAt DESC")
    List<ControleMouvementRetrodate> findDemandesRecentes(@Param("dateDebut") LocalDate dateDebut);
}
