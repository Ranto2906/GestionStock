package itu.org.gestionstock.service.article;

import itu.org.gestionstock.model.article.FamilleArticle;
import itu.org.gestionstock.repository.article.FamilleArticleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class FamilleArticleService {

    private final FamilleArticleRepository familleArticleRepository;

    public List<FamilleArticle> findAll() {
        return familleArticleRepository.findAll();
    }

    public Optional<FamilleArticle> findById(Long id) {
        return familleArticleRepository.findById(id);
    }

    public Optional<FamilleArticle> findByCode(String code) {
        return familleArticleRepository.findByCode(code);
    }

    public List<FamilleArticle> findRacines() {
        return familleArticleRepository.findByParentIsNull();
    }

    public List<FamilleArticle> findByParent(FamilleArticle parent) {
        return familleArticleRepository.findByParent(parent);
    }

    public List<FamilleArticle> findByParentId(Long parentId) {
        return familleArticleRepository.findByParentIdFamilleArticle(parentId);
    }

    public List<FamilleArticle> findAvecTracabiliteLot() {
        return familleArticleRepository.findByTracabiliteLotObligatoireTrue();
    }

    public FamilleArticle save(FamilleArticle familleArticle) {
        return familleArticleRepository.save(familleArticle);
    }

    public void deleteById(Long id) {
        familleArticleRepository.deleteById(id);
    }

    public boolean existsByCode(String code) {
        return familleArticleRepository.existsByCode(code);
    }
}
