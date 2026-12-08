package itu.org.gestionstock.controller.finance;

import itu.org.gestionstock.model.finance.EngagementBudgetaire;
import itu.org.gestionstock.model.finance.Budget;
import itu.org.gestionstock.repository.finance.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.*;

/**
 * Contrôleur MVC pour la gestion des Engagements Budgétaires
 * Gère les vues Thymeleaf pour la validation Finance
 */
@Controller
@RequestMapping("/engagements")
@RequiredArgsConstructor
public class EngagementBudgetaireViewController {

        private final EngagementBudgetaireRepository engagementRepository;
        private final BudgetRepository budgetRepository;

        /**
         * Liste des engagements budgétaires
         */
        @GetMapping
        @PreAuthorize("hasAnyRole('COMPTABLE', 'DIRECTEUR_FINANCIER', 'ADMIN')")
        public String list(@RequestParam(required = false) String statut,
                        @RequestParam(required = false) Long budgetId,
                        Model model) {

                List<EngagementBudgetaire> engagements = engagementRepository.findAll();

                // Filtrer par statut si spécifié
                if (statut != null && !statut.isEmpty()) {
                        engagements = engagements.stream()
                                        .filter(e -> statut.equals(e.getStatut()))
                                        .toList();
                }

                // Filtrer par budget si spécifié
                if (budgetId != null) {
                        engagements = engagements.stream()
                                        .filter(e -> e.getBudget() != null
                                                        && e.getBudget().getIdBudget().equals(budgetId))
                                        .toList();
                }

                // Calculer les KPIs
                Map<String, Object> stats = new HashMap<>();

                long enAttente = engagements.stream()
                                .filter(e -> "EN_ATTENTE_VALIDATION".equals(e.getStatut()))
                                .count();
                long valides = engagements.stream()
                                .filter(e -> "VALIDE".equals(e.getStatut()))
                                .count();

                BigDecimal montantEngage = engagements.stream()
                                .filter(e -> "VALIDE".equals(e.getStatut()) || "CONSOMME".equals(e.getStatut()))
                                .map(EngagementBudgetaire::getMontantEngage)
                                .filter(Objects::nonNull)
                                .reduce(BigDecimal.ZERO, BigDecimal::add);

                // Calculer le budget disponible total
                BigDecimal budgetDisponible = budgetRepository.findAll().stream()
                                .map(Budget::getMontantDisponible)
                                .filter(Objects::nonNull)
                                .reduce(BigDecimal.ZERO, BigDecimal::add);

                stats.put("enAttente", enAttente);
                stats.put("valides", valides);
                stats.put("montantEngage", montantEngage);
                stats.put("budgetDisponible", budgetDisponible);

                model.addAttribute("engagements", engagements);
                model.addAttribute("stats", stats);
                model.addAttribute("budgets", budgetRepository.findAll());

                return "engagements/list";
        }

        /**
         * Détail d'un engagement
         */
        @GetMapping("/{id}")
        @PreAuthorize("hasAnyRole('COMPTABLE', 'DIRECTEUR_FINANCIER', 'ADMIN')")
        public String detail(@PathVariable Long id, Model model) {
                EngagementBudgetaire engagement = engagementRepository.findById(id)
                                .orElseThrow(() -> new RuntimeException("Engagement non trouvé"));

                model.addAttribute("engagement", engagement);
                return "engagements/detail";
        }
}
