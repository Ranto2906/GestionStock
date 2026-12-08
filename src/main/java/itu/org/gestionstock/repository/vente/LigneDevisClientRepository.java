package itu.org.gestionstock.repository.vente;

import itu.org.gestionstock.model.article.Article;
import itu.org.gestionstock.model.vente.DevisClient;
import itu.org.gestionstock.model.vente.LigneDevisClient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LigneDevisClientRepository extends JpaRepository<LigneDevisClient, Long> {
    List<LigneDevisClient> findByDevisClient(DevisClient devisClient);

    List<LigneDevisClient> findByDevisClientIdDevisClient(Long devisClientId);

    List<LigneDevisClient> findByArticle(Article article);

    List<LigneDevisClient> findByArticleIdArticle(Long articleId);

    @Modifying
    @Query("DELETE FROM LigneDevisClient l WHERE l.devisClient.idDevisClient = :devisId")
    void deleteByDevisClientIdDevisClient(@Param("devisId") Long devisId);
}
