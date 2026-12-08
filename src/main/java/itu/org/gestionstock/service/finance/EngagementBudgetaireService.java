package itu.org.gestionstock.service.finance;

import itu.org.gestionstock.model.achat.DemandeAchat;
import itu.org.gestionstock.model.auth.Utilisateur;
import itu.org.gestionstock.model.finance.Budget;
import itu.org.gestionstock.model.finance.EngagementBudgetaire;
import itu.org.gestionstock.repository.finance.BudgetRepository;
import itu.org.gestionstock.repository.finance.EngagementBudgetaireRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/**
 * Service de gestion des engagements budgétaires
 * Vérifie la disponibilité des fonds et réserve le budget
 */
@Service
@RequiredArgsConstructor
public class EngagementBudgetaireService {

    private final EngagementBudgetaireRepository engagementRepository;
    private final BudgetRepository budgetRepository;

    /**
     * Vérifie si le budget est disponible pour une DA
     */
    public boolean verifierDisponibiliteBudget(DemandeAchat demandeAchat, BigDecimal montant) {
        Optional<Budget> budgetOpt = budgetRepository.findBudgetActifForDepartement(
            demandeAchat.getDepartement().getIdDepartement(),
            LocalDate.now().getYear());
        
        if (budgetOpt.isEmpty()) {
            return false;
        }
        
        Budget budget = budgetOpt.get();
        return budget.hasFundsAvailable(montant);
    }

    /**
     * Crée une demande d'engagement budgétaire
     */
    @Transactional
    public EngagementBudgetaire creerEngagement(
            DemandeAchat demandeAchat,
            BigDecimal montant,
            Utilisateur demandeur) throws IllegalStateException {
        
        // Vérifier qu'il n'y a pas déjà un engagement actif pour cette DA
        if (engagementRepository.existsByDemandeAchatIdDemandeAchatAndStatutIn(
                demandeAchat.getIdDemandeAchat(), 
                Arrays.asList("EN_ATTENTE", "VALIDE"))) {
            throw new IllegalStateException("Un engagement existe déjà pour cette demande d'achat");
        }
        
        // Trouver le budget approprié
        Budget budget = budgetRepository.findBudgetActifForDepartement(
            demandeAchat.getDepartement().getIdDepartement(),
            LocalDate.now().getYear())
            .orElseThrow(() -> new IllegalStateException(
                "Aucun budget actif trouvé pour ce département"));
        
        // Vérifier la disponibilité
        if (!budget.hasFundsAvailable(montant)) {
            throw new IllegalStateException("Budget insuffisant. Disponible: " + 
                budget.calculateMontantDisponible() + ", Demandé: " + montant);
        }
        
        String numeroEngagement = generateNumeroEngagement();
        
        EngagementBudgetaire engagement = EngagementBudgetaire.builder()
            .numeroEngagement(numeroEngagement)
            .montantEngage(montant)
            .statut("EN_ATTENTE")
            .dateEngagement(LocalDate.now())
            .budget(budget)
            .demandeAchat(demandeAchat)
            .demandeur(demandeur)
            .build();
        
        return engagementRepository.save(engagement);
    }

    /**
     * Valide un engagement budgétaire (par la Finance)
     */
    @Transactional
    public EngagementBudgetaire validerEngagement(
            Long engagementId,
            Utilisateur validateurFinance,
            String commentaire) {
        
        EngagementBudgetaire engagement = engagementRepository.findById(engagementId)
            .orElseThrow(() -> new IllegalArgumentException("Engagement non trouvé"));
        
        if (!"EN_ATTENTE".equals(engagement.getStatut())) {
            throw new IllegalStateException("L'engagement n'est pas en attente de validation");
        }
        
        // Vérifier à nouveau la disponibilité
        Budget budget = engagement.getBudget();
        if (!budget.hasFundsAvailable(engagement.getMontantEngage())) {
            throw new IllegalStateException("Budget insuffisant au moment de la validation");
        }
        
        // Mettre à jour le budget (réserver les fonds)
        budget.setMontantEngage(budget.getMontantEngage().add(engagement.getMontantEngage()));
        budgetRepository.save(budget);
        
        // Valider l'engagement
        engagement.setStatut("VALIDE");
        engagement.setDateValidation(LocalDate.now());
        engagement.setValidateurFinance(validateurFinance);
        engagement.setCommentaire(commentaire);
        
        return engagementRepository.save(engagement);
    }

    /**
     * Rejette un engagement budgétaire
     */
    @Transactional
    public EngagementBudgetaire rejeterEngagement(
            Long engagementId,
            Utilisateur validateurFinance,
            String motifRejet) {
        
        EngagementBudgetaire engagement = engagementRepository.findById(engagementId)
            .orElseThrow(() -> new IllegalArgumentException("Engagement non trouvé"));
        
        if (!"EN_ATTENTE".equals(engagement.getStatut())) {
            throw new IllegalStateException("L'engagement n'est pas en attente de validation");
        }
        
        engagement.setStatut("REJETE");
        engagement.setMotifRejet(motifRejet);
        engagement.setValidateurFinance(validateurFinance);
        
        return engagementRepository.save(engagement);
    }

    /**
     * Consomme partiellement ou totalement un engagement (lors de la facturation)
     */
    @Transactional
    public EngagementBudgetaire consommerEngagement(Long engagementId, BigDecimal montant) {
        EngagementBudgetaire engagement = engagementRepository.findById(engagementId)
            .orElseThrow(() -> new IllegalArgumentException("Engagement non trouvé"));
        
        if (!"VALIDE".equals(engagement.getStatut())) {
            throw new IllegalStateException("L'engagement n'est pas validé");
        }
        
        if (!engagement.canConsume(montant)) {
            throw new IllegalStateException("Montant restant insuffisant sur l'engagement");
        }
        
        // Mettre à jour l'engagement
        engagement.setMontantConsomme(
            engagement.getMontantConsomme().add(montant));
        
        // Mettre à jour le budget
        Budget budget = engagement.getBudget();
        budget.setMontantEngage(budget.getMontantEngage().subtract(montant));
        budget.setMontantConsomme(budget.getMontantConsomme().add(montant));
        budgetRepository.save(budget);
        
        // Clôturer si entièrement consommé
        if (engagement.calculateMontantRestant().compareTo(BigDecimal.ZERO) == 0) {
            engagement.setStatut("CLOTURE");
            engagement.setDateCloture(LocalDate.now());
        }
        
        return engagementRepository.save(engagement);
    }

    /**
     * Annule un engagement
     */
    @Transactional
    public EngagementBudgetaire annulerEngagement(Long engagementId, String motif) {
        EngagementBudgetaire engagement = engagementRepository.findById(engagementId)
            .orElseThrow(() -> new IllegalArgumentException("Engagement non trouvé"));
        
        if ("CLOTURE".equals(engagement.getStatut())) {
            throw new IllegalStateException("Impossible d'annuler un engagement clôturé");
        }
        
        // Libérer le budget si engagement était validé
        if ("VALIDE".equals(engagement.getStatut())) {
            Budget budget = engagement.getBudget();
            BigDecimal montantALiberer = engagement.getMontantEngage()
                .subtract(engagement.getMontantConsomme());
            budget.setMontantEngage(budget.getMontantEngage().subtract(montantALiberer));
            budgetRepository.save(budget);
        }
        
        engagement.setStatut("ANNULE");
        engagement.setCommentaire(motif);
        
        return engagementRepository.save(engagement);
    }

    /**
     * Récupère les engagements en attente de validation
     */
    public List<EngagementBudgetaire> getEngagementsEnAttente() {
        return engagementRepository.findEngagementsEnAttente();
    }

    /**
     * Récupère l'engagement d'une DA
     */
    public Optional<EngagementBudgetaire> getEngagementPourDA(Long demandeAchatId) {
        List<EngagementBudgetaire> engagements = engagementRepository
            .findByDemandeAchatIdDemandeAchat(demandeAchatId);
        return engagements.stream()
            .filter(e -> Arrays.asList("EN_ATTENTE", "VALIDE").contains(e.getStatut()))
            .findFirst();
    }

    /**
     * Génère un numéro d'engagement unique
     */
    private String generateNumeroEngagement() {
        return "ENG-" + LocalDate.now().getYear() + "-" + System.currentTimeMillis();
    }

    public Optional<EngagementBudgetaire> findById(Long id) {
        return engagementRepository.findById(id);
    }

    public Optional<EngagementBudgetaire> findByNumero(String numero) {
        return engagementRepository.findByNumeroEngagement(numero);
    }
}
