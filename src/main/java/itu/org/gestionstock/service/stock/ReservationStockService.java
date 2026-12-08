package itu.org.gestionstock.service.stock;

import itu.org.gestionstock.dto.stock.ReservationStockDTO;
import itu.org.gestionstock.model.stock.ReservationStock;
import itu.org.gestionstock.model.stock.StockFifo;
import itu.org.gestionstock.model.stock.StockCmup;
import itu.org.gestionstock.model.stock.Depot;
import itu.org.gestionstock.model.stock.enums.StatutReservation;
import itu.org.gestionstock.model.article.Article;
import itu.org.gestionstock.model.article.FamilleArticle;
import itu.org.gestionstock.model.vente.CommandeClient;
import itu.org.gestionstock.model.vente.LigneCommandeClient;
import itu.org.gestionstock.repository.stock.ReservationStockRepository;
import itu.org.gestionstock.repository.stock.StockFifoRepository;
import itu.org.gestionstock.repository.stock.StockCmupRepository;
import itu.org.gestionstock.repository.stock.DepotRepository;
import itu.org.gestionstock.repository.article.ArticleRepository;
import itu.org.gestionstock.repository.vente.CommandeClientRepository;
import itu.org.gestionstock.repository.vente.LigneCommandeClientRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Service de gestion des réservations de stock
 * Implémente l'allocation FIFO/FEFO selon le type de produit
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class ReservationStockService {

    private final ReservationStockRepository reservationStockRepository;
    private final StockFifoRepository stockFifoRepository;
    private final StockCmupRepository stockCmupRepository;
    private final DepotRepository depotRepository;
    private final ArticleRepository articleRepository;
    private final CommandeClientRepository commandeClientRepository;
    private final LigneCommandeClientRepository ligneCommandeClientRepository;

    @Value("${stock.reservation.duree-defaut-jours:7}")
    private int dureeReservationDefaut;

    @Value("${stock.reservation.auto-expiration:true}")
    private boolean autoExpiration;

    // ==================== MÉTHODES DE RECHERCHE ====================

    public List<ReservationStock> findAll() {
        return reservationStockRepository.findAll();
    }

    public Optional<ReservationStock> findById(Long id) {
        return reservationStockRepository.findById(id);
    }

    public List<ReservationStock> findByArticle(Article article) {
        return reservationStockRepository.findByArticle(article);
    }

    public List<ReservationStock> findByArticleId(Long articleId) {
        return reservationStockRepository.findByArticleIdArticle(articleId);
    }

    public List<ReservationStock> findByDepot(Depot depot) {
        return reservationStockRepository.findByDepot(depot);
    }

    public List<ReservationStock> findByDepotId(Long depotId) {
        return reservationStockRepository.findByDepotIdDepot(depotId);
    }

    public List<ReservationStock> findByCommande(CommandeClient commande) {
        return reservationStockRepository.findByCommande(commande);
    }

    public List<ReservationStock> findByCommandeId(Long commandeId) {
        return reservationStockRepository.findByCommandeIdCommandeClient(commandeId);
    }

    public List<ReservationStock> findByStatut(StatutReservation statut) {
        return reservationStockRepository.findByStatut(statut);
    }

    public List<ReservationStock> findReservationsActives() {
        return reservationStockRepository.findByStatut(StatutReservation.ACTIVE);
    }

    public List<ReservationStock> findReservationsExpirees(LocalDate date, StatutReservation statut) {
        return reservationStockRepository.findByStatutAndDateExpirationBefore(statut, date);
    }

    // ==================== VÉRIFICATION DE DISPONIBILITÉ ====================

    /**
     * Vérifie si la quantité demandée est disponible (stock - réservations)
     */
    public boolean verifierDisponibilite(Long articleId, Long depotId, BigDecimal quantiteDemandee) {
        BigDecimal stockDisponible = getStockDisponibleNet(articleId, depotId);
        return stockDisponible.compareTo(quantiteDemandee) >= 0;
    }

    /**
     * Retourne le stock disponible net (stock total - réservations actives)
     */
    public BigDecimal getStockDisponibleNet(Long articleId, Long depotId) {
        // Stock total
        BigDecimal stockTotal = stockCmupRepository.findByArticleIdArticleAndDepotIdDepot(articleId, depotId)
                .map(StockCmup::getQuantiteTotale)
                .orElse(BigDecimal.ZERO);

        // Réservations actives
        BigDecimal quantiteReservee = getQuantiteReservee(articleId, depotId);

        return stockTotal.subtract(quantiteReservee);
    }

    /**
     * Retourne la quantité totale réservée pour un article/dépôt
     */
    public BigDecimal getQuantiteReservee(Long articleId, Long depotId) {
        // Utiliser la méthode optimisée du repository si dépôt spécifié
        if (depotId != null) {
            return reservationStockRepository.sumQuantiteReserveeByArticleAndDepot(articleId, depotId);
        }

        // Sinon, calcul manuel sur toutes les réservations
        List<ReservationStock> reservations = reservationStockRepository
                .findByArticleIdArticle(articleId);

        return reservations.stream()
                .filter(r -> r.getStatut() == StatutReservation.ACTIVE ||
                        r.getStatut() == StatutReservation.CONFIRMEE)
                .map(ReservationStock::getQuantite)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    // ==================== CRÉATION DE RÉSERVATION ====================

    /**
     * Crée une nouvelle réservation avec allocation automatique FIFO/FEFO
     */
    public ReservationStock creerReservation(ReservationStockDTO dto) {
        // Validation
        Article article = articleRepository.findById(dto.getArticleId())
                .orElseThrow(() -> new RuntimeException("Article non trouvé: " + dto.getArticleId()));

        Depot depot = depotRepository.findById(dto.getDepotId())
                .orElseThrow(() -> new RuntimeException("Dépôt non trouvé: " + dto.getDepotId()));

        // Vérifier la disponibilité
        if (!verifierDisponibilite(dto.getArticleId(), dto.getDepotId(), dto.getQuantiteDemandee())) {
            BigDecimal disponible = getStockDisponibleNet(dto.getArticleId(), dto.getDepotId());
            throw new RuntimeException(String.format(
                    "Stock insuffisant. Demandé: %s, Disponible: %s",
                    dto.getQuantiteDemandee(), disponible));
        }

        // Déterminer la méthode d'allocation
        boolean utiliserFefo = determinerMethodeAllocation(article);

        // Vérifier les lots disponibles (FIFO ou FEFO)
        if (Boolean.TRUE.equals(dto.getAllocationAutomatique())) {
            verifierAllocationLots(article, depot, dto.getQuantiteDemandee(), utiliserFefo);
        }

        // Créer la réservation
        ReservationStock reservation = ReservationStock.builder()
                .article(article)
                .depot(depot)
                .quantite(dto.getQuantiteDemandee())
                .dateReservation(LocalDate.now())
                .dateExpiration(dto.getDateExpiration() != null ? dto.getDateExpiration()
                        : LocalDate.now().plusDays(dureeReservationDefaut))
                .statut(StatutReservation.ACTIVE)
                .priorite(dto.getPriorite() != null ? dto.getPriorite() : 2)
                .methodeAllocation(utiliserFefo ? itu.org.gestionstock.model.stock.enums.MethodeValorisation.FEFO
                        : itu.org.gestionstock.model.stock.enums.MethodeValorisation.FIFO)
                .numeroLotForce(dto.getNumeroLotForce())
                .build();

        // Associer à la commande si spécifié
        if (dto.getCommandeClientId() != null) {
            CommandeClient commande = commandeClientRepository.findById(dto.getCommandeClientId())
                    .orElseThrow(() -> new RuntimeException("Commande non trouvée"));
            reservation.setCommande(commande);
        }

        if (dto.getLigneCommandeId() != null) {
            LigneCommandeClient ligne = ligneCommandeClientRepository.findById(dto.getLigneCommandeId())
                    .orElseThrow(() -> new RuntimeException("Ligne commande non trouvée"));
            reservation.setLigneCommande(ligne);
        }

        log.info("Réservation créée: article={}, dépôt={}, quantité={}",
                article.getCodeArticle(), depot.getNom(), dto.getQuantiteDemandee());

        return reservationStockRepository.save(reservation);
    }

    /**
     * Détermine si on doit utiliser FEFO (pour produits périssables) ou FIFO
     */
    private boolean determinerMethodeAllocation(Article article) {
        if (article.getFamilleArticle() == null) {
            return false; // FIFO par défaut
        }

        FamilleArticle famille = article.getFamilleArticle();

        // Utiliser FEFO si gestion DLC/DLUO activée
        if (Boolean.TRUE.equals(famille.getDlcObligatoire()) ||
                Boolean.TRUE.equals(famille.getDluoObligatoire())) {
            return true;
        }

        // Ou si méthode valorisation = FEFO
        String methode = famille.getMethodeValorisation();
        return "FEFO".equals(methode);
    }

    /**
     * Vérifie que les lots disponibles peuvent satisfaire la quantité demandée
     */
    private void verifierAllocationLots(Article article, Depot depot,
            BigDecimal quantiteDemandee, boolean utiliserFefo) {

        List<StockFifo> lots;
        if (utiliserFefo) {
            // FEFO: trier par date de péremption
            lots = stockFifoRepository.findLotsDisponiblesFefo(
                    article.getIdArticle(), depot.getIdDepot());
        } else {
            // FIFO: trier par ordre d'entrée
            lots = stockFifoRepository.findLotsDisponiblesFifo(
                    article.getIdArticle(), depot.getIdDepot());
        }

        BigDecimal quantiteAllouable = lots.stream()
                .filter(lot -> !Boolean.TRUE.equals(lot.getEstEpuise()))
                .filter(lot -> lot.getQuantiteRestante() != null &&
                        lot.getQuantiteRestante().compareTo(BigDecimal.ZERO) > 0)
                .map(StockFifo::getQuantiteRestante)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (quantiteAllouable.compareTo(quantiteDemandee) < 0) {
            log.warn("Quantité allouable insuffisante: demandé={}, allouable={}",
                    quantiteDemandee, quantiteAllouable);
        }
    }

    // ==================== RÉSERVATION À LA COMMANDE ====================

    /**
     * Réserve le stock pour toutes les lignes d'une commande client
     */
    public List<ReservationStock> reserverPourCommande(Long commandeId, Long depotId) {
        // Vérifier que la commande et le dépôt existent
        if (!commandeClientRepository.existsById(commandeId)) {
            throw new RuntimeException("Commande non trouvée: " + commandeId);
        }
        if (!depotRepository.existsById(depotId)) {
            throw new RuntimeException("Dépôt non trouvé: " + depotId);
        }

        List<ReservationStock> reservations = new ArrayList<>();

        // Récupérer les lignes de commande via le repository
        List<LigneCommandeClient> lignes = ligneCommandeClientRepository.findByCommandeIdCommandeClient(commandeId);

        for (LigneCommandeClient ligne : lignes) {
            try {
                ReservationStockDTO dto = ReservationStockDTO.builder()
                        .articleId(ligne.getArticle().getIdArticle())
                        .depotId(depotId)
                        .commandeClientId(commandeId)
                        .ligneCommandeId(ligne.getIdLigneCommandeClient())
                        .quantiteDemandee(ligne.getQuantiteCommandee())
                        .allocationAutomatique(true)
                        .build();

                ReservationStock reservation = creerReservation(dto);
                reservations.add(reservation);
            } catch (Exception e) {
                log.error("Échec réservation pour ligne {}: {}",
                        ligne.getIdLigneCommandeClient(), e.getMessage());
                // Continuer avec les autres lignes ou rollback selon config
            }
        }

        return reservations;
    }

    // ==================== MÉTHODES POUR LES CONTRÔLEURS ====================

    /**
     * Réserve le stock pour un article lors de la validation d'une commande
     */
    public ReservationStock reserver(CommandeClient commande, Article article, BigDecimal quantite) {
        // Trouver le premier dépôt disponible
        Depot depot = depotRepository.findAll().stream()
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Aucun dépôt trouvé"));

        ReservationStockDTO dto = ReservationStockDTO.builder()
                .articleId(article.getIdArticle())
                .depotId(depot.getIdDepot())
                .commandeClientId(commande.getIdCommandeClient())
                .quantiteDemandee(quantite)
                .allocationAutomatique(true)
                .build();

        return creerReservation(dto);
    }

    /**
     * Vérifie la disponibilité d'un article (sans spécifier le dépôt)
     */
    public boolean verifierDisponibilite(Long articleId, BigDecimal quantiteDemandee) {
        BigDecimal stockDisponible = getStockDisponible(articleId);
        return stockDisponible.compareTo(quantiteDemandee) >= 0;
    }

    /**
     * Retourne le stock disponible total pour un article (tous dépôts confondus)
     */
    public BigDecimal getStockDisponible(Long articleId) {
        // Stock total - utiliser la méthode du repository avec Article
        Article article = articleRepository.findById(articleId).orElse(null);
        if (article == null) {
            return BigDecimal.ZERO;
        }

        BigDecimal stockTotal = stockCmupRepository.sumQuantiteTotaleByArticle(article);

        // Réservations actives
        BigDecimal quantiteReservee = getQuantiteReservee(articleId, null);

        return stockTotal.subtract(quantiteReservee);
    }

    /**
     * Consomme une réservation lors de la livraison
     */
    public void consommerReservation(Long commandeId, Long articleId, BigDecimal quantite) {
        List<ReservationStock> reservations = reservationStockRepository
                .findByCommandeIdCommandeClient(commandeId);

        BigDecimal quantiteRestante = quantite;
        for (ReservationStock reservation : reservations) {
            if (reservation.getArticle().getIdArticle().equals(articleId)
                    && reservation.getStatut() == StatutReservation.ACTIVE) {

                if (quantiteRestante.compareTo(BigDecimal.ZERO) <= 0)
                    break;

                if (reservation.getQuantite().compareTo(quantiteRestante) <= 0) {
                    // Consommer toute la réservation
                    reservation.consommer();
                    quantiteRestante = quantiteRestante.subtract(reservation.getQuantite());
                } else {
                    // Consommation partielle
                    reservation.setQuantite(reservation.getQuantite().subtract(quantiteRestante));
                    quantiteRestante = BigDecimal.ZERO;
                }
                reservationStockRepository.save(reservation);
            }
        }
    }

    // ==================== LIBÉRATION ET CONSOMMATION ====================

    /**
     * Libère une réservation (annulation)
     */
    public void libererReservation(Long reservationId) {
        ReservationStock reservation = reservationStockRepository.findById(reservationId)
                .orElseThrow(() -> new RuntimeException("Réservation non trouvée"));

        reservation.liberer();
        reservationStockRepository.save(reservation);

        log.info("Réservation {} libérée", reservationId);
    }

    /**
     * Marque une réservation comme consommée (après sortie de stock)
     */
    public void consommerReservation(Long reservationId) {
        ReservationStock reservation = reservationStockRepository.findById(reservationId)
                .orElseThrow(() -> new RuntimeException("Réservation non trouvée"));

        reservation.consommer();
        reservationStockRepository.save(reservation);

        log.info("Réservation {} consommée", reservationId);
    }

    /**
     * Libère toutes les réservations d'une commande
     */
    public void libererReservationsCommande(Long commandeId) {
        List<ReservationStock> reservations = findByCommandeId(commandeId);
        for (ReservationStock reservation : reservations) {
            if (reservation.getStatut() == StatutReservation.ACTIVE) {
                libererReservation(reservation.getIdReservationStock());
            }
        }
    }

    // ==================== EXPIRATION AUTOMATIQUE ====================

    /**
     * Tâche planifiée pour expirer les réservations dépassées
     * Exécutée tous les jours à 1h du matin
     */
    @Scheduled(cron = "0 0 1 * * *")
    public void expirerReservationsDepassees() {
        if (!autoExpiration) {
            return;
        }

        List<ReservationStock> reservationsExpirees = reservationStockRepository
                .findReservationsExpirees(LocalDate.now());

        for (ReservationStock reservation : reservationsExpirees) {
            reservation.expirer();
            reservationStockRepository.save(reservation);

            log.info("Réservation {} expirée automatiquement (article: {}, dépôt: {})",
                    reservation.getIdReservationStock(),
                    reservation.getArticle().getCodeArticle(),
                    reservation.getDepot().getNom());
        }

        if (!reservationsExpirees.isEmpty()) {
            log.info("{} réservations expirées automatiquement", reservationsExpirees.size());
        }
    }

    // ==================== CRUD DE BASE ====================

    public ReservationStock save(ReservationStock reservationStock) {
        return reservationStockRepository.save(reservationStock);
    }

    public void deleteById(Long id) {
        reservationStockRepository.deleteById(id);
    }
}
