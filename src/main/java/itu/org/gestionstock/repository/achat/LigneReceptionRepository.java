package itu.org.gestionstock.repository.achat;

import itu.org.gestionstock.model.article.Article;
import itu.org.gestionstock.model.stock.Emplacement;
import itu.org.gestionstock.model.achat.LigneBonCommande;
import itu.org.gestionstock.model.achat.LigneReception;
import itu.org.gestionstock.model.achat.Reception;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LigneReceptionRepository extends JpaRepository<LigneReception, Long> {
    List<LigneReception> findByReception(Reception reception);

    List<LigneReception> findByReceptionIdReception(Long receptionId);

    List<LigneReception> findByLigneBonCommande(LigneBonCommande ligneBonCommande);

    List<LigneReception> findByLigneBonCommandeIdLigneBonCommande(Long ligneBonCommandeId);

    List<LigneReception> findByArticle(Article article);

    List<LigneReception> findByArticleIdArticle(Long articleId);

    List<LigneReception> findByEmplacement(Emplacement emplacement);

    List<LigneReception> findByEmplacementIdEmplacement(Long emplacementId);
}
