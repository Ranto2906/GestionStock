package itu.org.gestionstock.service.stock;

import itu.org.gestionstock.dto.stock.*;
import itu.org.gestionstock.model.article.Article;
import itu.org.gestionstock.model.article.LotArticle;
import itu.org.gestionstock.model.auth.Utilisateur;
import itu.org.gestionstock.model.stock.*;
import itu.org.gestionstock.model.stock.enums.StatutLot;
import itu.org.gestionstock.model.stock.enums.TypeMouvement;
import itu.org.gestionstock.repository.article.ArticleRepository;
import itu.org.gestionstock.repository.article.LotArticleRepository;
import itu.org.gestionstock.repository.stock.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Year;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Service principal de gestion des stocks
 * Intègre la valorisation FIFO/LIFO/CMUP/FEFO selon le cahier des charges
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class GestionStockService {

        private final ArticleRepository articleRepository;
        private final DepotRepository depotRepository;
        private final EmplacementRepository emplacementRepository;
        private final LotArticleRepository lotArticleRepository;
        private final StockRepository stockRepository;
        private final StockFifoRepository stockFifoRepository;
        private final StockCmupRepository stockCmupRepository;
        private final MouvementStockValoriseRepository mouvementRepository;
        private final ValorisationStockService valorisationService;

        // ==================== OPÉRATIONS D'ENTRÉE ====================

        /**
         * Enregistre une entrée de stock avec valorisation
         * Types d'entrée : réception fournisseur, retour client, ajustement positif,
         * transfert entrant
         */
        public MouvementStockValorise enregistrerEntree(EntreeStockDTO dto, Utilisateur utilisateur) {
                // Validation et récupération des entités
                Article article = articleRepository.findById(dto.getArticleId())
                                .orElseThrow(() -> new IllegalArgumentException(
                                                "Article non trouvé: " + dto.getArticleId()));

                Depot depot = depotRepository.findById(dto.getDepotId())
                                .orElseThrow(() -> new IllegalArgumentException(
                                                "Dépôt non trouvé: " + dto.getDepotId()));

                Emplacement emplacement = emplacementRepository.findById(dto.getEmplacementId())
                                .orElseThrow(() -> new IllegalArgumentException(
                                                "Emplacement non trouvé: " + dto.getEmplacementId()));

                // Vérifier la traçabilité lot si obligatoire
                verifierTracabiliteLot(article, dto.getNumeroLot());

                // Vérifier DLC/DLUO si obligatoire
                verifierDatePeremption(article, dto.getDatePeremption());

                // Créer ou récupérer le lot
                LotArticle lot = getOrCreateLot(dto.getNumeroLot(), dto.getNumeroSerie(),
                                dto.getDateFabrication(), dto.getDatePeremption(), utilisateur);

                // Récupérer les quantités avant le mouvement
                BigDecimal quantiteAvant = getQuantiteStock(article, depot);
                BigDecimal cmupAvant = valorisationService.calculerCoutCmup(article, depot);

                // Enregistrer dans les tables de valorisation (FIFO + CMUP)
                valorisationService.enregistrerEntree(article, depot, emplacement, lot,
                                dto.getQuantite(), dto.getCoutUnitaire(), dto.getReferenceDocument(),
                                dto.getDatePeremption());

                // Mettre à jour la table stock principale
                mettreAJourStockPrincipal(article, depot, emplacement, lot, dto.getQuantite(),
                                dto.getCoutUnitaire(), dto.getDatePeremption(), true);

                // Calculer le nouveau CMUP après entrée
                BigDecimal cmupApres = valorisationService.calculerCoutCmup(article, depot);
                BigDecimal quantiteApres = getQuantiteStock(article, depot);

                // Créer le mouvement valorisé
                String numeroMouvement = genererNumeroMouvement("ENT");
                BigDecimal valeurMouvement = dto.getQuantite().multiply(dto.getCoutUnitaire());

                MouvementStockValorise mouvement = MouvementStockValorise.builder()
                                .numeroMouvement(numeroMouvement)
                                .referenceDocument(dto.getReferenceDocument() != null ? dto.getReferenceDocument()
                                                : numeroMouvement)
                                .typeMouvement(dto.getTypeMouvement())
                                .sens("E")
                                .quantite(dto.getQuantite())
                                .coutUnitaireMouvement(dto.getCoutUnitaire())
                                .valeurMouvement(valeurMouvement)
                                .methodeValorisation(valorisationService.getMethodeValorisation(article))
                                .quantiteAvant(quantiteAvant)
                                .quantiteApres(quantiteApres)
                                .cmupAvant(cmupAvant)
                                .cmupApres(cmupApres)
                                .dateMouvement(LocalDateTime.now())
                                .commentaire(dto.getCommentaire())
                                .origine(dto.getOrigine())
                                .origineId(dto.getOrigineId())
                                .article(article)
                                .depot(depot)
                                .emplacement(emplacement)
                                .lotArticle(lot)
                                .utilisateur(utilisateur)
                                .build();

                mouvement = mouvementRepository.save(mouvement);

                log.info("Entrée stock enregistrée: {} - {} {} de {} - Coût: {} MGA - CMUP: {} → {}",
                                numeroMouvement, dto.getQuantite(), article.getUniteStock(), article.getCodeArticle(),
                                dto.getCoutUnitaire(), cmupAvant, cmupApres);

                return mouvement;
        }

        // ==================== OPÉRATIONS DE SORTIE ====================

        /**
         * Enregistre une sortie de stock avec valorisation
         * Types de sortie : livraison client, consommation interne, rebut, ajustement
         * négatif
         * Utilise FIFO/LIFO/FEFO selon la configuration de l'article
         */
        public MouvementStockValorise enregistrerSortie(SortieStockDTO dto, Utilisateur utilisateur) {
                // Validation et récupération des entités
                Article article = articleRepository.findById(dto.getArticleId())
                                .orElseThrow(() -> new IllegalArgumentException(
                                                "Article non trouvé: " + dto.getArticleId()));

                Depot depot = depotRepository.findById(dto.getDepotId())
                                .orElseThrow(() -> new IllegalArgumentException(
                                                "Dépôt non trouvé: " + dto.getDepotId()));

                // Récupérer les quantités et coûts avant le mouvement
                BigDecimal quantiteAvant = getQuantiteStock(article, depot);
                BigDecimal cmupAvant = valorisationService.calculerCoutCmup(article, depot);

                // Effectuer la sortie selon la méthode de valorisation
                ResultatSortieDTO resultatSortie = valorisationService.effectuerSortie(article, depot,
                                dto.getQuantite());

                if (!resultatSortie.getSuccess()) {
                        throw new IllegalStateException(resultatSortie.getMessage());
                }

                // Déterminer l'emplacement (utiliser le premier lot utilisé ou l'emplacement
                // par défaut)
                Emplacement emplacement = null;
                LotArticle lot = null;

                if (dto.getEmplacementId() != null) {
                        emplacement = emplacementRepository.findById(dto.getEmplacementId())
                                        .orElseThrow(() -> new IllegalArgumentException("Emplacement non trouvé"));
                } else {
                        // Utiliser l'emplacement du premier lot prélevé
                        List<StockFifo> lotsDisponibles = stockFifoRepository.findDisponibleFifo(article, depot);
                        if (!lotsDisponibles.isEmpty()) {
                                emplacement = lotsDisponibles.get(0).getEmplacement();
                                lot = lotsDisponibles.get(0).getLotArticle();
                        }
                }

                if (emplacement == null) {
                        emplacement = emplacementRepository.findByDepotIdDepot(depot.getIdDepot()).stream()
                                        .findFirst()
                                        .orElseThrow(() -> new IllegalArgumentException(
                                                        "Aucun emplacement disponible"));
                }

                // Mettre à jour la table stock principale
                mettreAJourStockPrincipal(article, depot, emplacement, lot, dto.getQuantite(),
                                resultatSortie.getCoutMoyen(), null, false);

                // Récupérer les valeurs après
                BigDecimal quantiteApres = getQuantiteStock(article, depot);
                BigDecimal cmupApres = valorisationService.calculerCoutCmup(article, depot);

                // Créer le mouvement valorisé
                String numeroMouvement = genererNumeroMouvement("SOR");

                MouvementStockValorise mouvement = MouvementStockValorise.builder()
                                .numeroMouvement(numeroMouvement)
                                .referenceDocument(dto.getReferenceDocument() != null ? dto.getReferenceDocument()
                                                : numeroMouvement)
                                .typeMouvement(dto.getTypeMouvement())
                                .sens("S")
                                .quantite(dto.getQuantite())
                                .coutUnitaireMouvement(resultatSortie.getCoutMoyen())
                                .valeurMouvement(resultatSortie.getValeurTotale())
                                .methodeValorisation(valorisationService.getMethodeValorisation(article))
                                .quantiteAvant(quantiteAvant)
                                .quantiteApres(quantiteApres)
                                .cmupAvant(cmupAvant)
                                .cmupApres(cmupApres)
                                .dateMouvement(LocalDateTime.now())
                                .commentaire(buildCommentaireSortie(dto.getCommentaire(), resultatSortie))
                                .origine(dto.getOrigine())
                                .origineId(dto.getOrigineId())
                                .article(article)
                                .depot(depot)
                                .emplacement(emplacement)
                                .lotArticle(lot)
                                .utilisateur(utilisateur)
                                .build();

                mouvement = mouvementRepository.save(mouvement);

                log.info("Sortie stock enregistrée: {} - {} {} de {} - Valeur: {} MGA - Lots utilisés: {}",
                                numeroMouvement, dto.getQuantite(), article.getUniteStock(), article.getCodeArticle(),
                                resultatSortie.getValeurTotale(), resultatSortie.getDetailsLotsUtilises().size());

                return mouvement;
        }

        // ==================== CONSULTATION DU STOCK ====================

        /**
         * Obtient l'état complet du stock d'un article
         */
        public EtatStockDTO getEtatStock(Long articleId, Long depotId) {
                Article article = articleRepository.findById(articleId)
                                .orElseThrow(() -> new IllegalArgumentException("Article non trouvé"));

                Depot depot = null;
                if (depotId != null) {
                        depot = depotRepository.findById(depotId)
                                        .orElseThrow(() -> new IllegalArgumentException("Dépôt non trouvé"));
                }

                // Quantités globales
                BigDecimal quantiteTotale;
                BigDecimal quantiteDisponible = BigDecimal.ZERO;
                BigDecimal quantiteReservee = BigDecimal.ZERO;
                BigDecimal quantiteBloquee = BigDecimal.ZERO;

                List<Stock> stocks;
                if (depot != null) {
                        stocks = stockRepository.findByArticleIdArticle(articleId).stream()
                                        .filter(s -> s.getDepot().getIdDepot().equals(depotId))
                                        .collect(Collectors.toList());
                } else {
                        stocks = stockRepository.findByArticleIdArticle(articleId);
                }

                for (Stock stock : stocks) {
                        quantiteDisponible = quantiteDisponible.add(stock.getQuantiteDisponible());
                        quantiteReservee = quantiteReservee.add(stock.getQuantiteReservee());
                        quantiteBloquee = quantiteBloquee.add(stock.getQuantiteBloquee());
                }
                quantiteTotale = quantiteDisponible.add(quantiteReservee).add(quantiteBloquee);

                // Valorisation
                ValorisationDTO valorisation = null;
                if (depot != null) {
                        valorisation = valorisationService.calculerValorisationComplete(article, depot);
                }

                // Détail par lot
                List<EtatStockDTO.DetailLotDTO> detailsParLot = new ArrayList<>();
                List<StockFifo> lotsFifo = depot != null ? stockFifoRepository.findDisponibleFifo(article, depot)
                                : stockFifoRepository.findByArticleOrderByDateEntreeAsc(article);

                LocalDate aujourdhui = LocalDate.now();
                for (StockFifo lot : lotsFifo) {
                        Long joursAvantExpiration = null;
                        Boolean estExpire = false;

                        if (lot.getDatePeremption() != null) {
                                joursAvantExpiration = ChronoUnit.DAYS.between(aujourdhui, lot.getDatePeremption());
                                estExpire = joursAvantExpiration < 0;
                        }

                        detailsParLot.add(EtatStockDTO.DetailLotDTO.builder()
                                        .lotId(lot.getIdStockFifo())
                                        .numeroLot(lot.getLotArticle() != null ? lot.getLotArticle().getNumeroLot()
                                                        : null)
                                        .numeroSerie(lot.getLotArticle() != null ? lot.getLotArticle().getNumeroSerie()
                                                        : null)
                                        .dateEntree(lot.getDateEntree() != null ? lot.getDateEntree().toLocalDate()
                                                        : null)
                                        .datePeremption(lot.getDatePeremption())
                                        .quantiteRestante(lot.getQuantiteRestante())
                                        .coutUnitaire(lot.getCoutUnitaire())
                                        .valeur(lot.getValeurRestante())
                                        .statut(lot.getLotArticle() != null ? lot.getLotArticle().getStatut() : "ACTIF")
                                        .estExpire(estExpire)
                                        .joursAvantExpiration(joursAvantExpiration)
                                        .build());
                }

                // Détail par dépôt
                List<EtatStockDTO.DetailDepotDTO> detailsParDepot = new ArrayList<>();
                List<StockCmup> stocksCmup = stockCmupRepository.findByArticle(article);

                for (StockCmup stockCmup : stocksCmup) {
                        detailsParDepot.add(EtatStockDTO.DetailDepotDTO.builder()
                                        .depotId(stockCmup.getDepot().getIdDepot())
                                        .codeDepot(stockCmup.getDepot().getCode())
                                        .nomDepot(stockCmup.getDepot().getNom())
                                        .quantiteDisponible(stockCmup.getQuantiteTotale())
                                        .quantiteReservee(BigDecimal.ZERO) // À enrichir
                                        .valeurStock(stockCmup.getValeurTotale())
                                        .coutMoyen(stockCmup.getCmupActuel())
                                        .build());
                }

                // Derniers mouvements
                List<EtatStockDTO.MouvementDTO> derniersMouvements = new ArrayList<>();
                List<MouvementStockValorise> mouvements = mouvementRepository
                                .findTop10ByArticleOrderByDateMouvementDesc(article);

                for (MouvementStockValorise mvt : mouvements) {
                        derniersMouvements.add(EtatStockDTO.MouvementDTO.builder()
                                        .mouvementId(mvt.getIdMouvementValorise())
                                        .numeroMouvement(mvt.getNumeroMouvement())
                                        .dateMouvement(mvt.getDateMouvement())
                                        .typeMouvement(mvt.getTypeMouvement())
                                        .sens(mvt.getSens())
                                        .quantite(mvt.getQuantite())
                                        .coutUnitaire(mvt.getCoutUnitaireMouvement())
                                        .valeur(mvt.getValeurMouvement())
                                        .referenceDocument(mvt.getReferenceDocument())
                                        .utilisateur(mvt.getUtilisateur() != null ? mvt.getUtilisateur().getUsername()
                                                        : null)
                                        .build());
                }

                // Indicateurs
                Boolean enRupture = quantiteDisponible.compareTo(BigDecimal.ZERO) <= 0;
                Boolean sousSeuilReappro = article.getSeuilReappro() != null &&
                                quantiteDisponible.compareTo(article.getSeuilReappro()) <= 0;
                Boolean surstock = article.getStockMax() != null &&
                                quantiteTotale.compareTo(article.getStockMax()) > 0;

                return EtatStockDTO.builder()
                                .articleId(article.getIdArticle())
                                .codeArticle(article.getCodeArticle())
                                .designationArticle(article.getDesignation())
                                .familleArticle(article.getFamilleArticle() != null
                                                ? article.getFamilleArticle().getNom()
                                                : null)
                                .uniteStock(article.getUniteStock())
                                .quantiteTotale(quantiteTotale)
                                .quantiteDisponible(quantiteDisponible)
                                .quantiteReservee(quantiteReservee)
                                .quantiteBloquee(quantiteBloquee)
                                .seuilReappro(article.getSeuilReappro())
                                .stockSecurite(article.getStockSecurite())
                                .stockMax(article.getStockMax())
                                .valorisation(valorisation)
                                .detailsParLot(detailsParLot)
                                .detailsParDepot(detailsParDepot)
                                .derniersMouvements(derniersMouvements)
                                .enRupture(enRupture)
                                .sousSeuilReappro(sousSeuilReappro)
                                .surstock(surstock)
                                .build();
        }

        /**
         * Recherche les mouvements avec filtres
         */
        public Page<MouvementStockValorise> searchMouvements(Long articleId, Long depotId,
                        TypeMouvement typeMouvement, String sens, LocalDateTime dateDebut, LocalDateTime dateFin,
                        Pageable pageable) {
                String typeStr = typeMouvement != null ? typeMouvement.name() : null;
                // Créer un Pageable sans tri pour éviter les conflits avec ORDER BY dans la
                // requête native
                Pageable unsortedPageable = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize());
                return mouvementRepository.searchMouvements(articleId, depotId, typeStr, sens,
                                dateDebut, dateFin, unsortedPageable);
        }

        /**
         * Obtient la valorisation globale du stock
         */
        public BigDecimal getValeurStockGlobale() {
                return stockCmupRepository.sumValeurTotaleGlobale();
        }

        /**
         * Obtient la valorisation par dépôt
         */
        public BigDecimal getValeurStockParDepot(Long depotId) {
                Depot depot = depotRepository.findById(depotId)
                                .orElseThrow(() -> new IllegalArgumentException("Dépôt non trouvé"));
                return stockCmupRepository.sumValeurTotaleByDepot(depot);
        }

        // ==================== TRANSFERTS ====================

        /**
         * Exécute un transfert de stock entre deux dépôts
         */
        public void executerTransfert(Long articleId, Long depotOrigineId, Long depotDestinationId,
                        BigDecimal quantite, String motif, String reference, Utilisateur utilisateur) {

                Article article = articleRepository.findById(articleId)
                                .orElseThrow(() -> new IllegalArgumentException("Article non trouvé: " + articleId));

                Depot depotOrigine = depotRepository.findById(depotOrigineId)
                                .orElseThrow(() -> new IllegalArgumentException("Dépôt d'origine non trouvé"));

                Depot depotDestination = depotRepository.findById(depotDestinationId)
                                .orElseThrow(() -> new IllegalArgumentException("Dépôt de destination non trouvé"));

                // Vérifier le stock disponible
                BigDecimal stockDisponible = getQuantiteStock(article, depotOrigine);
                if (stockDisponible.compareTo(quantite) < 0) {
                        throw new IllegalArgumentException("Stock insuffisant. Disponible: " + stockDisponible);
                }

                // Récupérer le coût unitaire (CMUP)
                BigDecimal coutUnitaire = valorisationService.calculerCoutCmup(article, depotOrigine);
                if (coutUnitaire == null || coutUnitaire.compareTo(BigDecimal.ZERO) == 0) {
                        coutUnitaire = BigDecimal.ONE; // Valeur par défaut
                }

                // Créer la sortie du dépôt d'origine
                SortieStockDTO sortieDTO = SortieStockDTO.builder()
                                .articleId(articleId)
                                .depotId(depotOrigineId)
                                .quantite(quantite)
                                .typeMouvement(TypeMouvement.TRANSFERT_SORTANT)
                                .referenceDocument(reference)
                                .commentaire("Transfert vers " + depotDestination.getNom() + ": " + motif)
                                .origine("transfert")
                                .origineId(null)
                                .build();

                enregistrerSortie(sortieDTO, utilisateur);

                // Récupérer un emplacement par défaut dans le dépôt destination
                Emplacement emplacementDestination = emplacementRepository.findByDepotIdDepot(depotDestinationId)
                                .stream()
                                .filter(Emplacement::getActif)
                                .findFirst()
                                .orElse(null);

                if (emplacementDestination == null) {
                        throw new IllegalArgumentException("Aucun emplacement actif dans le dépôt de destination");
                }

                // Créer l'entrée dans le dépôt de destination
                EntreeStockDTO entreeDTO = EntreeStockDTO.builder()
                                .articleId(articleId)
                                .depotId(depotDestinationId)
                                .emplacementId(emplacementDestination.getIdEmplacement())
                                .quantite(quantite)
                                .coutUnitaire(coutUnitaire)
                                .typeMouvement(TypeMouvement.TRANSFERT_ENTRANT)
                                .referenceDocument(reference)
                                .commentaire("Transfert depuis " + depotOrigine.getNom() + ": " + motif)
                                .origine("transfert")
                                .origineId(null)
                                .build();

                enregistrerEntree(entreeDTO, utilisateur);

                log.info("Transfert effectué: {} {} de {} - {} vers {}",
                                quantite, article.getUniteStock(), article.getCodeArticle(),
                                depotOrigine.getNom(), depotDestination.getNom());
        }

        // ==================== AJUSTEMENTS ====================

        /**
         * Enregistre un ajustement d'inventaire (écart entre stock théorique et
         * physique)
         */
        public MouvementStockValorise enregistrerAjustement(Long articleId, Long depotId,
                        BigDecimal quantitePhysique, String motif, String reference, Utilisateur utilisateur) {

                Article article = articleRepository.findById(articleId)
                                .orElseThrow(() -> new IllegalArgumentException("Article non trouvé: " + articleId));

                Depot depot = depotRepository.findById(depotId)
                                .orElseThrow(() -> new IllegalArgumentException("Dépôt non trouvé: " + depotId));

                // Récupérer le stock théorique actuel
                BigDecimal stockTheorique = getQuantiteStock(article, depot);

                // Calculer l'écart
                BigDecimal ecart = quantitePhysique.subtract(stockTheorique);

                if (ecart.compareTo(BigDecimal.ZERO) == 0) {
                        // Pas d'écart, pas de mouvement nécessaire
                        log.info("Ajustement sans écart pour {} dans {}", article.getCodeArticle(), depot.getNom());
                        return null;
                }

                // Récupérer le coût unitaire (CMUP)
                BigDecimal coutUnitaire = valorisationService.calculerCoutCmup(article, depot);
                if (coutUnitaire == null || coutUnitaire.compareTo(BigDecimal.ZERO) == 0) {
                        coutUnitaire = BigDecimal.ONE;
                }

                MouvementStockValorise mouvement;

                if (ecart.compareTo(BigDecimal.ZERO) > 0) {
                        // Ajustement positif (stock physique > stock théorique)
                        Emplacement emplacement = emplacementRepository.findByDepotIdDepot(depotId)
                                        .stream()
                                        .filter(Emplacement::getActif)
                                        .findFirst()
                                        .orElseThrow(() -> new IllegalArgumentException(
                                                        "Aucun emplacement actif dans le dépôt"));

                        EntreeStockDTO entreeDTO = EntreeStockDTO.builder()
                                        .articleId(articleId)
                                        .depotId(depotId)
                                        .emplacementId(emplacement.getIdEmplacement())
                                        .quantite(ecart.abs())
                                        .coutUnitaire(coutUnitaire)
                                        .typeMouvement(TypeMouvement.AJUSTEMENT_POSITIF)
                                        .referenceDocument(reference)
                                        .commentaire("Ajustement inventaire: " + motif + " (théo: " + stockTheorique
                                                        + ", phys: "
                                                        + quantitePhysique + ")")
                                        .origine("inventaire")
                                        .origineId(null)
                                        .build();

                        mouvement = enregistrerEntree(entreeDTO, utilisateur);

                } else {
                        // Ajustement négatif (stock physique < stock théorique)
                        SortieStockDTO sortieDTO = SortieStockDTO.builder()
                                        .articleId(articleId)
                                        .depotId(depotId)
                                        .quantite(ecart.abs())
                                        .typeMouvement(TypeMouvement.AJUSTEMENT_NEGATIF)
                                        .referenceDocument(reference)
                                        .commentaire("Ajustement inventaire: " + motif + " (théo: " + stockTheorique
                                                        + ", phys: "
                                                        + quantitePhysique + ")")
                                        .origine("inventaire")
                                        .origineId(null)
                                        .build();

                        mouvement = enregistrerSortie(sortieDTO, utilisateur);
                }

                log.info("Ajustement enregistré pour {} dans {}: écart de {} (théo: {}, phys: {})",
                                article.getCodeArticle(), depot.getNom(), ecart, stockTheorique, quantitePhysique);

                return mouvement;
        }

        // ==================== MÉTHODES PRIVÉES ====================

        private void verifierTracabiliteLot(Article article, String numeroLot) {
                if (article.getFamilleArticle() != null &&
                                Boolean.TRUE.equals(article.getFamilleArticle().getTracabiliteLotObligatoire()) &&
                                (numeroLot == null || numeroLot.trim().isEmpty())) {
                        throw new IllegalArgumentException(
                                        "Le numéro de lot est obligatoire pour l'article " + article.getCodeArticle());
                }
        }

        private void verifierDatePeremption(Article article, LocalDate datePeremption) {
                if (article.getFamilleArticle() != null) {
                        boolean dlcObligatoire = Boolean.TRUE.equals(article.getFamilleArticle().getDlcObligatoire());
                        boolean dluoObligatoire = Boolean.TRUE.equals(article.getFamilleArticle().getDluoObligatoire());

                        if ((dlcObligatoire || dluoObligatoire) && datePeremption == null) {
                                throw new IllegalArgumentException(
                                                "La date de péremption est obligatoire pour l'article "
                                                                + article.getCodeArticle());
                        }
                }
        }

        private LotArticle getOrCreateLot(String numeroLot, String numeroSerie,
                        LocalDate dateFabrication, LocalDate datePeremption, Utilisateur utilisateur) {

                if (numeroLot != null && !numeroLot.trim().isEmpty()) {
                        Optional<LotArticle> existingLot = lotArticleRepository.findByNumeroLot(numeroLot);
                        if (existingLot.isPresent()) {
                                return existingLot.get();
                        }
                }

                // Créer un nouveau lot
                LotArticle newLot = LotArticle.builder()
                                .numeroLot(numeroLot != null && !numeroLot.isEmpty() ? numeroLot : genererNumeroLot())
                                .numeroSerie(numeroSerie)
                                .dateFabrication(dateFabrication)
                                .dateReception(LocalDate.now())
                                .dlc(datePeremption)
                                .dluo(datePeremption)
                                .statut(StatutLot.ACTIF.name())
                                .createdBy(utilisateur)
                                .build();

                return lotArticleRepository.save(newLot);
        }

        private void mettreAJourStockPrincipal(Article article, Depot depot, Emplacement emplacement,
                        LotArticle lot, BigDecimal quantite, BigDecimal coutUnitaire, LocalDate datePeremption,
                        boolean isEntree) {

                if (lot == null) {
                        lot = getOrCreateLot(null, null, null, datePeremption, null);
                }

                Optional<Stock> existingStock = stockRepository.findByArticleAndDepotAndEmplacementAndLotArticle(
                                article, depot, emplacement, lot);

                if (existingStock.isPresent()) {
                        Stock stock = existingStock.get();
                        BigDecimal newQuantite = isEntree
                                        ? stock.getQuantiteDisponible().add(quantite)
                                        : stock.getQuantiteDisponible().subtract(quantite);

                        if (newQuantite.compareTo(BigDecimal.ZERO) < 0) {
                                newQuantite = BigDecimal.ZERO;
                        }

                        stock.setQuantiteDisponible(newQuantite);
                        if (coutUnitaire != null) {
                                stock.setCoutUnitaire(coutUnitaire);
                        }
                        stockRepository.save(stock);
                } else if (isEntree) {
                        Stock newStock = Stock.builder()
                                        .article(article)
                                        .depot(depot)
                                        .emplacement(emplacement)
                                        .lotArticle(lot)
                                        .quantiteDisponible(quantite)
                                        .quantiteReservee(BigDecimal.ZERO)
                                        .quantiteBloquee(BigDecimal.ZERO)
                                        .coutUnitaire(coutUnitaire != null ? coutUnitaire : BigDecimal.ZERO)
                                        .datePeremption(datePeremption)
                                        .dateEntree(LocalDate.now())
                                        .build();
                        stockRepository.save(newStock);
                }
        }

        private BigDecimal getQuantiteStock(Article article, Depot depot) {
                BigDecimal quantite = stockFifoRepository.sumQuantiteDisponible(article, depot);
                return quantite != null ? quantite : BigDecimal.ZERO;
        }

        private String genererNumeroMouvement(String prefix) {
                String prefixComplet = prefix + "-" + Year.now().getValue() + "-";
                Long maxNum = mouvementRepository.findMaxNumeroByPrefix(prefixComplet);
                if (maxNum == null) {
                        maxNum = 0L;
                }
                return prefixComplet + String.format("%06d", maxNum + 1);
        }

        private String genererNumeroLot() {
                return "LOT-" + LocalDate.now().toString().replace("-", "") + "-" +
                                String.format("%04d", (System.currentTimeMillis() % 10000));
        }

        private String buildCommentaireSortie(String commentaireOriginal, ResultatSortieDTO resultat) {
                StringBuilder sb = new StringBuilder();
                if (commentaireOriginal != null && !commentaireOriginal.isEmpty()) {
                        sb.append(commentaireOriginal).append(" | ");
                }
                sb.append("Lots utilisés: ");
                for (int i = 0; i < resultat.getDetailsLotsUtilises().size(); i++) {
                        ResultatSortieDTO.DetailSortieLotDTO detail = resultat.getDetailsLotsUtilises().get(i);
                        if (i > 0)
                                sb.append(", ");
                        sb.append(detail.getNumeroLot() != null ? detail.getNumeroLot() : "N/A")
                                        .append(" (").append(detail.getQuantitePrise()).append(")");
                }
                return sb.toString();
        }
}
