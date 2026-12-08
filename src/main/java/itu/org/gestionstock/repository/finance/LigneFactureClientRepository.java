package itu.org.gestionstock.repository.finance;

import itu.org.gestionstock.model.article.Article;
import itu.org.gestionstock.model.finance.FactureClient;
import itu.org.gestionstock.model.finance.LigneFactureClient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LigneFactureClientRepository extends JpaRepository<LigneFactureClient, Long> {
    List<LigneFactureClient> findByFactureClient(FactureClient factureClient);

    List<LigneFactureClient> findByFactureClientIdFactureClient(Long factureClientId);

    List<LigneFactureClient> findByArticle(Article article);

    List<LigneFactureClient> findByArticleIdArticle(Long articleId);

    @Modifying
    @Query("DELETE FROM LigneFactureClient l WHERE l.factureClient.idFactureClient = :factureId")
    void deleteByFactureClientIdFactureClient(@Param("factureId") Long factureId);
}
