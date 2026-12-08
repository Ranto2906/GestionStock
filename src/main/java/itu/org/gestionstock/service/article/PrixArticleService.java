package itu.org.gestionstock.service.article;

import itu.org.gestionstock.model.article.Article;
import itu.org.gestionstock.model.fournisseur.Fournisseur;
import itu.org.gestionstock.model.article.PrixArticle;
import itu.org.gestionstock.repository.article.PrixArticleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class PrixArticleService {

    private final PrixArticleRepository prixArticleRepository;

    public List<PrixArticle> findAll() {
        return prixArticleRepository.findAll();
    }

    public Optional<PrixArticle> findById(Long id) {
        return prixArticleRepository.findById(id);
    }

    public List<PrixArticle> findByArticle(Article article) {
        return prixArticleRepository.findByArticle(article);
    }

    public List<PrixArticle> findByArticleId(Long articleId) {
        return prixArticleRepository.findByArticleIdArticle(articleId);
    }

    public List<PrixArticle> findByFournisseur(Fournisseur fournisseur) {
        return prixArticleRepository.findByFournisseur(fournisseur);
    }

    public List<PrixArticle> findByFournisseurId(Long fournisseurId) {
        return prixArticleRepository.findByFournisseurIdFournisseur(fournisseurId);
    }

    public List<PrixArticle> findByTypePrix(String typePrix) {
        return prixArticleRepository.findByTypePrix(typePrix);
    }

    public Optional<PrixArticle> findPrixActuel(Article article, Fournisseur fournisseur, LocalDate date) {
        return prixArticleRepository.findPrixActuel(article, fournisseur, date);
    }

    public PrixArticle save(PrixArticle prixArticle) {
        return prixArticleRepository.save(prixArticle);
    }

    public void deleteById(Long id) {
        prixArticleRepository.deleteById(id);
    }
}
