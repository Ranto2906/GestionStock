package itu.org.gestionstock.repository.inventaire;

import itu.org.gestionstock.model.article.Article;
import itu.org.gestionstock.model.inventaire.ComptageInventaire;
import itu.org.gestionstock.model.stock.Depot;
import itu.org.gestionstock.model.inventaire.EcartInventaire;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EcartInventaireRepository extends JpaRepository<EcartInventaire, Long> {
    List<EcartInventaire> findByComptage(ComptageInventaire comptage);

    List<EcartInventaire> findByComptageIdComptageInventaire(Long comptageId);

    List<EcartInventaire> findByArticle(Article article);

    List<EcartInventaire> findByArticleIdArticle(Long articleId);

    List<EcartInventaire> findByDepot(Depot depot);

    List<EcartInventaire> findByDepotIdDepot(Long depotId);

    List<EcartInventaire> findByClasseEcart(String classeEcart);

    List<EcartInventaire> findByCauseEcart(String causeEcart);

    List<EcartInventaire> findByDateClotureIsNull();
}
