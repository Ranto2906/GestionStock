package itu.org.gestionstock.repository.achat;

import itu.org.gestionstock.model.article.Article;
import itu.org.gestionstock.model.achat.DevisAchat;
import itu.org.gestionstock.model.achat.LigneDevisAchat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LigneDevisAchatRepository extends JpaRepository<LigneDevisAchat, Long> {
    List<LigneDevisAchat> findByDevisAchat(DevisAchat devisAchat);

    List<LigneDevisAchat> findByDevisAchatIdDevisAchat(Long devisAchatId);

    List<LigneDevisAchat> findByArticle(Article article);

    List<LigneDevisAchat> findByArticleIdArticle(Long articleId);
}
