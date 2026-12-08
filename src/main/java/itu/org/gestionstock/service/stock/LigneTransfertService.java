package itu.org.gestionstock.service.stock;

import itu.org.gestionstock.model.stock.LigneTransfert;
import itu.org.gestionstock.model.stock.TransfertStock;
import itu.org.gestionstock.model.article.Article;
import itu.org.gestionstock.repository.stock.LigneTransfertRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class LigneTransfertService {

    private final LigneTransfertRepository ligneTransfertRepository;

    public List<LigneTransfert> findAll() {
        return ligneTransfertRepository.findAll();
    }

    public Optional<LigneTransfert> findById(Long id) {
        return ligneTransfertRepository.findById(id);
    }

    public List<LigneTransfert> findByTransfert(TransfertStock transfert) {
        return ligneTransfertRepository.findByTransfert(transfert);
    }

    public List<LigneTransfert> findByTransfertId(Long transfertId) {
        return ligneTransfertRepository.findByTransfertIdTransfertStock(transfertId);
    }

    public List<LigneTransfert> findByArticle(Article article) {
        return ligneTransfertRepository.findByArticle(article);
    }

    public List<LigneTransfert> findByArticleId(Long articleId) {
        return ligneTransfertRepository.findByArticleIdArticle(articleId);
    }

    public LigneTransfert save(LigneTransfert ligneTransfert) {
        return ligneTransfertRepository.save(ligneTransfert);
    }

    public void deleteById(Long id) {
        ligneTransfertRepository.deleteById(id);
    }
}
