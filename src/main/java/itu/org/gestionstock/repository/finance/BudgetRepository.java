package itu.org.gestionstock.repository.finance;

import itu.org.gestionstock.model.finance.Budget;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface BudgetRepository extends JpaRepository<Budget, Long> {
    
    Optional<Budget> findByCodeBudgetAndAnneeAndMois(String codeBudget, Integer annee, Integer mois);
    
    List<Budget> findByAnnee(Integer annee);
    
    List<Budget> findByDepartementIdDepartement(Long departementId);
    
    List<Budget> findByEntiteLegaleIdEntiteLegale(Long entiteLegaleId);
    
    List<Budget> findByStatut(String statut);
    
    @Query("SELECT b FROM Budget b WHERE b.departement.idDepartement = :deptId " +
           "AND b.annee = :annee AND b.statut = 'ACTIF'")
    Optional<Budget> findBudgetActifForDepartement(
        @Param("deptId") Long departementId, 
        @Param("annee") Integer annee);
    
    @Query("SELECT b FROM Budget b WHERE (b.montantAlloue - b.montantConsomme - b.montantEngage) >= :montant " +
           "AND b.departement.idDepartement = :deptId AND b.annee = :annee AND b.statut = 'ACTIF'")
    List<Budget> findBudgetsAvecFondsDisponibles(
        @Param("deptId") Long departementId, 
        @Param("annee") Integer annee,
        @Param("montant") BigDecimal montant);
    
    @Query("SELECT SUM(b.montantAlloue) FROM Budget b WHERE b.annee = :annee AND b.statut = 'ACTIF'")
    BigDecimal sumMontantAlloueByAnnee(@Param("annee") Integer annee);
    
    @Query("SELECT SUM(b.montantConsomme) FROM Budget b WHERE b.annee = :annee AND b.statut = 'ACTIF'")
    BigDecimal sumMontantConsommeByAnnee(@Param("annee") Integer annee);
}
