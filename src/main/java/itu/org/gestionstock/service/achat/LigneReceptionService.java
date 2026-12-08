package itu.org.gestionstock.service.achat;

import itu.org.gestionstock.model.article.Article;
import itu.org.gestionstock.model.achat.Reception;
import itu.org.gestionstock.model.achat.LigneReception;
import itu.org.gestionstock.model.achat.LigneBonCommande;
import itu.org.gestionstock.model.stock.Emplacement;
import itu.org.gestionstock.repository.achat.LigneReceptionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class LigneReceptionService {

    private final LigneReceptionRepository ligneReceptionRepository;

    public List<LigneReception> findAll() {
        return ligneReceptionRepository.findAll();
    }

    public Optional<LigneReception> findById(Long id) {
        return ligneReceptionRepository.findById(id);
    }

    public List<LigneReception> findByReception(Reception reception) {
        return ligneReceptionRepository.findByReception(reception);
    }

    public List<LigneReception> findByReceptionId(Long receptionId) {
        return ligneReceptionRepository.findByReceptionIdReception(receptionId);
    }

    public List<LigneReception> findByArticle(Article article) {
        return ligneReceptionRepository.findByArticle(article);
    }

    public List<LigneReception> findByArticleId(Long articleId) {
        return ligneReceptionRepository.findByArticleIdArticle(articleId);
    }

    public List<LigneReception> findByLigneBonCommande(LigneBonCommande ligneBonCommande) {
        return ligneReceptionRepository.findByLigneBonCommande(ligneBonCommande);
    }

    public List<LigneReception> findByEmplacement(Emplacement emplacement) {
        return ligneReceptionRepository.findByEmplacement(emplacement);
    }

    public LigneReception save(LigneReception ligneReception) {
        return ligneReceptionRepository.save(ligneReception);
    }

    public void deleteById(Long id) {
        ligneReceptionRepository.deleteById(id);
    }
}
