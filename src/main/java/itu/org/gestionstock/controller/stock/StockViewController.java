package itu.org.gestionstock.controller.stock;

import itu.org.gestionstock.dto.stock.*;
import itu.org.gestionstock.model.article.Article;
import itu.org.gestionstock.model.auth.Utilisateur;
import itu.org.gestionstock.model.stock.*;
import itu.org.gestionstock.model.stock.enums.MethodeValorisation;
import itu.org.gestionstock.model.stock.enums.TypeMouvement;
import itu.org.gestionstock.repository.article.ArticleRepository;
import itu.org.gestionstock.repository.auth.UtilisateurRepository;
import itu.org.gestionstock.repository.stock.*;
import itu.org.gestionstock.service.auth.AccessFilterService;
import itu.org.gestionstock.service.stock.GestionStockService;
import itu.org.gestionstock.service.stock.ValorisationStockService;
import jakarta.validation.Valid;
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
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Contrôleur pour la gestion avancée des stocks avec valorisation
 */
@Controller
@RequestMapping("/stocks")
@RequiredArgsConstructor
@Slf4j
public class StockViewController {

    private final GestionStockService gestionStockService;
    private final ValorisationStockService valorisationService;
    private final AccessFilterService accessFilterService;
    private final ArticleRepository articleRepository;
    private final DepotRepository depotRepository;
    private final EmplacementRepository emplacementRepository;
    private final StockFifoRepository stockFifoRepository;
    private final StockCmupRepository stockCmupRepository;
    private final MouvementStockValoriseRepository mouvementRepository;
    private final UtilisateurRepository utilisateurRepository;

    // ==================== TABLEAU DE BORD STOCK ====================

    /**
     * Tableau de bord principal du stock
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('MAGASINIER', 'RESP_STOCK', 'RESP_DEPOT', 'DIRECTEUR_FINANCIER', 'ADMIN')")
    public String dashboard(Model model) {
        // Valeur totale du stock
        BigDecimal valeurTotale = gestionStockService.getValeurStockGlobale();

        // Articles en rupture et sous seuil
        List<StockCmup> articlesEnRupture = stockCmupRepository.findEnRupture();
        List<StockCmup> articlesSousSeuilReappro = stockCmupRepository.findSousSeuilReappro();

        // Dépôts accessibles par l'utilisateur
        List<Depot> depots = accessFilterService.getDepotsAccessibles();

        // Derniers mouvements
        Pageable pageable = PageRequest.of(0, 10, Sort.by(Sort.Direction.DESC, "dateMouvement"));
        Page<MouvementStockValorise> derniersMouvements = mouvementRepository.findAll(pageable);

        // Lots proches de l'expiration (30 jours)
        List<StockFifo> lotsProchesExpiration = depots.stream()
                .flatMap(depot -> valorisationService.getLotsProchesExpiration(depot, 30).stream())
                .collect(Collectors.toList());

        model.addAttribute("valeurTotale", valeurTotale);
        model.addAttribute("articlesEnRupture", articlesEnRupture);
        model.addAttribute("articlesSousSeuilReappro", articlesSousSeuilReappro);
        model.addAttribute("depots", depots);
        model.addAttribute("derniersMouvements", derniersMouvements.getContent());
        model.addAttribute("lotsProchesExpiration", lotsProchesExpiration);
        model.addAttribute("pageTitle", "Gestion des Stocks");
        model.addAttribute("pageSubtitle", "Tableau de bord et valorisation");
        model.addAttribute("currentPage", "stocks-dashboard");

        return "stocks/dashboard";
    }

    // ==================== CONSULTATION DU STOCK ====================

    /**
     * Liste des articles avec leur état de stock
     */
    @GetMapping("/articles")
    @PreAuthorize("hasAnyRole('MAGASINIER', 'RESP_STOCK', 'RESP_DEPOT', 'DIRECTEUR_FINANCIER', 'ADMIN')")
    public String listeArticles(
            @RequestParam(required = false) Long depotId,
            @RequestParam(required = false) String recherche,
            @RequestParam(required = false) Boolean enRupture,
            @RequestParam(required = false) Boolean sousSeuilReappro,
            @RequestParam(defaultValue = "0") int page,
            Model model) {

        List<Article> articles = articleRepository.findByActifTrue();

        // Filtrer si recherche
        if (recherche != null && !recherche.isEmpty()) {
            String rechercheLC = recherche.toLowerCase();
            articles = articles.stream()
                    .filter(a -> a.getCodeArticle().toLowerCase().contains(rechercheLC) ||
                            a.getDesignation().toLowerCase().contains(rechercheLC))
                    .collect(Collectors.toList());
        }

        // Générer les StockItemDTO pour chaque article
        List<StockItemDTO> stockItems = articles.stream()
                .map(article -> {
                    List<StockCmup> stockCmupList = stockCmupRepository.findByArticle(article);
                    StockCmup stockCmup = stockCmupList.isEmpty() ? null : stockCmupList.get(0);

                    BigDecimal quantiteDisponible = BigDecimal.ZERO;
                    BigDecimal cmup = BigDecimal.ZERO;
                    BigDecimal valeurStock = BigDecimal.ZERO;

                    if (stockCmup != null) {
                        quantiteDisponible = stockCmup.getQuantiteTotale() != null ? stockCmup.getQuantiteTotale()
                                : BigDecimal.ZERO;
                        cmup = stockCmup.getCmupActuel() != null ? stockCmup.getCmupActuel() : BigDecimal.ZERO;
                        valeurStock = quantiteDisponible.multiply(cmup);
                    }

                    BigDecimal seuilReappro = article.getSeuilReappro() != null
                            ? article.getSeuilReappro()
                            : BigDecimal.ZERO;

                    return StockItemDTO.builder()
                            .article(article)
                            .quantiteDisponible(quantiteDisponible)
                            .quantiteReservee(BigDecimal.ZERO)
                            .cmup(cmup)
                            .valeurStock(valeurStock)
                            .methodeValorisation(article.getFamilleArticle() != null
                                    ? article.getFamilleArticle().getMethodeValorisation()
                                    : "CMUP")
                            .enRupture(quantiteDisponible.compareTo(BigDecimal.ZERO) <= 0)
                            .sousSeuilReappro(quantiteDisponible.compareTo(seuilReappro) <= 0)
                            .build();
                })
                .collect(Collectors.toList());

        // Filtrer par état si demandé
        if (enRupture != null && enRupture) {
            stockItems = stockItems.stream()
                    .filter(StockItemDTO::getEnRupture)
                    .collect(Collectors.toList());
        }
        if (sousSeuilReappro != null && sousSeuilReappro) {
            stockItems = stockItems.stream()
                    .filter(StockItemDTO::getSousSeuilReappro)
                    .collect(Collectors.toList());
        }

        // Calculer la valeur totale
        BigDecimal valeurTotale = stockItems.stream()
                .map(StockItemDTO::getValeurStock)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Dépôts accessibles par l'utilisateur
        List<Depot> depots = accessFilterService.getDepotsAccessibles();

        model.addAttribute("articles", articles);
        model.addAttribute("stockItems", stockItems);
        model.addAttribute("valeurTotale", valeurTotale);
        model.addAttribute("depots", depots);
        model.addAttribute("depotSelectionne", depotId);
        model.addAttribute("recherche", recherche);
        model.addAttribute("pageTitle", "État des Stocks");
        model.addAttribute("currentPage", "stocks-articles");

        return "stocks/liste-articles";
    }

    /**
     * Détail du stock d'un article
     */
    @GetMapping("/articles/{articleId}")
    @PreAuthorize("hasAnyRole('MAGASINIER', 'RESP_STOCK', 'RESP_DEPOT', 'DIRECTEUR_FINANCIER', 'ADMIN')")
    public String detailArticle(
            @PathVariable Long articleId,
            @RequestParam(required = false) Long depotId,
            Model model) {

        // Vérifier l'accès au dépôt si spécifié
        if (depotId != null && !accessFilterService.canAccessDepot(depotId)) {
            throw new SecurityException("Accès non autorisé à ce dépôt");
        }

        EtatStockDTO etatStock = gestionStockService.getEtatStock(articleId, depotId);
        List<Depot> depots = accessFilterService.getDepotsAccessibles();

        model.addAttribute("etatStock", etatStock);
        model.addAttribute("depots", depots);
        model.addAttribute("depotSelectionne", depotId);
        model.addAttribute("methodesValorisation", MethodeValorisation.values());
        model.addAttribute("pageTitle", "Détail Stock - " + etatStock.getCodeArticle());

        return "stocks/detail-article";
    }

    // ==================== VALORISATION ====================

    /**
     * Page de valorisation du stock
     */
    @GetMapping("/valorisation")
    @PreAuthorize("hasAnyRole('RESP_STOCK', 'RESP_DEPOT', 'DIRECTEUR_FINANCIER', 'COMPTABLE', 'ADMIN')")
    public String valorisation(
            @RequestParam(required = false) Long depotId,
            @RequestParam(required = false) MethodeValorisation methode,
            Model model) {

        // Dépôts accessibles par l'utilisateur
        List<Depot> depots = accessFilterService.getDepotsAccessibles();

        // Vérifier l'accès au dépôt si spécifié
        if (depotId != null && !accessFilterService.canAccessDepot(depotId)) {
            throw new SecurityException("Accès non autorisé à ce dépôt");
        }
        final Depot depot = depotId != null ? depotRepository.findById(depotId).orElse(null) : null;

        // Récupérer les articles avec leur valorisation
        List<Article> articles = articleRepository.findByActifTrue();
        List<ValorisationDTO> valorisations = articles.stream()
                .filter(a -> depot == null || stockCmupRepository.findByArticleAndDepot(a, depot).isPresent())
                .map(a -> {
                    if (depot != null) {
                        return valorisationService.calculerValorisationComplete(a, depot);
                    } else {
                        // Valorisation globale tous dépôts - avec calcul FIFO/LIFO
                        BigDecimal quantite = stockCmupRepository.sumQuantiteTotaleByArticle(a);
                        BigDecimal valeur = stockCmupRepository.sumValeurTotaleByArticle(a);
                        BigDecimal cmup = stockCmupRepository.calculateCmupGlobal(a);

                        // Calculer les valeurs FIFO/LIFO pour tous les dépôts
                        BigDecimal valeurFifo = BigDecimal.ZERO;
                        BigDecimal valeurLifo = BigDecimal.ZERO;
                        BigDecimal coutFifo = BigDecimal.ZERO;
                        BigDecimal coutLifo = BigDecimal.ZERO;

                        List<Depot> depotsAvecStock = depots.stream()
                                .filter(d -> stockCmupRepository.findByArticleAndDepot(a, d).isPresent())
                                .collect(Collectors.toList());

                        for (Depot d : depotsAvecStock) {
                            valeurFifo = valeurFifo.add(valorisationService.calculerValeurStockFifo(a, d));
                            valeurLifo = valeurLifo.add(valorisationService.calculerValeurStockLifo(a, d));
                            // Prendre le coût du premier dépôt trouvé (approximation)
                            if (coutFifo.compareTo(BigDecimal.ZERO) == 0) {
                                coutFifo = valorisationService.calculerCoutFifo(a, d);
                            }
                            if (coutLifo.compareTo(BigDecimal.ZERO) == 0) {
                                coutLifo = valorisationService.calculerCoutLifo(a, d);
                            }
                        }

                        return ValorisationDTO.builder()
                                .articleId(a.getIdArticle())
                                .codeArticle(a.getCodeArticle())
                                .designationArticle(a.getDesignation())
                                .uniteStock(a.getUniteStock())
                                .quantiteTotale(quantite)
                                .coutFifo(coutFifo)
                                .coutLifo(coutLifo)
                                .coutCmup(cmup)
                                .valeurFifo(valeurFifo)
                                .valeurLifo(valeurLifo)
                                .valeurCmup(valeur)
                                .coutEffectif(cmup)
                                .valeurEffective(valeur)
                                .methodeValorisation(valorisationService.getMethodeValorisation(a))
                                .build();
                    }
                })
                .filter(v -> v.getQuantiteTotale() != null && v.getQuantiteTotale().compareTo(BigDecimal.ZERO) > 0)
                .collect(Collectors.toList());

        // Calcul des totaux
        BigDecimal valeurTotaleFifo = valorisations.stream()
                .filter(v -> v.getValeurFifo() != null)
                .map(ValorisationDTO::getValeurFifo)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal valeurTotaleLifo = valorisations.stream()
                .filter(v -> v.getValeurLifo() != null)
                .map(ValorisationDTO::getValeurLifo)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal valeurTotaleCmup = valorisations.stream()
                .filter(v -> v.getValeurCmup() != null)
                .map(ValorisationDTO::getValeurCmup)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        model.addAttribute("valorisations", valorisations);
        model.addAttribute("depots", depots);
        model.addAttribute("depotSelectionne", depotId);
        model.addAttribute("methodeSelectionnee", methode);
        model.addAttribute("methodesValorisation", MethodeValorisation.values());
        model.addAttribute("valeurTotaleFifo", valeurTotaleFifo);
        model.addAttribute("valeurTotaleLifo", valeurTotaleLifo);
        model.addAttribute("valeurTotaleCmup", valeurTotaleCmup);
        model.addAttribute("pageTitle", "Valorisation du Stock");
        model.addAttribute("pageSubtitle", "Comparaison FIFO / LIFO / CMUP");
        model.addAttribute("currentPage", "stocks-valorisation");

        return "stocks/valorisation";
    }

    // ==================== ENTRÉES DE STOCK ====================

    /**
     * Formulaire d'entrée de stock
     */
    @GetMapping("/entree")
    @PreAuthorize("hasAnyRole('MAGASINIER', 'RESP_STOCK', 'ADMIN')")
    public String formulaireEntree(Model model) {
        model.addAttribute("entreeDTO", new EntreeStockDTO());
        model.addAttribute("articles", articleRepository.findByActifTrue());
        model.addAttribute("depots", accessFilterService.getDepotsAccessibles());
        model.addAttribute("emplacements", emplacementRepository.findByActifTrue());
        model.addAttribute("typesMouvement", getTypesEntree());
        model.addAttribute("pageTitle", "Nouvelle Entrée de Stock");

        return "stocks/form-entree";
    }

    /**
     * Traitement de l'entrée de stock
     */
    @PostMapping("/entree")
    @PreAuthorize("hasAnyRole('MAGASINIER', 'RESP_STOCK', 'ADMIN')")
    public String enregistrerEntree(
            @Valid @ModelAttribute("entreeDTO") EntreeStockDTO dto,
            BindingResult result,
            @AuthenticationPrincipal UserDetails userDetails,
            RedirectAttributes redirectAttributes,
            Model model) {

        if (result.hasErrors()) {
            model.addAttribute("articles", articleRepository.findByActifTrue());
            model.addAttribute("depots", accessFilterService.getDepotsAccessibles());
            model.addAttribute("emplacements", emplacementRepository.findByActifTrue());
            model.addAttribute("typesMouvement", getTypesEntree());
            return "stocks/form-entree";
        }

        try {
            Utilisateur utilisateur = utilisateurRepository.findByUsername(userDetails.getUsername())
                    .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

            MouvementStockValorise mouvement = gestionStockService.enregistrerEntree(dto, utilisateur);

            redirectAttributes.addFlashAttribute("success",
                    "Entrée enregistrée avec succès. N° " + mouvement.getNumeroMouvement() +
                            " - Nouveau CMUP: " + mouvement.getCmupApres() + " MGA");

            return "redirect:/stocks/mouvements/" + mouvement.getIdMouvementValorise();

        } catch (Exception e) {
            log.error("Erreur lors de l'entrée de stock", e);
            redirectAttributes.addFlashAttribute("error", "Erreur: " + e.getMessage());
            return "redirect:/stocks/entree";
        }
    }

    // ==================== SORTIES DE STOCK ====================

    /**
     * Formulaire de sortie de stock
     */
    @GetMapping("/sortie")
    @PreAuthorize("hasAnyRole('MAGASINIER', 'RESP_STOCK', 'ADMIN')")
    public String formulaireSortie(Model model) {
        model.addAttribute("sortieDTO", new SortieStockDTO());
        model.addAttribute("articles", articleRepository.findByActifTrue());
        model.addAttribute("depots", accessFilterService.getDepotsAccessibles());
        model.addAttribute("typesMouvement", getTypesSortie());
        model.addAttribute("pageTitle", "Nouvelle Sortie de Stock");

        return "stocks/form-sortie";
    }

    /**
     * Traitement de la sortie de stock
     */
    @PostMapping("/sortie")
    @PreAuthorize("hasAnyRole('MAGASINIER', 'RESP_STOCK', 'ADMIN')")
    public String enregistrerSortie(
            @Valid @ModelAttribute("sortieDTO") SortieStockDTO dto,
            BindingResult result,
            @AuthenticationPrincipal UserDetails userDetails,
            RedirectAttributes redirectAttributes,
            Model model) {

        if (result.hasErrors()) {
            model.addAttribute("articles", articleRepository.findByActifTrue());
            model.addAttribute("depots", accessFilterService.getDepotsAccessibles());
            model.addAttribute("typesMouvement", getTypesSortie());
            return "stocks/form-sortie";
        }

        try {
            Utilisateur utilisateur = utilisateurRepository.findByUsername(userDetails.getUsername())
                    .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

            MouvementStockValorise mouvement = gestionStockService.enregistrerSortie(dto, utilisateur);

            redirectAttributes.addFlashAttribute("success",
                    "Sortie enregistrée avec succès. N° " + mouvement.getNumeroMouvement() +
                            " - Valeur: " + mouvement.getValeurMouvement() + " MGA");

            return "redirect:/stocks/mouvements/" + mouvement.getIdMouvementValorise();

        } catch (Exception e) {
            log.error("Erreur lors de la sortie de stock", e);
            redirectAttributes.addFlashAttribute("error", "Erreur: " + e.getMessage());
            return "redirect:/stocks/sortie";
        }
    }

    // ==================== HISTORIQUE DES MOUVEMENTS ====================

    /**
     * Liste des mouvements avec filtres
     */
    @GetMapping("/mouvements")
    @PreAuthorize("hasAnyRole('MAGASINIER', 'RESP_STOCK', 'RESP_DEPOT', 'DIRECTEUR_FINANCIER', 'ADMIN')")
    public String listeMouvements(
            @RequestParam(required = false) Long articleId,
            @RequestParam(required = false) Long depotId,
            @RequestParam(required = false) TypeMouvement typeMouvement,
            @RequestParam(required = false) String sens,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            Model model) {

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "dateMouvement"));

        LocalDateTime dateDebutDT = dateDebut != null ? dateDebut.atStartOfDay() : null;
        LocalDateTime dateFinDT = dateFin != null ? dateFin.atTime(LocalTime.MAX) : null;

        Page<MouvementStockValorise> mouvements = gestionStockService.searchMouvements(
                articleId, depotId, typeMouvement, sens, dateDebutDT, dateFinDT, pageable);

        // Calculer les totaux entrées/sorties
        BigDecimal totalEntrees = BigDecimal.ZERO;
        BigDecimal totalSorties = BigDecimal.ZERO;
        for (MouvementStockValorise m : mouvements.getContent()) {
            if ("E".equals(m.getSens())) {
                totalEntrees = totalEntrees
                        .add(m.getValeurMouvement() != null ? m.getValeurMouvement() : BigDecimal.ZERO);
            } else if ("S".equals(m.getSens())) {
                totalSorties = totalSorties
                        .add(m.getValeurMouvement() != null ? m.getValeurMouvement() : BigDecimal.ZERO);
            }
        }

        model.addAttribute("mouvements", mouvements);
        model.addAttribute("totalEntrees", totalEntrees);
        model.addAttribute("totalSorties", totalSorties);
        model.addAttribute("articles", articleRepository.findByActifTrue());
        model.addAttribute("depots", accessFilterService.getDepotsAccessibles());
        model.addAttribute("typesMouvement", TypeMouvement.values());
        model.addAttribute("articleId", articleId);
        model.addAttribute("depotId", depotId);
        model.addAttribute("typeMouvement", typeMouvement);
        model.addAttribute("sens", sens);
        model.addAttribute("dateDebut", dateDebut);
        model.addAttribute("dateFin", dateFin);
        model.addAttribute("pageTitle", "Historique des Mouvements");
        model.addAttribute("currentPage", "stocks-mouvements");

        return "stocks/mouvements";
    }

    /**
     * Détail d'un mouvement
     */
    @GetMapping("/mouvements/{id}")
    @PreAuthorize("hasAnyRole('MAGASINIER', 'RESP_STOCK', 'RESP_DEPOT', 'DIRECTEUR_FINANCIER', 'ADMIN')")
    public String detailMouvement(@PathVariable Long id, Model model) {
        MouvementStockValorise mouvement = mouvementRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Mouvement non trouvé"));

        model.addAttribute("mouvement", mouvement);
        model.addAttribute("pageTitle", "Mouvement " + mouvement.getNumeroMouvement());
        model.addAttribute("currentPage", "stocks-mouvements");

        return "stocks/detail-mouvement";
    }

    // ==================== LOTS ET TRAÇABILITÉ ====================

    /**
     * Liste des lots avec leur état
     */
    @GetMapping("/lots")
    @PreAuthorize("hasAnyRole('MAGASINIER', 'RESP_STOCK', 'RESP_DEPOT', 'ADMIN')")
    public String listeLots(
            @RequestParam(required = false) Long depotId,
            @RequestParam(required = false) Boolean expiresUniquement,
            @RequestParam(required = false) Boolean prochesExpiration,
            Model model) {

        // Dépôts accessibles par l'utilisateur
        List<Depot> depots = accessFilterService.getDepotsAccessibles();
        List<StockFifo> lots;

        // Vérifier l'accès au dépôt si spécifié
        if (depotId != null && !accessFilterService.canAccessDepot(depotId)) {
            throw new SecurityException("Accès non autorisé à ce dépôt");
        }

        if (depotId != null) {
            Depot depot = depotRepository.findById(depotId)
                    .orElseThrow(() -> new IllegalArgumentException("Dépôt non trouvé"));

            if (Boolean.TRUE.equals(expiresUniquement)) {
                lots = stockFifoRepository.findLotsExpires(depot, LocalDate.now());
            } else if (Boolean.TRUE.equals(prochesExpiration)) {
                lots = valorisationService.getLotsProchesExpiration(depot, 30);
            } else {
                lots = stockFifoRepository.findByDepotOrderByDateEntreeAsc(depot).stream()
                        .filter(l -> !l.getEstEpuise())
                        .collect(Collectors.toList());
            }
        } else {
            lots = stockFifoRepository.findAll().stream()
                    .filter(l -> !l.getEstEpuise())
                    .collect(Collectors.toList());
        }

        model.addAttribute("lots", lots);
        model.addAttribute("depots", depots);
        model.addAttribute("depotSelectionne", depotId);
        model.addAttribute("pageTitle", "Gestion des Lots");
        model.addAttribute("currentPage", "stocks-lots");

        return "stocks/lots";
    }

    // ==================== CLÔTURE ====================

    /**
     * Page de clôture mensuelle
     */
    @GetMapping("/cloture")
    @PreAuthorize("hasAnyRole('RESP_STOCK', 'RESP_DEPOT', 'DIRECTEUR_FINANCIER', 'ADMIN')")
    public String pageCloture(Model model) {
        // Dépôts accessibles par l'utilisateur
        List<Depot> depots = accessFilterService.getDepotsAccessibles();

        model.addAttribute("depots", depots);
        model.addAttribute("pageTitle", "Clôture Mensuelle");
        model.addAttribute("currentPage", "stocks-cloture");

        return "stocks/cloture";
    }

    /**
     * Exécution de la clôture
     */
    @PostMapping("/cloture")
    @PreAuthorize("hasAnyRole('RESP_STOCK', 'RESP_DEPOT', 'DIRECTEUR_FINANCIER', 'ADMIN')")
    public String executerCloture(
            @RequestParam Long depotId,
            @RequestParam String periode,
            RedirectAttributes redirectAttributes) {

        // Vérifier l'accès au dépôt
        if (!accessFilterService.canAccessDepot(depotId)) {
            redirectAttributes.addFlashAttribute("error", "Accès non autorisé à ce dépôt");
            return "redirect:/stocks/cloture";
        }

        try {
            Depot depot = depotRepository.findById(depotId)
                    .orElseThrow(() -> new IllegalArgumentException("Dépôt non trouvé"));

            valorisationService.cloturerPeriode(periode, depot);

            redirectAttributes.addFlashAttribute("success",
                    "Clôture de la période " + periode + " effectuée pour le dépôt " + depot.getNom());

        } catch (Exception e) {
            log.error("Erreur lors de la clôture", e);
            redirectAttributes.addFlashAttribute("error", "Erreur: " + e.getMessage());
        }

        return "redirect:/stocks/cloture";
    }

    // ==================== MÉTHODES UTILITAIRES ====================

    private List<TypeMouvement> getTypesEntree() {
        return Arrays.stream(TypeMouvement.values())
                .filter(TypeMouvement::isEntree)
                .collect(Collectors.toList());
    }

    private List<TypeMouvement> getTypesSortie() {
        return Arrays.stream(TypeMouvement.values())
                .filter(TypeMouvement::isSortie)
                .collect(Collectors.toList());
    }

    /**
     * API pour récupérer les emplacements d'un dépôt
     */
    @GetMapping("/api/emplacements")
    @ResponseBody
    public List<Emplacement> getEmplacementsByDepot(@RequestParam Long depotId) {
        return emplacementRepository.findByDepotIdDepot(depotId).stream()
                .filter(Emplacement::getActif)
                .collect(Collectors.toList());
    }

    /**
     * API pour récupérer le stock disponible
     */
    @GetMapping("/api/stock-disponible")
    @ResponseBody
    public BigDecimal getStockDisponible(@RequestParam Long articleId, @RequestParam Long depotId) {
        Article article = articleRepository.findById(articleId).orElse(null);
        Depot depot = depotRepository.findById(depotId).orElse(null);

        if (article == null || depot == null) {
            return BigDecimal.ZERO;
        }

        BigDecimal quantite = stockFifoRepository.sumQuantiteDisponible(article, depot);
        return quantite != null ? quantite : BigDecimal.ZERO;
    }

    /**
     * API pour récupérer le CMUP actuel
     */
    @GetMapping("/api/cmup")
    @ResponseBody
    public BigDecimal getCmupActuel(@RequestParam Long articleId, @RequestParam Long depotId) {
        Article article = articleRepository.findById(articleId).orElse(null);
        Depot depot = depotRepository.findById(depotId).orElse(null);

        if (article == null || depot == null) {
            return BigDecimal.ZERO;
        }

        return valorisationService.calculerCoutCmup(article, depot);
    }
}
