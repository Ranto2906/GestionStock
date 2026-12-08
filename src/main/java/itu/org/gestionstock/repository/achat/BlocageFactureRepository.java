package itu.org.gestionstock.repository.achat;

import itu.org.gestionstock.model.achat.BlocageFacture;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface BlocageFactureRepository extends JpaRepository<BlocageFacture, Long> {

    @Query("SELECT b FROM BlocageFacture b WHERE b.factureFournisseur.idFactureFournisseur = :factureId AND b.statut = 'ACTIF'")
    List<BlocageFacture> findBlocagesActifsByFacture(@Param("factureId") Long factureId);

    @Query("SELECT COUNT(b) > 0 FROM BlocageFacture b WHERE b.factureFournisseur.idFactureFournisseur = :factureId AND b.statut = 'ACTIF'")
    boolean existsBlocageActifPourFacture(@Param("factureId") Long factureId);

    @Query("SELECT COUNT(b) > 0 FROM BlocageFacture b WHERE b.factureFournisseur.idFactureFournisseur = :factureId " +
           "AND b.typeBlocage = :typeBlocage AND b.statut = 'ACTIF'")
    boolean existsBlocageActif(@Param("factureId") Long factureId, @Param("typeBlocage") String typeBlocage);

    List<BlocageFacture> findByStatut(String statut);

    List<BlocageFacture> findByTypeBlocageAndStatut(String typeBlocage, String statut);

    @Query("SELECT b FROM BlocageFacture b WHERE b.factureFournisseur.idFactureFournisseur = :factureId ORDER BY b.dateBlocage DESC")
    List<BlocageFacture> findByFactureId(@Param("factureId") Long factureId);

    @Query("SELECT COALESCE(SUM(b.montantEcart), 0) FROM BlocageFacture b WHERE b.statut = 'ACTIF'")
    BigDecimal sumMontantBlocagesActifs();

    // Méthode pour compter les blocages levés
    long countByStatut(String statut);

    // Supprimé car escalade n'existe pas dans le modèle
    List<BlocageFacture> findByStatutOrderByDateBlocageDesc(String statut);
}
