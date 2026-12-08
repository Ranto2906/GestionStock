package itu.org.gestionstock.service.stock;

import itu.org.gestionstock.model.stock.LigneAjustement;
import itu.org.gestionstock.model.stock.AjustementStock;
import itu.org.gestionstock.model.article.Article;
import itu.org.gestionstock.repository.stock.LigneAjustementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class LigneAjustementService {

    private final LigneAjustementRepository ligneAjustementRepository;

    public List<LigneAjustement> findAll() {
        return ligneAjustementRepository.findAll();
    }

    public Optional<LigneAjustement> findById(Long id) {
        return ligneAjustementRepository.findById(id);
    }

    public List<LigneAjustement> findByAjustement(AjustementStock ajustement) {
        return ligneAjustementRepository.findByAjustement(ajustement);
    }

    public List<LigneAjustement> findByAjustementId(Long ajustementId) {
        return ligneAjustementRepository.findByAjustementIdAjustementStock(ajustementId);
    }

    public List<LigneAjustement> findByArticle(Article article) {
        return ligneAjustementRepository.findByArticle(article);
    }

    public List<LigneAjustement> findByArticleId(Long articleId) {
        return ligneAjustementRepository.findByArticleIdArticle(articleId);
    }

    public LigneAjustement save(LigneAjustement ligneAjustement) {
        return ligneAjustementRepository.save(ligneAjustement);
    }

    public void deleteById(Long id) {
        ligneAjustementRepository.deleteById(id);
    }
}
