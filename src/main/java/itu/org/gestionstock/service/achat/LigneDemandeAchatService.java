package itu.org.gestionstock.service.achat;

import itu.org.gestionstock.model.article.Article;
import itu.org.gestionstock.model.achat.DemandeAchat;
import itu.org.gestionstock.model.achat.LigneDemandeAchat;
import itu.org.gestionstock.repository.achat.LigneDemandeAchatRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class LigneDemandeAchatService {

    private final LigneDemandeAchatRepository ligneDemandeAchatRepository;

    public List<LigneDemandeAchat> findAll() {
        return ligneDemandeAchatRepository.findAll();
    }

    public Optional<LigneDemandeAchat> findById(Long id) {
        return ligneDemandeAchatRepository.findById(id);
    }

    public List<LigneDemandeAchat> findByDemandeAchat(DemandeAchat demandeAchat) {
        return ligneDemandeAchatRepository.findByDemandeAchat(demandeAchat);
    }

    public List<LigneDemandeAchat> findByDemandeAchatId(Long demandeAchatId) {
        return ligneDemandeAchatRepository.findByDemandeAchatIdDemandeAchat(demandeAchatId);
    }

    public List<LigneDemandeAchat> findByArticle(Article article) {
        return ligneDemandeAchatRepository.findByArticle(article);
    }

    public List<LigneDemandeAchat> findByArticleId(Long articleId) {
        return ligneDemandeAchatRepository.findByArticleIdArticle(articleId);
    }

    public LigneDemandeAchat save(LigneDemandeAchat ligneDemandeAchat) {
        return ligneDemandeAchatRepository.save(ligneDemandeAchat);
    }

    public void deleteById(Long id) {
        ligneDemandeAchatRepository.deleteById(id);
    }
}
