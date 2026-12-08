package itu.org.gestionstock.repository.vente;

import itu.org.gestionstock.model.article.Article;
import itu.org.gestionstock.model.vente.CommandeClient;
import itu.org.gestionstock.model.vente.LigneCommandeClient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LigneCommandeClientRepository extends JpaRepository<LigneCommandeClient, Long> {
    List<LigneCommandeClient> findByCommande(CommandeClient commande);

    List<LigneCommandeClient> findByCommandeIdCommandeClient(Long commandeId);

    List<LigneCommandeClient> findByArticle(Article article);

    List<LigneCommandeClient> findByArticleIdArticle(Long articleId);

    @Modifying
    @Query("DELETE FROM LigneCommandeClient l WHERE l.commande.idCommandeClient = :commandeId")
    void deleteByCommandeIdCommandeClient(@Param("commandeId") Long commandeId);
}
