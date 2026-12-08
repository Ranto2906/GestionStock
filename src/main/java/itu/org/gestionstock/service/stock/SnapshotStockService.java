package itu.org.gestionstock.service.stock;

import itu.org.gestionstock.model.stock.SnapshotStock;
import itu.org.gestionstock.model.article.Article;
import itu.org.gestionstock.model.stock.Depot;
import itu.org.gestionstock.repository.stock.SnapshotStockRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class SnapshotStockService {

    private final SnapshotStockRepository snapshotStockRepository;

    public List<SnapshotStock> findAll() {
        return snapshotStockRepository.findAll();
    }

    public Optional<SnapshotStock> findById(Long id) {
        return snapshotStockRepository.findById(id);
    }

    public List<SnapshotStock> findByDateSnapshot(LocalDate dateSnapshot) {
        return snapshotStockRepository.findByDateSnapshot(dateSnapshot);
    }

    public List<SnapshotStock> findByArticle(Article article) {
        return snapshotStockRepository.findByArticle(article);
    }

    public List<SnapshotStock> findByArticleId(Long articleId) {
        return snapshotStockRepository.findByArticleIdArticle(articleId);
    }

    public List<SnapshotStock> findByDepot(Depot depot) {
        return snapshotStockRepository.findByDepot(depot);
    }

    public List<SnapshotStock> findByDepotId(Long depotId) {
        return snapshotStockRepository.findByDepotIdDepot(depotId);
    }

    public List<SnapshotStock> findByPeriode(LocalDate dateDebut, LocalDate dateFin) {
        return snapshotStockRepository.findByDateSnapshotBetween(dateDebut, dateFin);
    }

    public Optional<SnapshotStock> findByDateSnapshotAndDepotAndArticle(LocalDate dateSnapshot, Depot depot,
            Article article) {
        return snapshotStockRepository.findByDateSnapshotAndDepotAndArticle(dateSnapshot, depot, article);
    }

    public SnapshotStock save(SnapshotStock snapshotStock) {
        return snapshotStockRepository.save(snapshotStock);
    }

    public void deleteById(Long id) {
        snapshotStockRepository.deleteById(id);
    }
}
