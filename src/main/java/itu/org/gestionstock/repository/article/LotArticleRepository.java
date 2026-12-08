package itu.org.gestionstock.repository.article;

import itu.org.gestionstock.model.article.LotArticle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface LotArticleRepository extends JpaRepository<LotArticle, Long> {
    Optional<LotArticle> findByNumeroLot(String numeroLot);

    Optional<LotArticle> findByNumeroSerie(String numeroSerie);

    List<LotArticle> findByStatut(String statut);

    List<LotArticle> findByDlcBefore(LocalDate date);

    List<LotArticle> findByDluoBefore(LocalDate date);

    List<LotArticle> findByDateReceptionBetween(LocalDate dateDebut, LocalDate dateFin);
}
