package itu.org.gestionstock.service.stock;

import itu.org.gestionstock.dto.stock.*;
import itu.org.gestionstock.model.article.Article;
import itu.org.gestionstock.model.article.LotArticle;
import itu.org.gestionstock.model.stock.*;
import itu.org.gestionstock.model.stock.enums.MethodeValorisation;
import itu.org.gestionstock.repository.stock.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Service de valorisation du stock
 * Implémente les méthodes FIFO, LIFO, CMUP (CUMP) et FEFO
 * Selon le cahier des charges :
 * - FIFO / CUMP (coût moyen pondéré)
 * - Allocation FIFO/FEFO selon nature produit (périssables → FEFO)
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ValorisationStockService {

    private final StockFifoRepository stockFifoRepository;
    private final StockCmupRepository stockCmupRepository;
    private final ValorisationStockRepository valorisationStockRepository;

    /**
     * Calcule le coût unitaire selon la méthode de valorisation configurée pour
     * l'article
     */
    public BigDecimal calculerCoutUnitaire(Article article, Depot depot) {
        MethodeValorisation methode = getMethodeValorisation(article);
        return calculerCoutUnitaire(article, depot, methode);
    }

    /**
     * Calcule le coût unitaire selon une méthode spécifique
     */
    public BigDecimal calculerCoutUnitaire(Article article, Depot depot, MethodeValorisation methode) {
        switch (methode) {
            case FIFO:
                return calculerCoutFifo(article, depot);
            case LIFO:
                return calculerCoutLifo(article, depot);
            case CMUP:
                return calculerCoutCmup(article, depot);
            case FEFO:
                return calculerCoutFefo(article, depot);
            default:
                return calculerCoutFifo(article, depot);
        }
    }

    /**
     * FIFO : Retourne le coût du lot le plus ancien
     */
    public BigDecimal calculerCoutFifo(Article article, Depot depot) {
        BigDecimal cout = stockFifoRepository.findCoutFifo(article, depot);
        return cout != null ? cout : BigDecimal.ZERO;
    }

    /**
     * LIFO : Retourne le coût du lot le plus récent
     */
    public BigDecimal calculerCoutLifo(Article article, Depot depot) {
        BigDecimal cout = stockFifoRepository.findCoutLifo(article, depot);
        return cout != null ? cout : BigDecimal.ZERO;
    }

    /**
     * CMUP : Retourne le coût moyen pondéré
     */
    public BigDecimal calculerCoutCmup(Article article, Depot depot) {
        Optional<StockCmup> stockCmup = stockCmupRepository.findByArticleAndDepot(article, depot);
        return stockCmup.map(StockCmup::getCmupActuel).orElse(BigDecimal.ZERO);
    }

    /**
     * FEFO : Retourne le coût du lot avec la date de péremption la plus proche
     */
    public BigDecimal calculerCoutFefo(Article article, Depot depot) {
        List<StockFifo> lotsFefo = stockFifoRepository.findDisponibleFefo(article, depot);
        if (!lotsFefo.isEmpty()) {
            return lotsFefo.get(0).getCoutUnitaire();
        }
        return calculerCoutFifo(article, depot);
    }

    /**
     * Calcule la valeur totale du stock selon différentes méthodes
     */
    public ValorisationDTO calculerValorisationComplete(Article article, Depot depot) {
        BigDecimal quantite = stockFifoRepository.sumQuantiteDisponible(article, depot);
        if (quantite == null) {
            quantite = BigDecimal.ZERO;
        }

        BigDecimal coutFifo = calculerCoutFifo(article, depot);
        BigDecimal coutLifo = calculerCoutLifo(article, depot);
        BigDecimal coutCmup = calculerCoutCmup(article, depot);

        BigDecimal valeurFifo = calculerValeurStockFifo(article, depot);
        BigDecimal valeurLifo = calculerValeurStockLifo(article, depot);
        BigDecimal valeurCmup = quantite.multiply(coutCmup);

        MethodeValorisation methode = getMethodeValorisation(article);

        BigDecimal coutEffectif;
        BigDecimal valeurEffective;
        switch (methode) {
            case FIFO:
            case FEFO:
                coutEffectif = coutFifo;
                valeurEffective = valeurFifo;
                break;
            case LIFO:
                coutEffectif = coutLifo;
                valeurEffective = valeurLifo;
                break;
            case CMUP:
            default:
                coutEffectif = coutCmup;
                valeurEffective = valeurCmup;
                break;
        }

        // Calculer les écarts
        BigDecimal ecartFifoVsCmup = valeurFifo.subtract(valeurCmup);
        BigDecimal ecartLifoVsCmup = valeurLifo.subtract(valeurCmup);

        // Vérifier les lots expirés
        List<StockFifo> lotsExpires = stockFifoRepository.findLotsExpires(depot, LocalDate.now());
        int nombreLotsExpires = (int) lotsExpires.stream()
                .filter(l -> l.getArticle().equals(article))
                .count();

        // Vérifier les seuils
        Boolean estEnRupture = quantite.compareTo(BigDecimal.ZERO) <= 0;
        Boolean estSousSeuilReappro = article.getSeuilReappro() != null &&
                quantite.compareTo(article.getSeuilReappro()) <= 0;

        // Dernier mouvement
        Optional<StockCmup> stockCmup = stockCmupRepository.findByArticleAndDepot(article, depot);

        return ValorisationDTO.builder()
                .articleId(article.getIdArticle())
                .codeArticle(article.getCodeArticle())
                .designationArticle(article.getDesignation())
                .uniteStock(article.getUniteStock())
                .depotId(depot.getIdDepot())
                .nomDepot(depot.getNom())
                .quantiteTotale(quantite)
                .coutFifo(coutFifo)
                .coutLifo(coutLifo)
                .coutCmup(coutCmup)
                .valeurFifo(valeurFifo)
                .valeurLifo(valeurLifo)
                .valeurCmup(valeurCmup)
                .methodeValorisation(methode)
                .coutEffectif(coutEffectif)
                .valeurEffective(valeurEffective)
                .dernierCoutEntree(stockCmup.map(StockCmup::getDernierCoutEntree).orElse(null))
                .dateDernierMouvement(stockCmup.map(StockCmup::getDateDernierMouvement).orElse(null))
                .estEnRupture(estEnRupture)
                .estSousSeuilReappro(estSousSeuilReappro)
                .aLotsExpires(nombreLotsExpires > 0)
                .nombreLotsExpires(nombreLotsExpires)
                .ecartFifoVsCmup(ecartFifoVsCmup)
                .ecartLifoVsCmup(ecartLifoVsCmup)
                .build();
    }

    /**
     * Calcule la valeur du stock selon FIFO (somme des valeurs restantes de chaque
     * lot)
     */
    public BigDecimal calculerValeurStockFifo(Article article, Depot depot) {
        BigDecimal valeur = stockFifoRepository.sumValeurStock(article, depot);
        return valeur != null ? valeur : BigDecimal.ZERO;
    }

    /**
     * Calcule la valeur du stock selon LIFO
     * (utilise les coûts des lots les plus récents pour valoriser)
     */
    public BigDecimal calculerValeurStockLifo(Article article, Depot depot) {
        List<StockFifo> lotsLifo = stockFifoRepository.findDisponibleLifo(article, depot);
        BigDecimal valeurTotale = BigDecimal.ZERO;
        for (StockFifo lot : lotsLifo) {
            valeurTotale = valeurTotale.add(lot.getQuantiteRestante().multiply(lot.getCoutUnitaire()));
        }
        return valeurTotale;
    }

    /**
     * Récupère la méthode de valorisation configurée pour l'article (via sa
     * famille)
     */
    public MethodeValorisation getMethodeValorisation(Article article) {
        if (article.getFamilleArticle() != null && article.getFamilleArticle().getMethodeValorisation() != null) {
            return MethodeValorisation.fromCode(article.getFamilleArticle().getMethodeValorisation());
        }
        return MethodeValorisation.FIFO; // Par défaut
    }

    /**
     * Met à jour les tables FIFO et CMUP après une entrée de stock
     */
    public void enregistrerEntree(Article article, Depot depot, Emplacement emplacement,
            LotArticle lot, BigDecimal quantite, BigDecimal coutUnitaire,
            String referenceEntree, LocalDate datePeremption) {

        // 1. Créer l'entrée dans la table FIFO
        Long nouvelOrdreFifo = stockFifoRepository.findMaxOrdreFifo() + 1;

        StockFifo stockFifo = StockFifo.builder()
                .article(article)
                .depot(depot)
                .emplacement(emplacement)
                .lotArticle(lot)
                .referenceEntree(referenceEntree)
                .dateEntree(LocalDateTime.now())
                .datePeremption(datePeremption)
                .quantiteInitiale(quantite)
                .quantiteRestante(quantite)
                .coutUnitaire(coutUnitaire)
                .valeurRestante(quantite.multiply(coutUnitaire))
                .estEpuise(false)
                .ordreFifo(nouvelOrdreFifo)
                .build();

        stockFifoRepository.save(stockFifo);
        log.info("Entrée FIFO créée: {} unités de {} à {} MGA", quantite, article.getCodeArticle(), coutUnitaire);

        // 2. Mettre à jour le CMUP
        Optional<StockCmup> existingCmup = stockCmupRepository.findByArticleAndDepot(article, depot);
        StockCmup stockCmup;

        if (existingCmup.isPresent()) {
            stockCmup = existingCmup.get();
            stockCmup.recalculerCmupEntree(quantite, coutUnitaire);
        } else {
            stockCmup = StockCmup.builder()
                    .article(article)
                    .depot(depot)
                    .quantiteTotale(quantite)
                    .valeurTotale(quantite.multiply(coutUnitaire))
                    .cmupActuel(coutUnitaire)
                    .dernierCoutEntree(coutUnitaire)
                    .dateDernierMouvement(LocalDateTime.now())
                    .build();
        }

        stockCmupRepository.save(stockCmup);
        log.info("CMUP mis à jour: nouveau CMUP = {} pour {}", stockCmup.getCmupActuel(), article.getCodeArticle());
    }

    /**
     * Effectue une sortie de stock selon la méthode de valorisation configurée
     * Retourne le détail des lots utilisés et le coût moyen de sortie
     */
    public ResultatSortieDTO effectuerSortie(Article article, Depot depot, BigDecimal quantiteDemandee) {
        MethodeValorisation methode = getMethodeValorisation(article);
        return effectuerSortie(article, depot, quantiteDemandee, methode);
    }

    /**
     * Effectue une sortie de stock selon une méthode spécifique
     */
    public ResultatSortieDTO effectuerSortie(Article article, Depot depot, BigDecimal quantiteDemandee,
            MethodeValorisation methode) {
        // Vérifier la disponibilité
        BigDecimal stockDisponible = stockFifoRepository.sumQuantiteDisponible(article, depot);
        if (stockDisponible == null || stockDisponible.compareTo(quantiteDemandee) < 0) {
            return ResultatSortieDTO.builder()
                    .success(false)
                    .message("Stock insuffisant. Disponible: " + (stockDisponible != null ? stockDisponible : 0) +
                            ", Demandé: " + quantiteDemandee)
                    .build();
        }

        // Récupérer les lots selon la méthode
        List<StockFifo> lots;
        switch (methode) {
            case LIFO:
                lots = stockFifoRepository.findDisponibleLifo(article, depot);
                break;
            case FEFO:
                lots = stockFifoRepository.findDisponibleFefo(article, depot);
                break;
            case FIFO:
            case CMUP:
            default:
                lots = stockFifoRepository.findDisponibleFifo(article, depot);
                break;
        }

        BigDecimal quantiteRestantAPreleyer = quantiteDemandee;
        BigDecimal valeurTotaleSortie = BigDecimal.ZERO;
        List<ResultatSortieDTO.DetailSortieLotDTO> detailsLots = new ArrayList<>();

        // Prélever les lots selon la méthode
        for (StockFifo lot : lots) {
            if (quantiteRestantAPreleyer.compareTo(BigDecimal.ZERO) <= 0) {
                break;
            }

            BigDecimal quantiteAPreleyer = lot.getQuantiteRestante().min(quantiteRestantAPreleyer);
            BigDecimal valeurPrelevee;

            // Pour CMUP, on utilise le coût moyen au lieu du coût du lot
            if (methode == MethodeValorisation.CMUP) {
                BigDecimal cmup = calculerCoutCmup(article, depot);
                valeurPrelevee = quantiteAPreleyer.multiply(cmup);
            } else {
                valeurPrelevee = quantiteAPreleyer.multiply(lot.getCoutUnitaire());
            }

            // Mettre à jour le lot
            lot.setQuantiteRestante(lot.getQuantiteRestante().subtract(quantiteAPreleyer));
            lot.setValeurRestante(lot.getQuantiteRestante().multiply(lot.getCoutUnitaire()));
            if (lot.getQuantiteRestante().compareTo(BigDecimal.ZERO) <= 0) {
                lot.setEstEpuise(true);
            }
            stockFifoRepository.save(lot);

            // Enregistrer le détail
            detailsLots.add(ResultatSortieDTO.DetailSortieLotDTO.builder()
                    .numeroLot(lot.getLotArticle() != null ? lot.getLotArticle().getNumeroLot() : null)
                    .quantitePrise(quantiteAPreleyer)
                    .coutUnitaire(lot.getCoutUnitaire())
                    .valeur(valeurPrelevee)
                    .quantiteRestanteApres(lot.getQuantiteRestante())
                    .build());

            quantiteRestantAPreleyer = quantiteRestantAPreleyer.subtract(quantiteAPreleyer);
            valeurTotaleSortie = valeurTotaleSortie.add(valeurPrelevee);
        }

        // Mettre à jour le CMUP
        Optional<StockCmup> stockCmup = stockCmupRepository.findByArticleAndDepot(article, depot);
        if (stockCmup.isPresent()) {
            stockCmup.get().mettreAJourSortie(quantiteDemandee);
            stockCmupRepository.save(stockCmup.get());
        }

        // Calculer le coût moyen de sortie
        BigDecimal coutMoyenSortie = quantiteDemandee.compareTo(BigDecimal.ZERO) > 0
                ? valeurTotaleSortie.divide(quantiteDemandee, 4, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        log.info("Sortie effectuée: {} unités de {} - Valeur: {} MGA (méthode: {})",
                quantiteDemandee, article.getCodeArticle(), valeurTotaleSortie, methode);

        return ResultatSortieDTO.builder()
                .success(true)
                .message("Sortie effectuée avec succès")
                .quantiteSortie(quantiteDemandee)
                .coutMoyen(coutMoyenSortie)
                .valeurTotale(valeurTotaleSortie)
                .detailsLotsUtilises(detailsLots)
                .build();
    }

    /**
     * Clôture mensuelle : gèle les coûts pour la période
     */
    public void cloturerPeriode(String periode, Depot depot) {
        if (valorisationStockRepository.isPeriodeCloturee(periode)) {
            throw new IllegalStateException("La période " + periode + " est déjà clôturée");
        }

        // Créer un snapshot de valorisation pour tous les articles du dépôt
        List<StockCmup> stocksCmup = stockCmupRepository.findByDepot(depot);

        for (StockCmup stockCmup : stocksCmup) {
            ValorisationStock valorisation = ValorisationStock.builder()
                    .article(stockCmup.getArticle())
                    .depot(depot)
                    .dateValorisation(LocalDate.now())
                    .methodeValorisation(getMethodeValorisation(stockCmup.getArticle()))
                    .quantiteStock(stockCmup.getQuantiteTotale())
                    .coutUnitaire(stockCmup.getCmupActuel())
                    .valeurStock(stockCmup.getValeurTotale())
                    .coutMoyenPondere(stockCmup.getCmupActuel())
                    .coutFifo(calculerCoutFifo(stockCmup.getArticle(), depot))
                    .coutLifo(calculerCoutLifo(stockCmup.getArticle(), depot))
                    .estCloture(true)
                    .periodeCloture(periode)
                    .build();

            valorisationStockRepository.save(valorisation);
        }

        log.info("Période {} clôturée pour le dépôt {}", periode, depot.getNom());
    }

    /**
     * Obtient les lots proches de l'expiration pour alertes
     */
    public List<StockFifo> getLotsProchesExpiration(Depot depot, int joursAvantExpiration) {
        LocalDate dateActuelle = LocalDate.now();
        LocalDate dateLimite = dateActuelle.plusDays(joursAvantExpiration);
        return stockFifoRepository.findLotsProchesExpiration(depot, dateActuelle, dateLimite);
    }

    /**
     * Bloque automatiquement les lots expirés
     */
    public int bloquerLotsExpires(Depot depot) {
        List<StockFifo> lotsExpires = stockFifoRepository.findLotsExpires(depot, LocalDate.now());
        int compteur = 0;

        for (StockFifo lot : lotsExpires) {
            if (lot.getLotArticle() != null) {
                lot.getLotArticle().setStatut("EXPIRE");
                compteur++;
            }
        }

        log.info("{} lots expirés bloqués pour le dépôt {}", compteur, depot.getNom());
        return compteur;
    }
}
