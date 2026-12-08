package itu.org.gestionstock.service.stock;

import itu.org.gestionstock.dto.stock.RapportValorisationDTO;
import itu.org.gestionstock.dto.stock.RapportValorisationDTO.DetailArticleValorisationDTO;
import itu.org.gestionstock.dto.stock.RapportValorisationDTO.VariationCoutDTO;
import itu.org.gestionstock.dto.stock.RapportInventaireValorisationDTO;
import itu.org.gestionstock.model.stock.EcartValorisation;
import itu.org.gestionstock.model.stock.Depot;
import itu.org.gestionstock.model.stock.StockCmup;
import itu.org.gestionstock.model.stock.StockFifo;
import itu.org.gestionstock.model.article.Article;
import itu.org.gestionstock.model.auth.Utilisateur;
import itu.org.gestionstock.repository.stock.EcartValorisationRepository;
import itu.org.gestionstock.repository.stock.StockCmupRepository;
import itu.org.gestionstock.repository.stock.StockFifoRepository;
import itu.org.gestionstock.repository.stock.DepotRepository;
import itu.org.gestionstock.repository.stock.MouvementStockValoriseRepository;
import itu.org.gestionstock.repository.inventaire.ComptageInventaireRepository;
import itu.org.gestionstock.repository.inventaire.PlanInventaireRepository;
import itu.org.gestionstock.model.inventaire.ComptageInventaire;
import itu.org.gestionstock.model.inventaire.PlanInventaire;
import itu.org.gestionstock.model.stock.MouvementStockValorise;
import itu.org.gestionstock.model.stock.enums.MethodeValorisation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Service de génération des rapports de valorisation
 * - Variation de coût
 * - Inventaire vs valorisation
 * - Écarts de marge
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@Slf4j
public class RapportValorisationService {

    private final EcartValorisationRepository ecartValorisationRepository;
    private final StockCmupRepository stockCmupRepository;
    private final StockFifoRepository stockFifoRepository;
    private final DepotRepository depotRepository;
    private final ValorisationStockService valorisationStockService;
    private final ComptageInventaireRepository comptageInventaireRepository;
    private final PlanInventaireRepository planInventaireRepository;
    private final MouvementStockValoriseRepository mouvementStockValoriseRepository;

    // Seuil pour considérer un écart comme significatif (5%)
    private static final BigDecimal SEUIL_ECART_SIGNIFICATIF = new BigDecimal("5.00");

    // Seuil pour variation de coût significative (10%)
    private static final BigDecimal SEUIL_VARIATION_COUT = new BigDecimal("10.00");

    // ==================== RAPPORT DE VALORISATION ====================

    /**
     * Génère un rapport complet de valorisation pour une période
     */
    public RapportValorisationDTO genererRapportValorisation(Integer mois, Integer annee, Long depotId) {
        YearMonth yearMonth = YearMonth.of(annee, mois);
        LocalDate dateDebut = yearMonth.atDay(1);
        LocalDate dateFin = yearMonth.atEndOfMonth();

        // Récupérer tous les articles avec stock
        List<StockCmup> stocks;
        if (depotId != null) {
            Depot depot = depotRepository.findById(depotId).orElse(null);
            stocks = depot != null ? stockCmupRepository.findByDepot(depot) : new ArrayList<>();
        } else {
            stocks = stockCmupRepository.findAll();
        }

        List<DetailArticleValorisationDTO> detailArticles = new ArrayList<>();
        BigDecimal valeurTotaleFifo = BigDecimal.ZERO;
        BigDecimal valeurTotaleLifo = BigDecimal.ZERO;
        BigDecimal valeurTotaleCmup = BigDecimal.ZERO;
        int nbArticlesAvecEcart = 0;
        int nbArticlesEnRupture = 0;

        for (StockCmup stock : stocks) {
            if (stock.getQuantiteTotale().compareTo(BigDecimal.ZERO) <= 0) {
                nbArticlesEnRupture++;
                continue;
            }

            Article article = stock.getArticle();

            // Calculer les valorisations
            BigDecimal coutFifo = valorisationStockService.calculerCoutFifo(article, stock.getDepot());
            BigDecimal coutLifo = valorisationStockService.calculerCoutLifo(article, stock.getDepot());
            BigDecimal coutCmup = stock.getCmupActuel();

            BigDecimal valeurFifo = coutFifo.multiply(stock.getQuantiteTotale());
            BigDecimal valeurLifo = coutLifo.multiply(stock.getQuantiteTotale());
            BigDecimal valeurCmup = coutCmup.multiply(stock.getQuantiteTotale());

            // Écarts
            BigDecimal ecartFifoCmup = valeurFifo.subtract(valeurCmup);
            BigDecimal ecartLifoCmup = valeurLifo.subtract(valeurCmup);
            BigDecimal pctEcart = BigDecimal.ZERO;

            if (valeurCmup.compareTo(BigDecimal.ZERO) > 0) {
                pctEcart = ecartFifoCmup.abs().multiply(new BigDecimal("100"))
                        .divide(valeurCmup, 2, RoundingMode.HALF_UP);
            }

            // Variation par rapport au mois précédent
            BigDecimal variationCout = BigDecimal.ZERO;
            BigDecimal pctVariationCout = BigDecimal.ZERO;
            Optional<EcartValorisation> ecartPrecedent = getEcartPeriodePrecedente(
                    article.getIdArticle(), stock.getDepot().getIdDepot(), mois, annee);

            if (ecartPrecedent.isPresent() && ecartPrecedent.get().getCoutCmup() != null) {
                BigDecimal coutPrecedent = ecartPrecedent.get().getCoutCmup();
                variationCout = coutCmup.subtract(coutPrecedent);
                if (coutPrecedent.compareTo(BigDecimal.ZERO) > 0) {
                    pctVariationCout = variationCout.multiply(new BigDecimal("100"))
                            .divide(coutPrecedent, 2, RoundingMode.HALF_UP);
                }
            }

            // Niveau d'écart
            String niveauEcart = determinerNiveauEcart(pctEcart);
            if (!"FAIBLE".equals(niveauEcart)) {
                nbArticlesAvecEcart++;
            }

            DetailArticleValorisationDTO detail = DetailArticleValorisationDTO.builder()
                    .articleId(article.getIdArticle())
                    .codeArticle(article.getCodeArticle())
                    .designation(article.getDesignation())
                    .famille(article.getFamilleArticle() != null ? article.getFamilleArticle().getNom() : null)
                    .methodeValorisation(
                            article.getFamilleArticle() != null ? article.getFamilleArticle().getMethodeValorisation()
                                    : "CMUP")
                    .quantiteStock(stock.getQuantiteTotale())
                    .unite(article.getUniteStock())
                    .coutFifo(coutFifo)
                    .coutLifo(coutLifo)
                    .coutCmup(coutCmup)
                    .valeurFifo(valeurFifo)
                    .valeurLifo(valeurLifo)
                    .valeurCmup(valeurCmup)
                    .ecartFifoCmup(ecartFifoCmup)
                    .ecartLifoCmup(ecartLifoCmup)
                    .pctEcart(pctEcart)
                    .variationCout(variationCout)
                    .pctVariationCout(pctVariationCout)
                    .niveauEcart(niveauEcart)
                    .build();

            detailArticles.add(detail);

            // Totaux
            valeurTotaleFifo = valeurTotaleFifo.add(valeurFifo);
            valeurTotaleLifo = valeurTotaleLifo.add(valeurLifo);
            valeurTotaleCmup = valeurTotaleCmup.add(valeurCmup);
        }

        // Écarts globaux
        BigDecimal ecartTotalFifoCmup = valeurTotaleFifo.subtract(valeurTotaleCmup);
        BigDecimal ecartTotalLifoCmup = valeurTotaleLifo.subtract(valeurTotaleCmup);
        BigDecimal pctEcartFifoCmup = BigDecimal.ZERO;
        BigDecimal pctEcartLifoCmup = BigDecimal.ZERO;

        if (valeurTotaleCmup.compareTo(BigDecimal.ZERO) > 0) {
            pctEcartFifoCmup = ecartTotalFifoCmup.multiply(new BigDecimal("100"))
                    .divide(valeurTotaleCmup, 2, RoundingMode.HALF_UP);
            pctEcartLifoCmup = ecartTotalLifoCmup.multiply(new BigDecimal("100"))
                    .divide(valeurTotaleCmup, 2, RoundingMode.HALF_UP);
        }

        // Lots expirés - compter tous les lots expirés de tous les dépôts
        List<StockFifo> lotsExpires = new ArrayList<>();
        for (Depot d : depotRepository.findAll()) {
            lotsExpires.addAll(stockFifoRepository.findLotsExpires(d, LocalDate.now()));
        }

        return RapportValorisationDTO.builder()
                .mois(mois)
                .annee(annee)
                .dateDebut(dateDebut)
                .dateFin(dateFin)
                .valeurTotaleFifo(valeurTotaleFifo)
                .valeurTotaleLifo(valeurTotaleLifo)
                .valeurTotaleCmup(valeurTotaleCmup)
                .ecartTotalFifoCmup(ecartTotalFifoCmup)
                .ecartTotalLifoCmup(ecartTotalLifoCmup)
                .pctEcartFifoCmup(pctEcartFifoCmup)
                .pctEcartLifoCmup(pctEcartLifoCmup)
                .nbArticles(detailArticles.size())
                .nbArticlesAvecEcart(nbArticlesAvecEcart)
                .nbArticlesEnRupture(nbArticlesEnRupture)
                .nbLotsExpires(lotsExpires.size())
                .detailArticles(detailArticles)
                .variationsCout(genererVariationsCout(detailArticles))
                .build();
    }

    /**
     * Génère la liste des variations de coût significatives
     */
    private List<VariationCoutDTO> genererVariationsCout(List<DetailArticleValorisationDTO> details) {
        List<VariationCoutDTO> variations = new ArrayList<>();

        for (DetailArticleValorisationDTO detail : details) {
            if (detail.getPctVariationCout() != null &&
                    detail.getPctVariationCout().abs().compareTo(SEUIL_VARIATION_COUT) >= 0) {

                String sens = "STABLE";
                if (detail.getVariationCout().compareTo(BigDecimal.ZERO) > 0) {
                    sens = "HAUSSE";
                } else if (detail.getVariationCout().compareTo(BigDecimal.ZERO) < 0) {
                    sens = "BAISSE";
                }

                variations.add(VariationCoutDTO.builder()
                        .articleId(detail.getArticleId())
                        .codeArticle(detail.getCodeArticle())
                        .designation(detail.getDesignation())
                        .coutPrecedent(detail.getCoutCmup().subtract(detail.getVariationCout()))
                        .coutActuel(detail.getCoutCmup())
                        .variation(detail.getVariationCout())
                        .pctVariation(detail.getPctVariationCout())
                        .sens(sens)
                        .build());
            }
        }

        return variations;
    }

    /**
     * Détermine le niveau d'écart (FAIBLE, MOYEN, ELEVE)
     */
    private String determinerNiveauEcart(BigDecimal pctEcart) {
        if (pctEcart == null || pctEcart.abs().compareTo(new BigDecimal("2")) < 0) {
            return "FAIBLE";
        } else if (pctEcart.abs().compareTo(SEUIL_ECART_SIGNIFICATIF) < 0) {
            return "MOYEN";
        } else {
            return "ELEVE";
        }
    }

    /**
     * Récupère l'écart de la période précédente
     */
    private Optional<EcartValorisation> getEcartPeriodePrecedente(Long articleId, Long depotId,
            Integer mois, Integer annee) {
        // Calculer le mois précédent
        YearMonth ym = YearMonth.of(annee, mois).minusMonths(1);
        List<EcartValorisation> ecarts = ecartValorisationRepository
                .findByMoisAndAnnee(ym.getMonthValue(), ym.getYear());

        return ecarts.stream()
                .filter(e -> e.getArticle().getIdArticle().equals(articleId))
                .filter(e -> depotId == null ||
                        (e.getDepot() != null && e.getDepot().getIdDepot().equals(depotId)))
                .findFirst();
    }

    // ==================== ENREGISTREMENT DES ÉCARTS ====================

    /**
     * Enregistre les écarts de valorisation pour une période (clôture)
     */
    @Transactional
    public void enregistrerEcartsValorisation(Integer mois, Integer annee, Utilisateur utilisateur) {
        log.info("Enregistrement des écarts de valorisation pour {}/{}", mois, annee);

        List<StockCmup> stocks = stockCmupRepository.findAll();

        for (StockCmup stock : stocks) {
            if (stock.getQuantiteTotale().compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }

            Article article = stock.getArticle();

            // Calculer les valorisations
            BigDecimal coutFifo = valorisationStockService.calculerCoutFifo(article, stock.getDepot());
            BigDecimal coutLifo = valorisationStockService.calculerCoutLifo(article, stock.getDepot());
            BigDecimal coutCmup = stock.getCmupActuel();

            // Variation par rapport au mois précédent
            Optional<EcartValorisation> ecartPrecedent = getEcartPeriodePrecedente(
                    article.getIdArticle(), stock.getDepot().getIdDepot(), mois, annee);

            BigDecimal variationCout = BigDecimal.ZERO;
            BigDecimal pctVariationCout = BigDecimal.ZERO;

            if (ecartPrecedent.isPresent() && ecartPrecedent.get().getCoutCmup() != null) {
                BigDecimal coutPrecedent = ecartPrecedent.get().getCoutCmup();
                variationCout = coutCmup.subtract(coutPrecedent);
                if (coutPrecedent.compareTo(BigDecimal.ZERO) > 0) {
                    pctVariationCout = variationCout.multiply(new BigDecimal("100"))
                            .divide(coutPrecedent, 4, RoundingMode.HALF_UP);
                }
            }

            EcartValorisation ecart = EcartValorisation.builder()
                    .article(article)
                    .depot(stock.getDepot())
                    .dateCalcul(LocalDate.now())
                    .mois(mois)
                    .annee(annee)
                    .quantiteStock(stock.getQuantiteTotale())
                    .coutFifo(coutFifo)
                    .coutLifo(coutLifo)
                    .coutCmup(coutCmup)
                    .valeurFifo(coutFifo.multiply(stock.getQuantiteTotale()))
                    .valeurLifo(coutLifo.multiply(stock.getQuantiteTotale()))
                    .valeurCmup(coutCmup.multiply(stock.getQuantiteTotale()))
                    .variationCoutCmup(variationCout)
                    .pctVariationCout(pctVariationCout)
                    .typeCalcul("MENSUEL")
                    .utilisateur(utilisateur)
                    .build();

            ecartValorisationRepository.save(ecart);
        }

        log.info("Écarts de valorisation enregistrés pour {} articles", stocks.size());
    }

    // ==================== RAPPORT INVENTAIRE VS VALORISATION ====================

    /**
     * Compare les quantités d'inventaire physique avec la valorisation théorique
     * pour un dépôt et une date donnés
     */
    public RapportInventaireValorisationDTO genererRapportInventaireVsValorisation(
            Long depotId, LocalDate dateInventaire) {

        log.info("Génération du rapport inventaire vs valorisation pour dépôt {} à la date {}", depotId,
                dateInventaire);

        // Récupérer le dépôt
        Depot depot = depotId != null ? depotRepository.findById(depotId).orElse(null) : null;
        String nomDepot = depot != null ? depot.getNom() : "Tous les dépôts";

        // Récupérer les comptages d'inventaire pour la date donnée
        List<ComptageInventaire> comptages = comptageInventaireRepository.findByDateComptage(dateInventaire);

        // Filtrer par dépôt si spécifié
        if (depot != null) {
            comptages = comptages.stream()
                    .filter(c -> c.getEmplacement() != null &&
                            c.getEmplacement().getDepot() != null &&
                            c.getEmplacement().getDepot().getIdDepot().equals(depotId))
                    .toList();
        }

        // Variables pour les totaux
        BigDecimal valeurTheorique = BigDecimal.ZERO;
        BigDecimal valeurPhysique = BigDecimal.ZERO;
        BigDecimal impactFifo = BigDecimal.ZERO;
        BigDecimal impactLifo = BigDecimal.ZERO;
        BigDecimal impactCmup = BigDecimal.ZERO;
        int nbArticlesAvecEcart = 0;
        int nbSurplus = 0;
        int nbManquants = 0;

        List<RapportInventaireValorisationDTO.EcartInventaireDTO> ecarts = new ArrayList<>();

        // Parcourir chaque comptage
        for (ComptageInventaire comptage : comptages) {
            Article article = comptage.getArticle();
            if (article == null)
                continue;

            BigDecimal qteTheorique = comptage.getQuantiteTheorique() != null ? comptage.getQuantiteTheorique()
                    : BigDecimal.ZERO;
            BigDecimal qtePhysique = comptage.getQuantiteComptee() != null ? comptage.getQuantiteComptee()
                    : BigDecimal.ZERO;
            BigDecimal ecartQte = qtePhysique.subtract(qteTheorique);

            // Calculer le coût unitaire selon la méthode de valorisation
            MethodeValorisation methode = valorisationStockService.getMethodeValorisation(article);
            BigDecimal coutUnitaire = calculerCoutUnitaireArticle(article, depot, methode);

            // Calculer les valeurs
            BigDecimal valTheorique = qteTheorique.multiply(coutUnitaire);
            BigDecimal valPhysique = qtePhysique.multiply(coutUnitaire);
            BigDecimal valeurEcart = ecartQte.multiply(coutUnitaire);

            valeurTheorique = valeurTheorique.add(valTheorique);
            valeurPhysique = valeurPhysique.add(valPhysique);

            // Impact par méthode
            if (methode == MethodeValorisation.FIFO) {
                impactFifo = impactFifo.add(valeurEcart);
            } else if (methode == MethodeValorisation.LIFO) {
                impactLifo = impactLifo.add(valeurEcart);
            } else if (methode == MethodeValorisation.CMUP) {
                impactCmup = impactCmup.add(valeurEcart);
            }

            // Détecter les écarts
            if (ecartQte.compareTo(BigDecimal.ZERO) != 0) {
                nbArticlesAvecEcart++;

                String typeEcart;
                if (ecartQte.compareTo(BigDecimal.ZERO) > 0) {
                    typeEcart = "SURPLUS";
                    nbSurplus++;
                } else {
                    typeEcart = "MANQUANT";
                    nbManquants++;
                }

                // Déterminer la cause présumée
                String causePresumee = determinerCausePresumee(article, ecartQte, comptage);

                // Récupérer le dernier mouvement
                String dernierMouvementPar = null;
                LocalDate dateDernierMouvement = null;
                Optional<MouvementStockValorise> dernierMouvement = mouvementStockValoriseRepository
                        .findTopByArticleOrderByDateMouvementDesc(article);
                if (dernierMouvement.isPresent()) {
                    MouvementStockValorise mvt = dernierMouvement.get();
                    dateDernierMouvement = mvt.getDateMouvement().toLocalDate();
                    if (mvt.getUtilisateur() != null) {
                        dernierMouvementPar = mvt.getUtilisateur().getUsername();
                    }
                }

                RapportInventaireValorisationDTO.EcartInventaireDTO ecartDTO = RapportInventaireValorisationDTO.EcartInventaireDTO
                        .builder()
                        .articleId(article.getIdArticle())
                        .codeArticle(article.getCodeArticle())
                        .designation(article.getDesignation())
                        .numeroLot(comptage.getLotNumero())
                        .quantiteTheorique(qteTheorique)
                        .quantitePhysique(qtePhysique)
                        .ecartQuantite(ecartQte)
                        .coutUnitaire(coutUnitaire)
                        .valeurEcart(valeurEcart)
                        .typeEcart(typeEcart)
                        .causePresumee(causePresumee)
                        .dateDernierMouvement(dateDernierMouvement)
                        .dernierMouvementPar(dernierMouvementPar)
                        .build();

                ecarts.add(ecartDTO);
            }
        }

        // Calculer l'écart total et le pourcentage
        BigDecimal ecartTotal = valeurPhysique.subtract(valeurTheorique);
        BigDecimal pctEcart = BigDecimal.ZERO;
        if (valeurTheorique.compareTo(BigDecimal.ZERO) != 0) {
            pctEcart = ecartTotal.multiply(new BigDecimal("100"))
                    .divide(valeurTheorique, 2, RoundingMode.HALF_UP);
        }

        log.info("Rapport généré: {} articles inventoriés, {} avec écart, écart total: {} MGA",
                comptages.size(), nbArticlesAvecEcart, ecartTotal);

        return RapportInventaireValorisationDTO.builder()
                .dateRapport(dateInventaire)
                .depotId(depotId)
                .nomDepot(nomDepot)
                .valeurInventaireTheorique(valeurTheorique)
                .valeurInventairePhysique(valeurPhysique)
                .ecartInventaire(ecartTotal)
                .pctEcartInventaire(pctEcart)
                .nbArticlesInventories(comptages.size())
                .nbArticlesAvecEcart(nbArticlesAvecEcart)
                .nbArticlesSurplus(nbSurplus)
                .nbArticlesManquants(nbManquants)
                .ecarts(ecarts)
                .impactFifo(impactFifo)
                .impactLifo(impactLifo)
                .impactCmup(impactCmup)
                .build();
    }

    /**
     * Génère le rapport inventaire vs valorisation pour un plan d'inventaire
     * spécifique
     */
    public RapportInventaireValorisationDTO genererRapportInventaireVsValorisationByPlan(Long planId) {
        PlanInventaire plan = planInventaireRepository.findById(planId)
                .orElseThrow(() -> new RuntimeException("Plan d'inventaire non trouvé: " + planId));

        Long depotId = plan.getDepot() != null ? plan.getDepot().getIdDepot() : null;
        LocalDate dateInventaire = plan.getDateFinReelle() != null ? plan.getDateFinReelle() : plan.getDateFinPrevue();

        // Récupérer les comptages du plan
        List<ComptageInventaire> comptages = comptageInventaireRepository.findByPlanIdPlanInventaire(planId);

        // Appeler la méthode principale avec les comptages filtrés
        return genererRapportInventaireVsValorisationFromComptages(comptages, depotId, dateInventaire, plan);
    }

    /**
     * Génère le rapport à partir d'une liste de comptages
     */
    private RapportInventaireValorisationDTO genererRapportInventaireVsValorisationFromComptages(
            List<ComptageInventaire> comptages, Long depotId, LocalDate dateInventaire, PlanInventaire plan) {

        Depot depot = depotId != null ? depotRepository.findById(depotId).orElse(null) : null;
        String nomDepot = depot != null ? depot.getNom() : "Tous les dépôts";

        BigDecimal valeurTheorique = BigDecimal.ZERO;
        BigDecimal valeurPhysique = BigDecimal.ZERO;
        BigDecimal impactFifo = BigDecimal.ZERO;
        BigDecimal impactLifo = BigDecimal.ZERO;
        BigDecimal impactCmup = BigDecimal.ZERO;
        int nbArticlesAvecEcart = 0;
        int nbSurplus = 0;
        int nbManquants = 0;

        List<RapportInventaireValorisationDTO.EcartInventaireDTO> ecarts = new ArrayList<>();

        for (ComptageInventaire comptage : comptages) {
            Article article = comptage.getArticle();
            if (article == null)
                continue;

            BigDecimal qteTheorique = comptage.getQuantiteTheorique() != null ? comptage.getQuantiteTheorique()
                    : BigDecimal.ZERO;
            BigDecimal qtePhysique = comptage.getQuantiteComptee() != null ? comptage.getQuantiteComptee()
                    : BigDecimal.ZERO;
            BigDecimal ecartQte = qtePhysique.subtract(qteTheorique);

            MethodeValorisation methode = valorisationStockService.getMethodeValorisation(article);
            BigDecimal coutUnitaire = calculerCoutUnitaireArticle(article, depot, methode);

            BigDecimal valTheorique = qteTheorique.multiply(coutUnitaire);
            BigDecimal valPhysique = qtePhysique.multiply(coutUnitaire);
            BigDecimal valeurEcart = ecartQte.multiply(coutUnitaire);

            valeurTheorique = valeurTheorique.add(valTheorique);
            valeurPhysique = valeurPhysique.add(valPhysique);

            if (methode == MethodeValorisation.FIFO) {
                impactFifo = impactFifo.add(valeurEcart);
            } else if (methode == MethodeValorisation.LIFO) {
                impactLifo = impactLifo.add(valeurEcart);
            } else if (methode == MethodeValorisation.CMUP) {
                impactCmup = impactCmup.add(valeurEcart);
            }

            if (ecartQte.compareTo(BigDecimal.ZERO) != 0) {
                nbArticlesAvecEcart++;
                String typeEcart = ecartQte.compareTo(BigDecimal.ZERO) > 0 ? "SURPLUS" : "MANQUANT";
                if ("SURPLUS".equals(typeEcart))
                    nbSurplus++;
                else
                    nbManquants++;

                ecarts.add(RapportInventaireValorisationDTO.EcartInventaireDTO.builder()
                        .articleId(article.getIdArticle())
                        .codeArticle(article.getCodeArticle())
                        .designation(article.getDesignation())
                        .numeroLot(comptage.getLotNumero())
                        .quantiteTheorique(qteTheorique)
                        .quantitePhysique(qtePhysique)
                        .ecartQuantite(ecartQte)
                        .coutUnitaire(coutUnitaire)
                        .valeurEcart(valeurEcart)
                        .typeEcart(typeEcart)
                        .causePresumee(determinerCausePresumee(article, ecartQte, comptage))
                        .build());
            }
        }

        BigDecimal ecartTotal = valeurPhysique.subtract(valeurTheorique);
        BigDecimal pctEcart = valeurTheorique.compareTo(BigDecimal.ZERO) != 0
                ? ecartTotal.multiply(new BigDecimal("100")).divide(valeurTheorique, 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        return RapportInventaireValorisationDTO.builder()
                .dateRapport(dateInventaire)
                .depotId(depotId)
                .nomDepot(nomDepot)
                .valeurInventaireTheorique(valeurTheorique)
                .valeurInventairePhysique(valeurPhysique)
                .ecartInventaire(ecartTotal)
                .pctEcartInventaire(pctEcart)
                .nbArticlesInventories(comptages.size())
                .nbArticlesAvecEcart(nbArticlesAvecEcart)
                .nbArticlesSurplus(nbSurplus)
                .nbArticlesManquants(nbManquants)
                .ecarts(ecarts)
                .impactFifo(impactFifo)
                .impactLifo(impactLifo)
                .impactCmup(impactCmup)
                .build();
    }

    /**
     * Calcule le coût unitaire d'un article selon la méthode de valorisation
     */
    private BigDecimal calculerCoutUnitaireArticle(Article article, Depot depot, MethodeValorisation methode) {
        if (methode == MethodeValorisation.CMUP) {
            // Utiliser le CMUP de la table stock_cmup
            if (depot != null) {
                Optional<StockCmup> stockCmup = stockCmupRepository.findByArticleAndDepot(article, depot);
                if (stockCmup.isPresent() && stockCmup.get().getCmupActuel() != null) {
                    return stockCmup.get().getCmupActuel();
                }
            } else {
                // CMUP global
                List<StockCmup> stocks = stockCmupRepository.findByArticle(article);
                if (!stocks.isEmpty()) {
                    BigDecimal totalValeur = stocks.stream()
                            .map(StockCmup::getValeurTotale)
                            .filter(v -> v != null)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    BigDecimal totalQte = stocks.stream()
                            .map(StockCmup::getQuantiteTotale)
                            .filter(q -> q != null)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    if (totalQte.compareTo(BigDecimal.ZERO) > 0) {
                        return totalValeur.divide(totalQte, 4, RoundingMode.HALF_UP);
                    }
                }
            }
        } else {
            // FIFO/LIFO/FEFO - prendre le coût du premier lot disponible
            List<StockFifo> lotsFifo;
            if (depot != null) {
                lotsFifo = stockFifoRepository.findDisponibleFifo(article, depot);
            } else {
                lotsFifo = stockFifoRepository.findDisponibleFifoByArticle(article);
            }
            if (!lotsFifo.isEmpty()) {
                return lotsFifo.get(0).getCoutUnitaire();
            }
        }
        return BigDecimal.ZERO;
    }

    /**
     * Détermine la cause présumée d'un écart
     */
    private String determinerCausePresumee(Article article, BigDecimal ecartQte, ComptageInventaire comptage) {
        // Logique heuristique pour déterminer la cause
        if (article.getFamilleArticle() != null) {
            // Si article périssable avec écart négatif important
            if (article.getFamilleArticle().getDlcObligatoire() != null &&
                    article.getFamilleArticle().getDlcObligatoire() &&
                    ecartQte.compareTo(BigDecimal.ZERO) < 0) {
                return "PEREMPTION";
            }
        }

        // Écart faible = probablement erreur de saisie
        if (ecartQte.abs().compareTo(new BigDecimal("5")) <= 0) {
            return "ERREUR_SAISIE";
        }

        // Écart négatif important = potentiellement vol ou casse
        if (ecartQte.compareTo(new BigDecimal("-10")) < 0) {
            return "VOL_CASSE";
        }

        // Surplus = erreur de réception ou double saisie
        if (ecartQte.compareTo(BigDecimal.ZERO) > 0) {
            return "ERREUR_RECEPTION";
        }

        return "INCONNU";
    }

    // ==================== ÉCARTS SIGNIFICATIFS ====================

    /**
     * Retourne les articles avec écarts significatifs
     */
    public List<EcartValorisation> getEcartsSignificatifs(Integer mois, Integer annee) {
        return ecartValorisationRepository.findEcartsSignificatifs(mois, annee, SEUIL_ECART_SIGNIFICATIF);
    }

    /**
     * Retourne les articles avec variation de coût significative
     */
    public List<EcartValorisation> getVariationsCoutSignificatives(Integer mois, Integer annee) {
        return ecartValorisationRepository.findVariationsCoutSignificatives(mois, annee, SEUIL_VARIATION_COUT);
    }

    /**
     * Historique des écarts pour un article
     */
    public List<EcartValorisation> getHistoriqueEcarts(Long articleId) {
        return ecartValorisationRepository.findHistoriqueEcarts(articleId);
    }
}
