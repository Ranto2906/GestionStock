package itu.org.gestionstock.service.achat;

import itu.org.gestionstock.model.article.Article;
import itu.org.gestionstock.model.achat.DevisAchat;
import itu.org.gestionstock.model.achat.LigneDevisAchat;
import itu.org.gestionstock.repository.achat.LigneDevisAchatRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class LigneDevisAchatService {

    private final LigneDevisAchatRepository ligneDevisAchatRepository;

    public List<LigneDevisAchat> findAll() {
        return ligneDevisAchatRepository.findAll();
    }

    public Optional<LigneDevisAchat> findById(Long id) {
        return ligneDevisAchatRepository.findById(id);
    }

    public List<LigneDevisAchat> findByDevisAchat(DevisAchat devisAchat) {
        return ligneDevisAchatRepository.findByDevisAchat(devisAchat);
    }

    public List<LigneDevisAchat> findByDevisAchatId(Long devisAchatId) {
        return ligneDevisAchatRepository.findByDevisAchatIdDevisAchat(devisAchatId);
    }

    public List<LigneDevisAchat> findByArticle(Article article) {
        return ligneDevisAchatRepository.findByArticle(article);
    }

    public List<LigneDevisAchat> findByArticleId(Long articleId) {
        return ligneDevisAchatRepository.findByArticleIdArticle(articleId);
    }

    public LigneDevisAchat save(LigneDevisAchat ligneDevisAchat) {
        return ligneDevisAchatRepository.save(ligneDevisAchat);
    }

    public void deleteById(Long id) {
        ligneDevisAchatRepository.deleteById(id);
    }
}
