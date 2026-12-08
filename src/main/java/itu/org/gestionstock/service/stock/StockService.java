package itu.org.gestionstock.service.stock;

import itu.org.gestionstock.model.stock.Stock;
import itu.org.gestionstock.model.article.Article;
import itu.org.gestionstock.model.stock.Depot;
import itu.org.gestionstock.model.stock.Emplacement;
import itu.org.gestionstock.model.article.LotArticle;
import itu.org.gestionstock.repository.stock.StockRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class StockService {

    private final StockRepository stockRepository;

    public List<Stock> findAll() {
        return stockRepository.findAll();
    }

    public Optional<Stock> findById(Long id) {
        return stockRepository.findById(id);
    }

    public List<Stock> findByArticle(Article article) {
        return stockRepository.findByArticle(article);
    }

    public List<Stock> findByArticleId(Long articleId) {
        return stockRepository.findByArticleIdArticle(articleId);
    }

    public List<Stock> findByDepot(Depot depot) {
        return stockRepository.findByDepot(depot);
    }

    public List<Stock> findByDepotId(Long depotId) {
        return stockRepository.findByDepotIdDepot(depotId);
    }

    public List<Stock> findByEmplacement(Emplacement emplacement) {
        return stockRepository.findByEmplacement(emplacement);
    }

    public List<Stock> findByEmplacementId(Long emplacementId) {
        return stockRepository.findByEmplacementIdEmplacement(emplacementId);
    }

    public List<Stock> findByLotArticle(LotArticle lotArticle) {
        return stockRepository.findByLotArticle(lotArticle);
    }

    public Optional<Stock> findByArticleAndDepotAndEmplacementAndLot(
            Article article, Depot depot, Emplacement emplacement, LotArticle lotArticle) {
        return stockRepository.findByArticleAndDepotAndEmplacementAndLotArticle(
                article, depot, emplacement, lotArticle);
    }

    public List<Stock> findByDatePeremptionBefore(LocalDate date) {
        return stockRepository.findByDatePeremptionBefore(date);
    }

    public Stock save(Stock stock) {
        return stockRepository.save(stock);
    }

    public void deleteById(Long id) {
        stockRepository.deleteById(id);
    }
}
