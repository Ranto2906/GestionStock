package itu.org.gestionstock.service.vente;

import itu.org.gestionstock.model.article.Article;
import itu.org.gestionstock.model.vente.Livraison;
import itu.org.gestionstock.model.vente.LigneLivraison;
import itu.org.gestionstock.model.vente.LigneCommandeClient;
import itu.org.gestionstock.repository.vente.LigneLivraisonRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class LigneLivraisonService {

    private final LigneLivraisonRepository ligneLivraisonRepository;

    public List<LigneLivraison> findAll() {
        return ligneLivraisonRepository.findAll();
    }

    public Optional<LigneLivraison> findById(Long id) {
        return ligneLivraisonRepository.findById(id);
    }

    public List<LigneLivraison> findByLivraison(Livraison livraison) {
        return ligneLivraisonRepository.findByLivraison(livraison);
    }

    public List<LigneLivraison> findByLivraisonId(Long livraisonId) {
        return ligneLivraisonRepository.findByLivraisonIdLivraison(livraisonId);
    }

    public List<LigneLivraison> findByArticle(Article article) {
        return ligneLivraisonRepository.findByArticle(article);
    }

    public List<LigneLivraison> findByArticleId(Long articleId) {
        return ligneLivraisonRepository.findByArticleIdArticle(articleId);
    }

    public List<LigneLivraison> findByLigneCommande(LigneCommandeClient ligneCommande) {
        return ligneLivraisonRepository.findByLigneCommande(ligneCommande);
    }

    public LigneLivraison save(LigneLivraison ligneLivraison) {
        return ligneLivraisonRepository.save(ligneLivraison);
    }

    public void deleteById(Long id) {
        ligneLivraisonRepository.deleteById(id);
    }
}
