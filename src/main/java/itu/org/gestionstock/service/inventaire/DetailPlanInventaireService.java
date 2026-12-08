package itu.org.gestionstock.service.inventaire;

import itu.org.gestionstock.model.inventaire.DetailPlanInventaire;
import itu.org.gestionstock.model.inventaire.PlanInventaire;
import itu.org.gestionstock.model.article.Article;
import itu.org.gestionstock.model.stock.Emplacement;
import itu.org.gestionstock.repository.inventaire.DetailPlanInventaireRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class DetailPlanInventaireService {

    private final DetailPlanInventaireRepository detailPlanInventaireRepository;

    public List<DetailPlanInventaire> findAll() {
        return detailPlanInventaireRepository.findAll();
    }

    public Optional<DetailPlanInventaire> findById(Long id) {
        return detailPlanInventaireRepository.findById(id);
    }

    public List<DetailPlanInventaire> findByPlan(PlanInventaire plan) {
        return detailPlanInventaireRepository.findByPlan(plan);
    }

    public List<DetailPlanInventaire> findByPlanId(Long planId) {
        return detailPlanInventaireRepository.findByPlanIdPlanInventaire(planId);
    }

    public List<DetailPlanInventaire> findByArticle(Article article) {
        return detailPlanInventaireRepository.findByArticle(article);
    }

    public List<DetailPlanInventaire> findByArticleId(Long articleId) {
        return detailPlanInventaireRepository.findByArticleIdArticle(articleId);
    }

    public List<DetailPlanInventaire> findByEmplacement(Emplacement emplacement) {
        return detailPlanInventaireRepository.findByEmplacement(emplacement);
    }

    public List<DetailPlanInventaire> findByStatut(String statut) {
        return detailPlanInventaireRepository.findByStatut(statut);
    }

    public DetailPlanInventaire save(DetailPlanInventaire detailPlanInventaire) {
        return detailPlanInventaireRepository.save(detailPlanInventaire);
    }

    public void deleteById(Long id) {
        detailPlanInventaireRepository.deleteById(id);
    }
}
