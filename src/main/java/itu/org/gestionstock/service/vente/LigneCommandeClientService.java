package itu.org.gestionstock.service.vente;

import itu.org.gestionstock.model.article.Article;
import itu.org.gestionstock.model.vente.CommandeClient;
import itu.org.gestionstock.model.vente.LigneCommandeClient;
import itu.org.gestionstock.repository.vente.LigneCommandeClientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class LigneCommandeClientService {

    private final LigneCommandeClientRepository ligneCommandeClientRepository;

    public List<LigneCommandeClient> findAll() {
        return ligneCommandeClientRepository.findAll();
    }

    public Optional<LigneCommandeClient> findById(Long id) {
        return ligneCommandeClientRepository.findById(id);
    }

    public List<LigneCommandeClient> findByCommande(CommandeClient commande) {
        return ligneCommandeClientRepository.findByCommande(commande);
    }

    public List<LigneCommandeClient> findByCommandeId(Long commandeId) {
        return ligneCommandeClientRepository.findByCommandeIdCommandeClient(commandeId);
    }

    public List<LigneCommandeClient> findByArticle(Article article) {
        return ligneCommandeClientRepository.findByArticle(article);
    }

    public List<LigneCommandeClient> findByArticleId(Long articleId) {
        return ligneCommandeClientRepository.findByArticleIdArticle(articleId);
    }

    public LigneCommandeClient save(LigneCommandeClient ligneCommandeClient) {
        return ligneCommandeClientRepository.save(ligneCommandeClient);
    }

    public void deleteById(Long id) {
        ligneCommandeClientRepository.deleteById(id);
    }

    public void deleteByCommandeId(Long commandeId) {
        ligneCommandeClientRepository.deleteByCommandeIdCommandeClient(commandeId);
    }
}
