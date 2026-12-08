package itu.org.gestionstock.repository.achat;

import itu.org.gestionstock.model.article.Article;
import itu.org.gestionstock.model.achat.DemandeAchat;
import itu.org.gestionstock.model.achat.LigneDemandeAchat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LigneDemandeAchatRepository extends JpaRepository<LigneDemandeAchat, Long> {
    List<LigneDemandeAchat> findByDemandeAchat(DemandeAchat demandeAchat);

    List<LigneDemandeAchat> findByDemandeAchatIdDemandeAchat(Long demandeAchatId);

    List<LigneDemandeAchat> findByArticle(Article article);

    List<LigneDemandeAchat> findByArticleIdArticle(Long articleId);
}
