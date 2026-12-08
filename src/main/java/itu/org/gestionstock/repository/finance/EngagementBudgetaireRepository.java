package itu.org.gestionstock.repository.finance;

import itu.org.gestionstock.model.finance.EngagementBudgetaire;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface EngagementBudgetaireRepository extends JpaRepository<EngagementBudgetaire, Long> {
    
    Optional<EngagementBudgetaire> findByNumeroEngagement(String numeroEngagement);
    
    List<EngagementBudgetaire> findByStatut(String statut);
    
    List<EngagementBudgetaire> findByDemandeAchatIdDemandeAchat(Long demandeAchatId);
    
    List<EngagementBudgetaire> findByBudgetIdBudget(Long budgetId);
    
    @Query("SELECT e FROM EngagementBudgetaire e WHERE e.statut = 'EN_ATTENTE' " +
           "ORDER BY e.dateEngagement ASC")
    List<EngagementBudgetaire> findEngagementsEnAttente();
    
    @Query("SELECT SUM(e.montantEngage) FROM EngagementBudgetaire e " +
           "WHERE e.budget.idBudget = :budgetId AND e.statut IN ('EN_ATTENTE', 'VALIDE')")
    BigDecimal sumEngagementsActifsByBudget(@Param("budgetId") Long budgetId);
    
    @Query("SELECT e FROM EngagementBudgetaire e WHERE e.validateurFinance.idUtilisateur = :userId " +
           "AND e.statut = 'VALIDE'")
    List<EngagementBudgetaire> findEngagementsValidesPar(@Param("userId") Long userId);
    
    boolean existsByDemandeAchatIdDemandeAchatAndStatutIn(Long demandeAchatId, List<String> statuts);
}
