package itu.org.gestionstock.service.article;

import itu.org.gestionstock.model.article.LotArticle;
import itu.org.gestionstock.repository.article.LotArticleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class LotArticleService {

    private final LotArticleRepository lotArticleRepository;

    public List<LotArticle> findAll() {
        return lotArticleRepository.findAll();
    }

    public Optional<LotArticle> findById(Long id) {
        return lotArticleRepository.findById(id);
    }

    public Optional<LotArticle> findByNumeroLot(String numeroLot) {
        return lotArticleRepository.findByNumeroLot(numeroLot);
    }

    public Optional<LotArticle> findByNumeroSerie(String numeroSerie) {
        return lotArticleRepository.findByNumeroSerie(numeroSerie);
    }

    public List<LotArticle> findByStatut(String statut) {
        return lotArticleRepository.findByStatut(statut);
    }

    public List<LotArticle> findLotsPerimes(LocalDate date) {
        return lotArticleRepository.findByDlcBefore(date);
    }

    public List<LotArticle> findLotsDluoDepassee(LocalDate date) {
        return lotArticleRepository.findByDluoBefore(date);
    }

    public List<LotArticle> findByDateReception(LocalDate dateDebut, LocalDate dateFin) {
        return lotArticleRepository.findByDateReceptionBetween(dateDebut, dateFin);
    }

    public LotArticle save(LotArticle lotArticle) {
        return lotArticleRepository.save(lotArticle);
    }

    public void deleteById(Long id) {
        lotArticleRepository.deleteById(id);
    }
}
