package itu.org.gestionstock.repository.inventaire;

import itu.org.gestionstock.model.article.Article;
import itu.org.gestionstock.model.inventaire.ComptageInventaire;
import itu.org.gestionstock.model.inventaire.DetailPlanInventaire;
import itu.org.gestionstock.model.stock.Emplacement;
import itu.org.gestionstock.model.inventaire.PlanInventaire;
import itu.org.gestionstock.model.auth.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ComptageInventaireRepository extends JpaRepository<ComptageInventaire, Long> {
    List<ComptageInventaire> findByPlan(PlanInventaire plan);

    List<ComptageInventaire> findByPlanIdPlanInventaire(Long planId);

    List<ComptageInventaire> findByDetailPlan(DetailPlanInventaire detailPlan);

    List<ComptageInventaire> findByDetailPlanIdDetailPlanInventaire(Long detailPlanId);

    List<ComptageInventaire> findByArticle(Article article);

    List<ComptageInventaire> findByArticleIdArticle(Long articleId);

    List<ComptageInventaire> findByEmplacement(Emplacement emplacement);

    List<ComptageInventaire> findByEmplacementIdEmplacement(Long emplacementId);

    List<ComptageInventaire> findByCompteur(Utilisateur compteur);

    List<ComptageInventaire> findByCompteurIdUtilisateur(Long compteurId);

    List<ComptageInventaire> findByDateComptage(LocalDate dateComptage);

    List<ComptageInventaire> findByDateComptageBetween(LocalDate dateDebut, LocalDate dateFin);
}
