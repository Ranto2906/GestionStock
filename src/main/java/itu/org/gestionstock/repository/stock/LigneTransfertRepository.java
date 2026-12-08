package itu.org.gestionstock.repository.stock;

import itu.org.gestionstock.model.article.Article;
import itu.org.gestionstock.model.stock.LigneTransfert;
import itu.org.gestionstock.model.stock.TransfertStock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LigneTransfertRepository extends JpaRepository<LigneTransfert, Long> {
    List<LigneTransfert> findByTransfert(TransfertStock transfert);

    List<LigneTransfert> findByTransfertIdTransfertStock(Long transfertId);

    List<LigneTransfert> findByArticle(Article article);

    List<LigneTransfert> findByArticleIdArticle(Long articleId);
}
