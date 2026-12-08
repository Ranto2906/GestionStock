package itu.org.gestionstock.service.inventaire;

import itu.org.gestionstock.model.inventaire.EcartInventaire;
import itu.org.gestionstock.model.inventaire.ComptageInventaire;
import itu.org.gestionstock.model.article.Article;
import itu.org.gestionstock.repository.inventaire.EcartInventaireRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class EcartInventaireService {

    private final EcartInventaireRepository ecartInventaireRepository;

    public List<EcartInventaire> findAll() {
        return ecartInventaireRepository.findAll();
    }

    public Optional<EcartInventaire> findById(Long id) {
        return ecartInventaireRepository.findById(id);
    }

    public List<EcartInventaire> findByComptage(ComptageInventaire comptage) {
        return ecartInventaireRepository.findByComptage(comptage);
    }

    public List<EcartInventaire> findByComptageId(Long comptageId) {
        return ecartInventaireRepository.findByComptageIdComptageInventaire(comptageId);
    }

    public List<EcartInventaire> findByArticle(Article article) {
        return ecartInventaireRepository.findByArticle(article);
    }

    public List<EcartInventaire> findByArticleId(Long articleId) {
        return ecartInventaireRepository.findByArticleIdArticle(articleId);
    }

    public List<EcartInventaire> findByClasseEcart(String classeEcart) {
        return ecartInventaireRepository.findByClasseEcart(classeEcart);
    }

    public List<EcartInventaire> findEcartsNonClotures() {
        return ecartInventaireRepository.findByDateClotureIsNull();
    }

    public EcartInventaire save(EcartInventaire ecartInventaire) {
        return ecartInventaireRepository.save(ecartInventaire);
    }

    public void deleteById(Long id) {
        ecartInventaireRepository.deleteById(id);
    }
}
