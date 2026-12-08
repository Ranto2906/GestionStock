package itu.org.gestionstock.repository.stock;

import itu.org.gestionstock.model.article.Article;
import itu.org.gestionstock.model.stock.Depot;
import itu.org.gestionstock.model.stock.SnapshotStock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface SnapshotStockRepository extends JpaRepository<SnapshotStock, Long> {
    List<SnapshotStock> findByDepot(Depot depot);

    List<SnapshotStock> findByDepotIdDepot(Long depotId);

    List<SnapshotStock> findByArticle(Article article);

    List<SnapshotStock> findByArticleIdArticle(Long articleId);

    List<SnapshotStock> findByDateSnapshot(LocalDate dateSnapshot);

    Optional<SnapshotStock> findByDateSnapshotAndDepotAndArticle(LocalDate dateSnapshot, Depot depot, Article article);

    List<SnapshotStock> findByDateSnapshotBetween(LocalDate dateDebut, LocalDate dateFin);
}
