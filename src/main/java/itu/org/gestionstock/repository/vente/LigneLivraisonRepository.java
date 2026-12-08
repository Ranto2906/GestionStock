package itu.org.gestionstock.repository.vente;

import itu.org.gestionstock.model.article.Article;
import itu.org.gestionstock.model.vente.LigneCommandeClient;
import itu.org.gestionstock.model.vente.LigneLivraison;
import itu.org.gestionstock.model.vente.Livraison;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LigneLivraisonRepository extends JpaRepository<LigneLivraison, Long> {
    List<LigneLivraison> findByLivraison(Livraison livraison);

    List<LigneLivraison> findByLivraisonIdLivraison(Long livraisonId);

    List<LigneLivraison> findByArticle(Article article);

    List<LigneLivraison> findByArticleIdArticle(Long articleId);

    List<LigneLivraison> findByLigneCommande(LigneCommandeClient ligneCommande);

    List<LigneLivraison> findByLigneCommandeIdLigneCommandeClient(Long ligneCommandeId);

    @Modifying
    @Query("DELETE FROM LigneLivraison l WHERE l.livraison.idLivraison = :livraisonId")
    void deleteByLivraisonIdLivraison(@Param("livraisonId") Long livraisonId);
}
