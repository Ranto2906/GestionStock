package itu.org.gestionstock.repository.achat;

import itu.org.gestionstock.model.achat.LigneFactureFournisseur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LigneFactureFournisseurRepository extends JpaRepository<LigneFactureFournisseur, Long> {

    @Query("SELECT l FROM LigneFactureFournisseur l WHERE l.factureFournisseur.idFactureFournisseur = :factureId")
    List<LigneFactureFournisseur> findByFactureId(@Param("factureId") Long factureId);
    
    List<LigneFactureFournisseur> findByFactureFournisseurIdFactureFournisseur(Long factureId);

    @Query("SELECT l FROM LigneFactureFournisseur l WHERE l.article.idArticle = :articleId")
    List<LigneFactureFournisseur> findByArticleId(@Param("articleId") Long articleId);

    @Query("SELECT l FROM LigneFactureFournisseur l WHERE l.ligneBc.idLigneBonCommande = :ligneBcId")
    List<LigneFactureFournisseur> findByLigneBonCommandeId(@Param("ligneBcId") Long ligneBcId);
}
