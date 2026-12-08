package itu.org.gestionstock.service.vente;

import itu.org.gestionstock.dto.vente.ArticleVenteDTO;
import itu.org.gestionstock.model.article.Article;
import itu.org.gestionstock.model.stock.Depot;
import itu.org.gestionstock.model.stock.Stock;
import itu.org.gestionstock.repository.article.ArticleRepository;
import itu.org.gestionstock.repository.stock.DepotRepository;
import itu.org.gestionstock.repository.stock.StockRepository;
import itu.org.gestionstock.service.stock.ValorisationStockService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Service pour gérer les articles dans le contexte de la vente
 * Intègre la valorisation du stock pour déterminer les prix de vente
 * 
 * Le prix de vente peut être:
 * 1. Le prix défini manuellement dans l'article (prixVente)
 * 2. Ou calculé à partir du coût valorisé + marge
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class ArticleVenteService {

    private final ArticleRepository articleRepository;
    private final StockRepository stockRepository;
    private final DepotRepository depotRepository;
    private final ValorisationStockService valorisationService;

    // Taux de TVA par défaut (20%)
    private static final BigDecimal TAUX_TVA_DEFAULT = new BigDecimal("20");
    // Marge par défaut (30%)
    private static final BigDecimal TAUX_MARGE_DEFAULT = new BigDecimal("30");

    /**
     * Récupère tous les articles actifs avec leur prix de vente et stock disponible
     */
    public List<ArticleVenteDTO> findAllArticlesDisponibles() {
        List<Article> articles = articleRepository.findByActifTrue();
        return articles.stream()
                .map(article -> {
                    try {
                        return convertToArticleVenteDTO(article);
                    } catch (Exception e) {
                        log.warn("Erreur lors de la conversion de l'article {}: {}",
                                article.getCodeArticle(), e.getMessage());
                        // Retourner un DTO basique en cas d'erreur
                        return ArticleVenteDTO.builder()
                                .idArticle(article.getIdArticle())
                                .codeArticle(article.getCodeArticle())
                                .designation(article.getDesignation())
                                .unite(article.getUniteVente() != null ? article.getUniteVente()
                                        : article.getUniteStock())
                                .stockDisponible(BigDecimal.ZERO)
                                .coutValorise(article.getPrixAchat() != null ? article.getPrixAchat() : BigDecimal.ZERO)
                                .prixVenteHT(article.getPrixVente() != null ? article.getPrixVente() : BigDecimal.ZERO)
                                .prixVenteTTC(article.getPrixVente() != null ? article.getPrixVente() : BigDecimal.ZERO)
                                .tauxTVA(TAUX_TVA_DEFAULT)
                                .tauxMarge(TAUX_MARGE_DEFAULT)
                                .disponible(false)
                                .enRupture(true)
                                .build();
                    }
                })
                .collect(Collectors.toList());
    }

    /**
     * Récupère tous les articles actifs avec stock disponible
     */
    public List<ArticleVenteDTO> findArticlesEnStock() {
        List<Article> articles = articleRepository.findByActifTrue();
        return articles.stream()
                .map(this::convertToArticleVenteDTO)
                .filter(dto -> dto.getStockDisponible() != null
                        && dto.getStockDisponible().compareTo(BigDecimal.ZERO) > 0)
                .collect(Collectors.toList());
    }

    /**
     * Récupère un article avec son prix de vente valorisé
     */
    public Optional<ArticleVenteDTO> findArticleVenteById(Long articleId) {
        return articleRepository.findById(articleId)
                .map(this::convertToArticleVenteDTO);
    }

    /**
     * Convertit un Article en ArticleVenteDTO avec valorisation
     */
    private ArticleVenteDTO convertToArticleVenteDTO(Article article) {
        // Récupérer le stock disponible total
        BigDecimal stockDisponible = calculerStockDisponibleTotal(article);

        // Récupérer le coût valorisé (depuis le dépôt principal ou tous les dépôts)
        BigDecimal coutValorise = calculerCoutValoriseMoyen(article);

        // Déterminer la méthode de valorisation
        String methode = article.getFamilleArticle() != null &&
                article.getFamilleArticle().getMethodeValorisation() != null
                        ? article.getFamilleArticle().getMethodeValorisation()
                        : "CMUP";

        // Utiliser la marge par défaut
        BigDecimal tauxMarge = TAUX_MARGE_DEFAULT;

        // Calculer le prix de vente
        BigDecimal prixVenteHT = calculerPrixVente(article, coutValorise, tauxMarge);

        // Utiliser le taux TVA de l'article ou le défaut
        BigDecimal tauxTVA = article.getTauxTva() != null ? article.getTauxTva() : TAUX_TVA_DEFAULT;
        BigDecimal prixVenteTTC = prixVenteHT.multiply(
                BigDecimal.ONE.add(tauxTVA.divide(new BigDecimal("100"), 4, RoundingMode.HALF_UP)))
                .setScale(2, RoundingMode.HALF_UP);

        return ArticleVenteDTO.builder()
                .idArticle(article.getIdArticle())
                .codeArticle(article.getCodeArticle())
                .designation(article.getDesignation())
                .unite(article.getUniteVente() != null ? article.getUniteVente() : article.getUniteStock())
                .famille(article.getFamilleArticle() != null ? article.getFamilleArticle().getNom() : null)
                .stockDisponible(stockDisponible)
                .coutValorise(coutValorise)
                .methodeValorisation(methode)
                .tauxMarge(tauxMarge)
                .prixVenteHT(prixVenteHT)
                .prixVenteTTC(prixVenteTTC)
                .tauxTVA(tauxTVA)
                .disponible(stockDisponible.compareTo(BigDecimal.ZERO) > 0)
                .enRupture(stockDisponible.compareTo(BigDecimal.ZERO) <= 0)
                .build();
    }

    /**
     * Calcule le stock disponible total sur tous les dépôts
     */
    private BigDecimal calculerStockDisponibleTotal(Article article) {
        List<Stock> stocks = stockRepository.findByArticle(article);
        return stocks.stream()
                .filter(s -> s.getQuantiteDisponible() != null)
                .map(Stock::getQuantiteDisponible)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Calcule le coût valorisé moyen pondéré sur tous les dépôts
     */
    private BigDecimal calculerCoutValoriseMoyen(Article article) {
        List<Depot> depots = depotRepository.findAll();

        BigDecimal totalValeur = BigDecimal.ZERO;
        BigDecimal totalQuantite = BigDecimal.ZERO;

        for (Depot depot : depots) {
            try {
                BigDecimal cout = valorisationService.calculerCoutUnitaire(article, depot);
                BigDecimal quantite = stockRepository.sumQuantiteDisponibleByArticleAndDepot(article, depot);

                if (quantite != null && quantite.compareTo(BigDecimal.ZERO) > 0 &&
                        cout != null && cout.compareTo(BigDecimal.ZERO) > 0) {
                    totalValeur = totalValeur.add(cout.multiply(quantite));
                    totalQuantite = totalQuantite.add(quantite);
                }
            } catch (Exception e) {
                log.debug("Impossible de calculer la valorisation pour l'article {} dans le dépôt {}",
                        article.getCodeArticle(), depot.getNom());
            }
        }

        if (totalQuantite.compareTo(BigDecimal.ZERO) > 0) {
            return totalValeur.divide(totalQuantite, 4, RoundingMode.HALF_UP);
        }

        // Fallback: utiliser le prix d'achat de l'article
        return article.getPrixAchat() != null ? article.getPrixAchat() : BigDecimal.ZERO;
    }

    /**
     * Calcule le prix de vente HT
     * Priorité:
     * 1. Prix de vente défini manuellement dans l'article
     * 2. Prix calculé à partir du coût valorisé + marge
     */
    private BigDecimal calculerPrixVente(Article article, BigDecimal coutValorise, BigDecimal tauxMarge) {
        // Si l'article a un prix de vente défini, l'utiliser
        if (article.getPrixVente() != null && article.getPrixVente().compareTo(BigDecimal.ZERO) > 0) {
            return article.getPrixVente();
        }

        // Sinon, calculer à partir du coût valorisé + marge
        if (coutValorise != null && coutValorise.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal multiplicateur = BigDecimal.ONE.add(
                    tauxMarge.divide(new BigDecimal("100"), 4, RoundingMode.HALF_UP));
            return coutValorise.multiply(multiplicateur).setScale(2, RoundingMode.HALF_UP);
        }

        // Fallback: prix d'achat + marge
        if (article.getPrixAchat() != null && article.getPrixAchat().compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal multiplicateur = BigDecimal.ONE.add(
                    tauxMarge.divide(new BigDecimal("100"), 4, RoundingMode.HALF_UP));
            return article.getPrixAchat().multiply(multiplicateur).setScale(2, RoundingMode.HALF_UP);
        }

        return BigDecimal.ZERO;
    }

    /**
     * Vérifie si un article est disponible en quantité suffisante
     */
    public boolean isArticleDisponible(Long articleId, BigDecimal quantiteDemandee) {
        return articleRepository.findById(articleId)
                .map(article -> {
                    BigDecimal stockDisponible = calculerStockDisponibleTotal(article);
                    return stockDisponible.compareTo(quantiteDemandee) >= 0;
                })
                .orElse(false);
    }

    /**
     * Récupère le prix unitaire d'un article pour la vente
     */
    public BigDecimal getPrixVenteArticle(Long articleId) {
        return findArticleVenteById(articleId)
                .map(ArticleVenteDTO::getPrixVenteHT)
                .orElse(BigDecimal.ZERO);
    }
}
