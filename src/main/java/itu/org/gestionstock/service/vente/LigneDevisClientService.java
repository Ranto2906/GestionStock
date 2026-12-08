package itu.org.gestionstock.service.vente;

import itu.org.gestionstock.model.article.Article;
import itu.org.gestionstock.model.vente.DevisClient;
import itu.org.gestionstock.model.vente.LigneDevisClient;
import itu.org.gestionstock.repository.vente.LigneDevisClientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class LigneDevisClientService {

    private final LigneDevisClientRepository ligneDevisClientRepository;

    public List<LigneDevisClient> findAll() {
        return ligneDevisClientRepository.findAll();
    }

    public Optional<LigneDevisClient> findById(Long id) {
        return ligneDevisClientRepository.findById(id);
    }

    public List<LigneDevisClient> findByDevisClient(DevisClient devisClient) {
        return ligneDevisClientRepository.findByDevisClient(devisClient);
    }

    public List<LigneDevisClient> findByDevisClientId(Long devisClientId) {
        return ligneDevisClientRepository.findByDevisClientIdDevisClient(devisClientId);
    }

    public List<LigneDevisClient> findByArticle(Article article) {
        return ligneDevisClientRepository.findByArticle(article);
    }

    public List<LigneDevisClient> findByArticleId(Long articleId) {
        return ligneDevisClientRepository.findByArticleIdArticle(articleId);
    }

    public LigneDevisClient save(LigneDevisClient ligneDevisClient) {
        return ligneDevisClientRepository.save(ligneDevisClient);
    }

    public void deleteById(Long id) {
        ligneDevisClientRepository.deleteById(id);
    }

    public void deleteByDevisId(Long devisId) {
        ligneDevisClientRepository.deleteByDevisClientIdDevisClient(devisId);
    }

    public List<LigneDevisClient> findByDevisId(Long devisId) {
        return ligneDevisClientRepository.findByDevisClientIdDevisClient(devisId);
    }
}
