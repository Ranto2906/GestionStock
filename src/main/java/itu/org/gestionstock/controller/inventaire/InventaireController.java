package itu.org.gestionstock.controller.inventaire;

import itu.org.gestionstock.model.article.Article;
import itu.org.gestionstock.model.auth.Utilisateur;
import itu.org.gestionstock.model.inventaire.ComptageInventaire;
import itu.org.gestionstock.model.inventaire.PlanInventaire;
import itu.org.gestionstock.model.stock.*;
import itu.org.gestionstock.repository.article.ArticleRepository;
import itu.org.gestionstock.repository.article.FamilleArticleRepository;
import itu.org.gestionstock.repository.auth.UtilisateurRepository;
import itu.org.gestionstock.repository.inventaire.ComptageInventaireRepository;
import itu.org.gestionstock.repository.inventaire.PlanInventaireRepository;
import itu.org.gestionstock.repository.stock.*;
import itu.org.gestionstock.service.auth.AccessFilterService;
import itu.org.gestionstock.service.stock.GestionStockService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Contrôleur pour la gestion de l'inventaire
 * Gère les plans d'inventaire, les comptages et les écarts
 */
@Controller
@RequestMapping("/inventaire")
@RequiredArgsConstructor
@Slf4j
public class InventaireController {

    private final GestionStockService gestionStockService;
    private final AccessFilterService accessFilterService;
    private final ArticleRepository articleRepository;
    private final FamilleArticleRepository familleArticleRepository;
    private final DepotRepository depotRepository;
    private final StockCmupRepository stockCmupRepository;
    private final MouvementStockValoriseRepository mouvementRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final PlanInventaireRepository planInventaireRepository;
    private final ComptageInventaireRepository comptageInventaireRepository;

    // ==================== PLANS D'INVENTAIRE ====================

    /**
     * Liste des plans d'inventaire
     */
    @GetMapping("/plans")
    @PreAuthorize("hasAnyRole('RESP_STOCK', 'RESP_DEPOT', 'ADMIN')")
    public String listePlans(
            @RequestParam(required = false) Long depotId,
            @RequestParam(required = false) String statut,
            @RequestParam(defaultValue = "0") int page,
            Model model) {

        // Dépôts accessibles par l'utilisateur
        List<Depot> depots = accessFilterService.getDepotsAccessibles();
        List<Long> depotIdsAccessibles = accessFilterService.getDepotIdsAccessibles();

        // Récupérer les plans d'inventaire depuis la base de données
        List<PlanInventaire> plansEntities;
        if (depotId != null) {
            // Vérifier l'accès au dépôt
            if (!accessFilterService.canAccessDepot(depotId)) {
                throw new SecurityException("Accès non autorisé à ce dépôt");
            }
            plansEntities = planInventaireRepository.findByDepotIdDepot(depotId);
        } else if (statut != null && !statut.isEmpty()) {
            plansEntities = planInventaireRepository.findByStatut(statut).stream()
                    .filter(p -> p.getDepot() == null || depotIdsAccessibles.contains(p.getDepot().getIdDepot()))
                    .collect(Collectors.toList());
        } else {
            plansEntities = planInventaireRepository.findAll().stream()
                    .filter(p -> p.getDepot() == null || depotIdsAccessibles.contains(p.getDepot().getIdDepot()))
                    .collect(Collectors.toList());
        }

        // Convertir en DTO
        List<PlanInventaireDTO> plans = plansEntities.stream().map(plan -> {
            PlanInventaireDTO dto = new PlanInventaireDTO();
            dto.setId(plan.getIdPlanInventaire());
            dto.setTypeInventaire(plan.getTypeInventaire());
            dto.setDepot(plan.getDepot());
            dto.setStatut(plan.getStatut());
            dto.setDatePrevue(plan.getDateDebutPrevue());
            dto.setDateRealisation(plan.getDateDebutReelle());
            return dto;
        }).collect(Collectors.toList());

        model.addAttribute("plans", plans);
        model.addAttribute("depots", depots);
        model.addAttribute("depotId", depotId);
        model.addAttribute("statut", statut);
        model.addAttribute("pageTitle", "Plans d'Inventaire");
        model.addAttribute("currentPage", "inventaire-plans");

        return "inventaire/plans/list";
    }

    /**
     * Formulaire de nouveau plan d'inventaire
     */
    @GetMapping("/plans/nouveau")
    @PreAuthorize("hasAnyRole('RESP_STOCK', 'RESP_DEPOT', 'ADMIN')")
    public String formulairePlan(Model model) {
        model.addAttribute("planDTO", new PlanInventaireDTO());
        model.addAttribute("depots", accessFilterService.getDepotsAccessibles());
        model.addAttribute("familles", familleArticleRepository.findAll());
        model.addAttribute("utilisateurs", utilisateurRepository.findAll());
        model.addAttribute("articles", articleRepository.findByActifTrue());
        model.addAttribute("pageTitle", "Nouveau Plan d'Inventaire");
        model.addAttribute("currentPage", "inventaire-plans");

        return "inventaire/plans/form";
    }

    /**
     * Créer un nouveau plan d'inventaire
     */
    @PostMapping("/plans")
    @PreAuthorize("hasAnyRole('RESP_STOCK', 'RESP_DEPOT', 'ADMIN')")
    public String creerPlan(
            @ModelAttribute("planDTO") PlanInventaireDTO planDTO,
            @AuthenticationPrincipal UserDetails userDetails,
            RedirectAttributes redirectAttributes) {

        try {
            // Récupérer le dépôt
            Depot depot = depotRepository.findById(planDTO.getDepotId())
                    .orElseThrow(() -> new RuntimeException("Dépôt non trouvé"));

            // Récupérer le responsable si spécifié
            Utilisateur responsable = null;
            if (planDTO.getResponsableId() != null) {
                responsable = utilisateurRepository.findById(planDTO.getResponsableId()).orElse(null);
            }

            // Créer le plan d'inventaire
            PlanInventaire plan = PlanInventaire.builder()
                    .typeInventaire(planDTO.getTypeInventaire())
                    .depot(depot)
                    .responsable(responsable)
                    .dateDebutPrevue(planDTO.getDatePrevue())
                    .statut("PLANIFIE")
                    .annee(planDTO.getDatePrevue() != null ? planDTO.getDatePrevue().getYear()
                            : LocalDate.now().getYear())
                    .mois(planDTO.getDatePrevue() != null ? planDTO.getDatePrevue().getMonthValue()
                            : LocalDate.now().getMonthValue())
                    .build();

            planInventaireRepository.save(plan);

            redirectAttributes.addFlashAttribute("successMessage",
                    "Plan d'inventaire créé avec succès. ID: " + plan.getIdPlanInventaire());

            return "redirect:/inventaire/plans";

        } catch (Exception e) {
            log.error("Erreur lors de la création du plan", e);
            redirectAttributes.addFlashAttribute("errorMessage", "Erreur: " + e.getMessage());
            return "redirect:/inventaire/plans/nouveau";
        }
    }

    /**
     * Détail d'un plan d'inventaire
     */
    @GetMapping("/plans/{id}")
    @PreAuthorize("hasAnyRole('RESP_STOCK', 'RESP_DEPOT', 'ADMIN')")
    public String detailPlan(@PathVariable Long id, Model model) {
        PlanInventaire plan = planInventaireRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Plan d'inventaire non trouvé"));

        PlanInventaireDTO planDTO = new PlanInventaireDTO();
        planDTO.setId(plan.getIdPlanInventaire());
        planDTO.setTypeInventaire(plan.getTypeInventaire());
        planDTO.setDepot(plan.getDepot());
        planDTO.setDepotId(plan.getDepot() != null ? plan.getDepot().getIdDepot() : null);
        planDTO.setStatut(plan.getStatut());
        planDTO.setDatePrevue(plan.getDateDebutPrevue());
        planDTO.setDateRealisation(plan.getDateDebutReelle());
        planDTO.setResponsableId(plan.getResponsable() != null ? plan.getResponsable().getIdUtilisateur() : null);

        // Récupérer les comptages existants pour ce plan
        List<ComptageInventaire> comptages = comptageInventaireRepository.findByPlanIdPlanInventaire(id);
        java.util.Map<Long, ComptageInventaire> comptagesParArticle = comptages.stream()
                .collect(Collectors.toMap(
                        c -> c.getArticle().getIdArticle(),
                        c -> c,
                        (c1, c2) -> c2 // En cas de doublon, prendre le plus récent
                ));

        // Récupérer les articles du dépôt pour le comptage
        List<ComptageItemDTO> items = new ArrayList<>();
        int articlesComptes = 0;
        int ecartsDetectes = 0;

        if (plan.getDepot() != null) {
            List<StockCmup> stocks = stockCmupRepository.findByDepot(plan.getDepot());
            for (StockCmup s : stocks) {
                ComptageItemDTO item = new ComptageItemDTO();
                item.setArticle(s.getArticle());
                item.setStockTheorique(s.getQuantiteTotale());

                // Vérifier si un comptage existe pour cet article
                ComptageInventaire comptage = comptagesParArticle.get(s.getArticle().getIdArticle());
                if (comptage != null) {
                    item.setStockPhysique(comptage.getQuantiteComptee());
                    BigDecimal ecart = comptage.getQuantiteComptee().subtract(comptage.getQuantiteTheorique());
                    item.setEcart(ecart);
                    item.setComptage(comptage);
                    articlesComptes++;
                    if (ecart.compareTo(BigDecimal.ZERO) != 0) {
                        ecartsDetectes++;
                    }
                }
                items.add(item);
            }
        }

        model.addAttribute("plan", planDTO);
        model.addAttribute("items", items);
        model.addAttribute("comptages", comptages);
        model.addAttribute("articlesComptes", articlesComptes);
        model.addAttribute("ecartsDetectes", ecartsDetectes);
        model.addAttribute("pageTitle", "Détail du Plan d'Inventaire");
        model.addAttribute("currentPage", "inventaire-plans");

        return "inventaire/plans/detail";
    }

    /**
     * Formulaire de modification d'un plan d'inventaire
     */
    @GetMapping("/plans/{id}/edit")
    @PreAuthorize("hasAnyRole('RESP_STOCK', 'RESP_DEPOT', 'ADMIN')")
    public String modifierPlanForm(@PathVariable Long id, Model model) {
        PlanInventaire plan = planInventaireRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Plan d'inventaire non trouvé"));

        if (!"PLANIFIE".equals(plan.getStatut())) {
            return "redirect:/inventaire/plans/" + id;
        }

        PlanInventaireDTO planDTO = new PlanInventaireDTO();
        planDTO.setId(plan.getIdPlanInventaire());
        planDTO.setTypeInventaire(plan.getTypeInventaire());
        planDTO.setDepot(plan.getDepot());
        planDTO.setDepotId(plan.getDepot() != null ? plan.getDepot().getIdDepot() : null);
        planDTO.setStatut(plan.getStatut());
        planDTO.setDatePrevue(plan.getDateDebutPrevue());
        planDTO.setResponsableId(plan.getResponsable() != null ? plan.getResponsable().getIdUtilisateur() : null);

        model.addAttribute("planDTO", planDTO);
        model.addAttribute("depots", depotRepository.findAll());
        model.addAttribute("familles", familleArticleRepository.findAll());
        model.addAttribute("utilisateurs", utilisateurRepository.findAll());
        model.addAttribute("articles", articleRepository.findByActifTrue());
        model.addAttribute("pageTitle", "Modifier Plan d'Inventaire");
        model.addAttribute("currentPage", "inventaire-plans");

        return "inventaire/plans/form";
    }

    /**
     * Mettre à jour un plan d'inventaire
     */
    @PostMapping("/plans/{id}")
    @PreAuthorize("hasAnyRole('RESP_STOCK', 'RESP_DEPOT', 'ADMIN')")
    public String modifierPlan(
            @PathVariable Long id,
            @ModelAttribute("planDTO") PlanInventaireDTO planDTO,
            RedirectAttributes redirectAttributes) {

        try {
            PlanInventaire plan = planInventaireRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Plan d'inventaire non trouvé"));

            if (!"PLANIFIE".equals(plan.getStatut())) {
                redirectAttributes.addFlashAttribute("errorMessage", "Ce plan ne peut plus être modifié");
                return "redirect:/inventaire/plans/" + id;
            }

            // Mettre à jour les champs
            if (planDTO.getDepotId() != null) {
                Depot depot = depotRepository.findById(planDTO.getDepotId())
                        .orElseThrow(() -> new RuntimeException("Dépôt non trouvé"));
                plan.setDepot(depot);
            }

            if (planDTO.getResponsableId() != null) {
                Utilisateur responsable = utilisateurRepository.findById(planDTO.getResponsableId()).orElse(null);
                plan.setResponsable(responsable);
            }

            plan.setTypeInventaire(planDTO.getTypeInventaire());
            plan.setDateDebutPrevue(planDTO.getDatePrevue());

            planInventaireRepository.save(plan);

            redirectAttributes.addFlashAttribute("successMessage", "Plan d'inventaire modifié avec succès");
            return "redirect:/inventaire/plans/" + id;

        } catch (Exception e) {
            log.error("Erreur lors de la modification du plan", e);
            redirectAttributes.addFlashAttribute("errorMessage", "Erreur: " + e.getMessage());
            return "redirect:/inventaire/plans/" + id + "/edit";
        }
    }

    /**
     * Démarrer un inventaire
     */
    @GetMapping("/plans/{id}/start")
    @PreAuthorize("hasAnyRole('RESP_STOCK', 'RESP_DEPOT', 'ADMIN')")
    public String demarrerInventaire(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            PlanInventaire plan = planInventaireRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Plan d'inventaire non trouvé"));

            if (!"PLANIFIE".equals(plan.getStatut())) {
                redirectAttributes.addFlashAttribute("errorMessage", "Ce plan ne peut pas être démarré");
                return "redirect:/inventaire/plans";
            }

            plan.setStatut("EN_COURS");
            plan.setDateDebutReelle(LocalDate.now());
            planInventaireRepository.save(plan);

            redirectAttributes.addFlashAttribute("successMessage", "Inventaire démarré avec succès");
            return "redirect:/inventaire/plans/" + id;

        } catch (Exception e) {
            log.error("Erreur lors du démarrage de l'inventaire", e);
            redirectAttributes.addFlashAttribute("errorMessage", "Erreur: " + e.getMessage());
            return "redirect:/inventaire/plans";
        }
    }

    /**
     * Terminer un inventaire
     */
    @GetMapping("/plans/{id}/terminer")
    @PreAuthorize("hasAnyRole('RESP_STOCK', 'RESP_DEPOT', 'ADMIN')")
    public String terminerInventaire(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            PlanInventaire plan = planInventaireRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Plan d'inventaire non trouvé"));

            if (!"EN_COURS".equals(plan.getStatut())) {
                redirectAttributes.addFlashAttribute("errorMessage", "Ce plan ne peut pas être terminé");
                return "redirect:/inventaire/plans";
            }

            plan.setStatut("TERMINE");
            plan.setDateFinReelle(LocalDate.now());
            planInventaireRepository.save(plan);

            redirectAttributes.addFlashAttribute("successMessage", "Inventaire terminé avec succès");
            return "redirect:/inventaire/plans/" + id;

        } catch (Exception e) {
            log.error("Erreur lors de la clôture de l'inventaire", e);
            redirectAttributes.addFlashAttribute("errorMessage", "Erreur: " + e.getMessage());
            return "redirect:/inventaire/plans";
        }
    }

    /**
     * Valider un inventaire
     */
    @GetMapping("/plans/{id}/valider")
    @PreAuthorize("hasAnyRole('RESP_STOCK', 'RESP_DEPOT', 'ADMIN')")
    public String validerInventaire(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            PlanInventaire plan = planInventaireRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Plan d'inventaire non trouvé"));

            if (!"TERMINE".equals(plan.getStatut())) {
                redirectAttributes.addFlashAttribute("errorMessage", "Ce plan doit être terminé avant validation");
                return "redirect:/inventaire/plans";
            }

            plan.setStatut("VALIDE");
            planInventaireRepository.save(plan);

            redirectAttributes.addFlashAttribute("successMessage", "Inventaire validé avec succès");
            return "redirect:/inventaire/plans/" + id;

        } catch (Exception e) {
            log.error("Erreur lors de la validation de l'inventaire", e);
            redirectAttributes.addFlashAttribute("errorMessage", "Erreur: " + e.getMessage());
            return "redirect:/inventaire/plans";
        }
    }

    /**
     * Annuler un plan d'inventaire
     */
    @GetMapping("/plans/{id}/annuler")
    @PreAuthorize("hasAnyRole('RESP_STOCK', 'RESP_DEPOT', 'ADMIN')")
    public String annulerPlan(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            PlanInventaire plan = planInventaireRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Plan d'inventaire non trouvé"));

            if ("VALIDE".equals(plan.getStatut())) {
                redirectAttributes.addFlashAttribute("errorMessage", "Un plan validé ne peut pas être annulé");
                return "redirect:/inventaire/plans";
            }

            plan.setStatut("ANNULE");
            planInventaireRepository.save(plan);

            redirectAttributes.addFlashAttribute("successMessage", "Plan d'inventaire annulé");
            return "redirect:/inventaire/plans";

        } catch (Exception e) {
            log.error("Erreur lors de l'annulation du plan", e);
            redirectAttributes.addFlashAttribute("errorMessage", "Erreur: " + e.getMessage());
            return "redirect:/inventaire/plans";
        }
    }

    // ==================== COMPTAGES ====================

    /**
     * Liste des comptages effectués
     */
    @GetMapping("/comptages")
    @PreAuthorize("hasAnyRole('MAGASINIER', 'RESP_STOCK', 'RESP_DEPOT', 'ADMIN')")
    public String listeComptages(
            @RequestParam(required = false) Long depotId,
            @RequestParam(required = false) Long planId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(defaultValue = "0") int page,
            Model model) {

        List<Depot> depots = depotRepository.findAll();
        List<PlanInventaire> plans = planInventaireRepository.findAll();

        // Récupérer les comptages effectués
        List<ComptageInventaire> comptages;
        if (planId != null) {
            comptages = comptageInventaireRepository.findByPlanIdPlanInventaire(planId);
        } else if (date != null) {
            comptages = comptageInventaireRepository.findByDateComptage(date);
        } else {
            // Récupérer tous les comptages récents (limiter à 100)
            comptages = comptageInventaireRepository.findAll()
                    .stream()
                    .sorted((c1, c2) -> {
                        if (c1.getDateComptage() == null)
                            return 1;
                        if (c2.getDateComptage() == null)
                            return -1;
                        return c2.getDateComptage().compareTo(c1.getDateComptage());
                    })
                    .limit(100)
                    .collect(Collectors.toList());
        }

        // Filtrer par dépôt si spécifié
        if (depotId != null) {
            comptages = comptages.stream()
                    .filter(c -> c.getPlan() != null && c.getPlan().getDepot() != null
                            && c.getPlan().getDepot().getIdDepot().equals(depotId))
                    .collect(Collectors.toList());
        }

        model.addAttribute("comptages", comptages);
        model.addAttribute("depots", depots);
        model.addAttribute("plans", plans);
        model.addAttribute("depotId", depotId);
        model.addAttribute("planId", planId);
        model.addAttribute("date", date);
        model.addAttribute("pageTitle", "Comptages d'Inventaire");
        model.addAttribute("currentPage", "inventaire-comptages");

        return "inventaire/comptages/list";
    }

    /**
     * Nouveau comptage pour un plan d'inventaire
     */
    @GetMapping("/comptages/new")
    @PreAuthorize("hasAnyRole('MAGASINIER', 'RESP_STOCK', 'ADMIN')")
    public String nouveauComptage(
            @RequestParam Long plan,
            Model model) {

        PlanInventaire planInventaire = planInventaireRepository.findById(plan)
                .orElseThrow(() -> new IllegalArgumentException("Plan d'inventaire non trouvé"));

        if (!"EN_COURS".equals(planInventaire.getStatut())) {
            return "redirect:/inventaire/plans/" + plan;
        }

        Depot depot = planInventaire.getDepot();
        List<StockCmup> stocks = stockCmupRepository.findByDepot(depot);

        // Récupérer les comptages existants pour ce plan
        List<ComptageInventaire> comptagesExistants = comptageInventaireRepository.findByPlanIdPlanInventaire(plan);
        java.util.Map<Long, ComptageInventaire> comptagesParArticle = comptagesExistants.stream()
                .collect(Collectors.toMap(
                        c -> c.getArticle().getIdArticle(),
                        c -> c,
                        (c1, c2) -> c2));

        // Créer un DTO de comptage
        ComptageDTO comptage = new ComptageDTO();
        comptage.setPlanId(plan);
        comptage.setDepot(depot);
        comptage.setDateComptage(LocalDate.now());

        List<LigneComptageDTO> lignes = stocks.stream()
                .map(s -> {
                    LigneComptageDTO ligne = new LigneComptageDTO();
                    ligne.setArticle(s.getArticle());
                    ligne.setStockTheorique(s.getQuantiteTotale());

                    // Si un comptage existe déjà, pré-remplir les valeurs
                    ComptageInventaire comptageExistant = comptagesParArticle.get(s.getArticle().getIdArticle());
                    if (comptageExistant != null) {
                        ligne.setQuantiteComptee(comptageExistant.getQuantiteComptee());
                        ligne.setObservation(comptageExistant.getCommentaire());
                        ligne.setEcart(comptageExistant.getQuantiteComptee()
                                .subtract(comptageExistant.getQuantiteTheorique()));
                    }
                    return ligne;
                })
                .collect(Collectors.toList());

        model.addAttribute("comptage", comptage);
        model.addAttribute("lignes", lignes);
        model.addAttribute("plan", planInventaire);
        model.addAttribute("depot", depot);
        model.addAttribute("pageTitle", "Saisie Comptage - " + depot.getNom());
        model.addAttribute("currentPage", "inventaire-comptages");

        return "inventaire/comptages/saisie";
    }

    /**
     * Enregistrer un comptage pour un plan
     */
    @PostMapping("/comptages/new")
    @PreAuthorize("hasAnyRole('MAGASINIER', 'RESP_STOCK', 'ADMIN')")
    public String enregistrerNouveauComptage(
            @RequestParam Long planId,
            @RequestParam(required = false) List<Long> articleIds,
            @RequestParam(required = false) List<BigDecimal> quantitesPhysiques,
            @RequestParam(required = false) List<String> observations,
            @AuthenticationPrincipal UserDetails userDetails,
            RedirectAttributes redirectAttributes) {

        try {
            if (articleIds == null || articleIds.isEmpty()) {
                redirectAttributes.addFlashAttribute("errorMessage", "Aucun article à compter");
                return "redirect:/inventaire/plans/" + planId;
            }

            PlanInventaire planInventaire = planInventaireRepository.findById(planId)
                    .orElseThrow(() -> new RuntimeException("Plan d'inventaire non trouvé"));

            // Récupérer l'utilisateur courant
            Utilisateur compteur = utilisateurRepository.findByUsername(userDetails.getUsername())
                    .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

            // Récupérer les comptages existants pour ce plan
            List<ComptageInventaire> comptagesExistants = comptageInventaireRepository
                    .findByPlanIdPlanInventaire(planId);
            java.util.Map<Long, ComptageInventaire> comptagesParArticle = comptagesExistants.stream()
                    .collect(Collectors.toMap(
                            c -> c.getArticle().getIdArticle(),
                            c -> c,
                            (c1, c2) -> c2));

            Depot depot = planInventaire.getDepot();
            int comptagesEffectues = 0;
            int ecartsDetectes = 0;

            for (int i = 0; i < articleIds.size(); i++) {
                Long articleId = articleIds.get(i);
                BigDecimal quantitePhysique = (quantitesPhysiques != null && i < quantitesPhysiques.size())
                        ? quantitesPhysiques.get(i)
                        : BigDecimal.ZERO;
                String observation = (observations != null && i < observations.size())
                        ? observations.get(i)
                        : null;

                // Récupérer l'article
                Article article = articleRepository.findById(articleId).orElse(null);
                if (article == null) {
                    continue;
                }

                // Récupérer le stock CMUP pour cet article et dépôt
                StockCmup stockCmup = stockCmupRepository
                        .findByArticleIdArticleAndDepotIdDepot(articleId, depot.getIdDepot())
                        .orElse(null);

                BigDecimal quantiteTheorique = (stockCmup != null) ? stockCmup.getQuantiteTotale() : BigDecimal.ZERO;

                // Vérifier si un comptage existe déjà pour cet article
                ComptageInventaire comptage = comptagesParArticle.get(articleId);
                if (comptage != null) {
                    // Mettre à jour le comptage existant
                    comptage.setQuantiteTheorique(quantiteTheorique);
                    comptage.setQuantiteComptee(quantitePhysique);
                    comptage.setCommentaire(observation);
                    comptage.setCompteur(compteur);
                } else {
                    // Créer un nouveau comptage
                    comptage = ComptageInventaire.builder()
                            .plan(planInventaire)
                            .article(article)
                            .quantiteTheorique(quantiteTheorique)
                            .quantiteComptee(quantitePhysique)
                            .commentaire(observation)
                            .compteur(compteur)
                            .build();
                }

                comptageInventaireRepository.save(comptage);
                comptagesEffectues++;

                // Calculer l'écart et créer un ajustement si nécessaire
                BigDecimal ecart = quantitePhysique.subtract(quantiteTheorique);
                if (ecart.compareTo(BigDecimal.ZERO) != 0) {
                    ecartsDetectes++;
                    log.info("Écart détecté pour article {}: stock théorique={}, stock physique={}, écart={}",
                            articleId, quantiteTheorique, quantitePhysique, ecart);

                    // Créer un mouvement d'ajustement pour corriger le stock
                    try {
                        String reference = "INV-" + planId + "-"
                                + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
                        gestionStockService.enregistrerAjustement(
                                articleId,
                                depot.getIdDepot(),
                                quantitePhysique,
                                "Écart inventaire Plan #" + planId,
                                reference,
                                compteur);
                        log.info("Ajustement créé pour article {}: nouvelle quantité={}", articleId, quantitePhysique);
                    } catch (Exception ajustEx) {
                        log.error("Erreur lors de la création de l'ajustement pour article {}", articleId, ajustEx);
                    }
                }
            }

            String message = "Comptage enregistré avec succès pour " + comptagesEffectues + " article(s)";
            if (ecartsDetectes > 0) {
                message += ". " + ecartsDetectes + " écart(s) détecté(s)";
            }
            redirectAttributes.addFlashAttribute("successMessage", message);
            return "redirect:/inventaire/plans/" + planId;

        } catch (Exception e) {
            log.error("Erreur lors de l'enregistrement du comptage", e);
            redirectAttributes.addFlashAttribute("errorMessage", "Erreur: " + e.getMessage());
            return "redirect:/inventaire/comptages/new?plan=" + planId;
        }
    }

    /**
     * Formulaire de saisie des comptages
     */
    @GetMapping("/comptages/saisie")
    @PreAuthorize("hasAnyRole('MAGASINIER', 'RESP_STOCK', 'ADMIN')")
    public String formulaireComptage(
            @RequestParam Long depotId,
            Model model) {

        Depot depot = depotRepository.findById(depotId)
                .orElseThrow(() -> new IllegalArgumentException("Dépôt non trouvé"));

        List<StockCmup> stocks = stockCmupRepository.findByDepot(depot);
        List<ComptageItemDTO> items = stocks.stream()
                .map(s -> {
                    ComptageItemDTO item = new ComptageItemDTO();
                    item.setArticle(s.getArticle());
                    item.setStockTheorique(s.getQuantiteTotale());
                    return item;
                })
                .collect(Collectors.toList());

        model.addAttribute("depot", depot);
        model.addAttribute("items", items);
        model.addAttribute("pageTitle", "Saisie Comptage - " + depot.getNom());
        model.addAttribute("currentPage", "inventaire-comptages");

        return "inventaire/comptages/saisie";
    }

    /**
     * Enregistrer les comptages
     */
    @PostMapping("/comptages")
    @PreAuthorize("hasAnyRole('MAGASINIER', 'RESP_STOCK', 'ADMIN')")
    public String enregistrerComptages(
            @RequestParam Long depotId,
            @RequestParam List<Long> articleIds,
            @RequestParam List<BigDecimal> quantitesPhysiques,
            @AuthenticationPrincipal UserDetails userDetails,
            RedirectAttributes redirectAttributes) {

        try {
            Utilisateur utilisateur = utilisateurRepository.findByUsername(userDetails.getUsername())
                    .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

            Depot depot = depotRepository.findById(depotId)
                    .orElseThrow(() -> new IllegalArgumentException("Dépôt non trouvé"));

            int ecarts = 0;
            for (int i = 0; i < articleIds.size(); i++) {
                Long articleId = articleIds.get(i);
                BigDecimal quantitePhysique = quantitesPhysiques.get(i);

                if (quantitePhysique != null) {
                    Article article = articleRepository.findById(articleId).orElse(null);
                    if (article != null) {
                        StockCmup stock = stockCmupRepository.findByArticleAndDepot(article, depot).orElse(null);
                        if (stock != null) {
                            BigDecimal stockTheorique = stock.getQuantiteTotale();
                            if (quantitePhysique.compareTo(stockTheorique) != 0) {
                                ecarts++;
                                // Créer un ajustement si écart
                                String reference = "CPT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
                                gestionStockService.enregistrerAjustement(
                                        articleId, depotId, quantitePhysique,
                                        "Écart inventaire", reference, utilisateur);
                            }
                        }
                    }
                }
            }

            redirectAttributes.addFlashAttribute("success",
                    "Comptages enregistrés avec succès. " + ecarts + " écart(s) traité(s)");

            return "redirect:/inventaire/comptages?depotId=" + depotId;

        } catch (Exception e) {
            log.error("Erreur lors de l'enregistrement des comptages", e);
            redirectAttributes.addFlashAttribute("error", "Erreur: " + e.getMessage());
            return "redirect:/inventaire/comptages/saisie?depotId=" + depotId;
        }
    }

    // ==================== ÉCARTS D'INVENTAIRE ====================

    /**
     * Liste des écarts d'inventaire
     */
    @GetMapping("/ecarts")
    @PreAuthorize("hasAnyRole('RESP_STOCK', 'RESP_DEPOT', 'DIRECTEUR_FINANCIER', 'ADMIN')")
    public String listeEcarts(
            @RequestParam(required = false) Long depotId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            Model model) {

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "dateMouvement"));

        // Récupérer les mouvements de type ajustement (écarts d'inventaire)
        Page<MouvementStockValorise> ecarts = mouvementRepository.findByOrigineContaining("inventaire", pageable);

        BigDecimal totalEcartsPositifs = BigDecimal.ZERO;
        BigDecimal totalEcartsNegatifs = BigDecimal.ZERO;

        for (MouvementStockValorise mv : ecarts) {
            if ("ENTREE".equals(mv.getSens())) {
                totalEcartsPositifs = totalEcartsPositifs
                        .add(mv.getValeurMouvement() != null ? mv.getValeurMouvement() : BigDecimal.ZERO);
            } else {
                totalEcartsNegatifs = totalEcartsNegatifs
                        .add(mv.getValeurMouvement() != null ? mv.getValeurMouvement() : BigDecimal.ZERO);
            }
        }

        model.addAttribute("ecarts", ecarts);
        model.addAttribute("depots", depotRepository.findAll());
        model.addAttribute("depotId", depotId);
        model.addAttribute("dateDebut", dateDebut);
        model.addAttribute("dateFin", dateFin);
        model.addAttribute("totalEcartsPositifs", totalEcartsPositifs);
        model.addAttribute("totalEcartsNegatifs", totalEcartsNegatifs);
        model.addAttribute("pageTitle", "Écarts d'Inventaire");
        model.addAttribute("currentPage", "inventaire-ecarts");

        return "inventaire/ecarts/list";
    }

    // ==================== API ENDPOINTS ====================

    /**
     * API pour charger les articles pour l'inventaire partiel
     */
    @GetMapping("/api/articles")
    @ResponseBody
    public List<ArticleInventaireDTO> getArticlesPourInventaire(
            @RequestParam Long depotId,
            @RequestParam(required = false) Long familleId) {

        List<Article> articles;
        if (familleId != null) {
            articles = articleRepository.findByFamilleArticleIdFamilleArticle(familleId);
        } else {
            articles = articleRepository.findByActifTrue();
        }

        return articles.stream().map(article -> {
            ArticleInventaireDTO dto = new ArticleInventaireDTO();
            dto.setId(article.getIdArticle());
            dto.setCode(article.getCodeArticle());
            dto.setDesignation(article.getDesignation());
            dto.setFamille(article.getFamilleArticle() != null ? article.getFamilleArticle().getNom() : null);

            // Calculer le stock pour ce dépôt
            BigDecimal stock = stockCmupRepository
                    .findByArticleIdArticleAndDepotIdDepot(article.getIdArticle(), depotId)
                    .map(StockCmup::getQuantiteTotale)
                    .orElse(BigDecimal.ZERO);
            dto.setStock(stock);

            return dto;
        }).collect(Collectors.toList());
    }

    // ==================== CLASSES DTO INTERNES ====================

    @lombok.Data
    public static class ArticleInventaireDTO {
        private Long id;
        private String code;
        private String designation;
        private String famille;
        private BigDecimal stock;
    }

    @lombok.Data
    public static class PlanInventaireDTO {
        private Long id;
        private String reference;
        private String libelle;
        private Depot depot;
        private Long depotId;
        private Long familleId;
        private Long responsableId;
        private List<Long> equipeIds;
        private String typeInventaire;
        private LocalDate datePrevue;
        private LocalDate dateRealisation;
        private String statut;
        private String observations;
        private Boolean bloquerMouvements = false;
        private Boolean doubleComptage = false;
        private Boolean regularisationAuto = false;
        private Integer nbArticles;
        private Integer nbComptages;
        private Integer nbEcarts;
        private Integer tauxProgression;
    }

    @lombok.Data
    public static class ComptageItemDTO {
        private Article article;
        private BigDecimal stockTheorique;
        private BigDecimal stockPhysique;
        private BigDecimal ecart;
        private ComptageInventaire comptage;
    }

    @lombok.Data
    public static class ComptageDTO {
        private Long id;
        private Long planId;
        private String reference;
        private Depot depot;
        private LocalDate dateComptage;
        private String statut;
        private PlanInventaire planInventaire;
    }

    @lombok.Data
    public static class LigneComptageDTO {
        private Long id;
        private Article article;
        private BigDecimal stockTheorique;
        private BigDecimal quantiteComptee;
        private BigDecimal ecart;
        private String observation;
        private String emplacement;
    }
}
