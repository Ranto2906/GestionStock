package itu.org.gestionstock.service.finance;

import itu.org.gestionstock.model.article.Article;
import itu.org.gestionstock.model.finance.FactureClient;
import itu.org.gestionstock.model.finance.LigneFactureClient;
import itu.org.gestionstock.repository.finance.LigneFactureClientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class LigneFactureClientService {

    private final LigneFactureClientRepository ligneFactureClientRepository;

    public List<LigneFactureClient> findAll() {
        return ligneFactureClientRepository.findAll();
    }

    public Optional<LigneFactureClient> findById(Long id) {
        return ligneFactureClientRepository.findById(id);
    }

    public List<LigneFactureClient> findByFactureClient(FactureClient factureClient) {
        return ligneFactureClientRepository.findByFactureClient(factureClient);
    }

    public List<LigneFactureClient> findByFactureId(Long factureId) {
        return ligneFactureClientRepository.findByFactureClientIdFactureClient(factureId);
    }

    public List<LigneFactureClient> findByArticle(Article article) {
        return ligneFactureClientRepository.findByArticle(article);
    }

    public List<LigneFactureClient> findByArticleId(Long articleId) {
        return ligneFactureClientRepository.findByArticleIdArticle(articleId);
    }

    public LigneFactureClient save(LigneFactureClient ligneFactureClient) {
        return ligneFactureClientRepository.save(ligneFactureClient);
    }

    public void deleteById(Long id) {
        ligneFactureClientRepository.deleteById(id);
    }

    public void deleteByFactureId(Long factureId) {
        ligneFactureClientRepository.deleteByFactureClientIdFactureClient(factureId);
    }
}
