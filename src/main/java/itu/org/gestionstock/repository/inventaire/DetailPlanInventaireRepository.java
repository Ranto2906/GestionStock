package itu.org.gestionstock.repository.inventaire;

import itu.org.gestionstock.model.article.Article;
import itu.org.gestionstock.model.inventaire.DetailPlanInventaire;
import itu.org.gestionstock.model.stock.Emplacement;
import itu.org.gestionstock.model.article.FamilleArticle;
import itu.org.gestionstock.model.inventaire.PlanInventaire;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface DetailPlanInventaireRepository extends JpaRepository<DetailPlanInventaire, Long> {
    List<DetailPlanInventaire> findByPlan(PlanInventaire plan);

    List<DetailPlanInventaire> findByPlanIdPlanInventaire(Long planId);

    List<DetailPlanInventaire> findByStatut(String statut);

    List<DetailPlanInventaire> findByEmplacement(Emplacement emplacement);

    List<DetailPlanInventaire> findByEmplacementIdEmplacement(Long emplacementId);

    List<DetailPlanInventaire> findByArticle(Article article);

    List<DetailPlanInventaire> findByArticleIdArticle(Long articleId);

    List<DetailPlanInventaire> findByFamille(FamilleArticle famille);

    List<DetailPlanInventaire> findByFamilleIdFamilleArticle(Long familleId);

    List<DetailPlanInventaire> findByDatePrevue(LocalDate datePrevue);
}
