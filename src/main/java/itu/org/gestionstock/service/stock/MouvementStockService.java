package itu.org.gestionstock.service.stock;

import itu.org.gestionstock.model.stock.MouvementStock;
import itu.org.gestionstock.model.article.Article;
import itu.org.gestionstock.model.stock.Depot;
import itu.org.gestionstock.repository.stock.MouvementStockRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class MouvementStockService {

    private final MouvementStockRepository mouvementStockRepository;

    public List<MouvementStock> findAll() {
        return mouvementStockRepository.findAll();
    }

    public Optional<MouvementStock> findById(Long id) {
        return mouvementStockRepository.findById(id);
    }

    public List<MouvementStock> findByArticle(Article article) {
        return mouvementStockRepository.findByArticle(article);
    }

    public List<MouvementStock> findByArticleId(Long articleId) {
        return mouvementStockRepository.findByArticleIdArticle(articleId);
    }

    public List<MouvementStock> findByDepot(Depot depot) {
        return mouvementStockRepository.findByDepot(depot);
    }

    public List<MouvementStock> findByDepotId(Long depotId) {
        return mouvementStockRepository.findByDepotIdDepot(depotId);
    }

    public List<MouvementStock> findByTypeMouvement(String typeMouvement) {
        return mouvementStockRepository.findByTypeMouvement(typeMouvement);
    }

    public List<MouvementStock> findBySens(String sens) {
        return mouvementStockRepository.findBySens(sens);
    }

    public List<MouvementStock> findByPeriode(LocalDateTime debut, LocalDateTime fin) {
        return mouvementStockRepository.findByDateMouvementBetween(debut, fin);
    }

    public List<MouvementStock> findByArticleAndPeriode(Article article, LocalDateTime debut, LocalDateTime fin) {
        return mouvementStockRepository.findByArticleAndDateMouvementBetween(article, debut, fin);
    }

    public MouvementStock save(MouvementStock mouvementStock) {
        return mouvementStockRepository.save(mouvementStock);
    }

    public void deleteById(Long id) {
        mouvementStockRepository.deleteById(id);
    }
}
