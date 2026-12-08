package itu.org.gestionstock.repository.achat;

import itu.org.gestionstock.model.achat.ThreeWayMatch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ThreeWayMatchRepository extends JpaRepository<ThreeWayMatch, Long> {
    
    Optional<ThreeWayMatch> findByLigneBcIdLigneBonCommande(Long ligneBcId);
    
    List<ThreeWayMatch> findByStatutMatch(String statutMatch);
    
    @Query("SELECT t FROM ThreeWayMatch t WHERE t.validationRequise = true AND t.validePar IS NULL")
    List<ThreeWayMatch> findMatchsEnAttenteValidation();
    
    @Query("SELECT t FROM ThreeWayMatch t WHERE t.validationRequise = true AND t.validePar IS NULL")
    List<ThreeWayMatch> findRapprochementsEnAttente();
    
    @Query("SELECT t FROM ThreeWayMatch t WHERE t.ligneBc.bonCommande.idBonCommande = :bcId")
    List<ThreeWayMatch> findByBonCommande(@Param("bcId") Long bonCommandeId);
    
    @Query("SELECT t FROM ThreeWayMatch t WHERE t.ligneFacture.factureFournisseur.idFactureFournisseur = :factureId")
    List<ThreeWayMatch> findByFacture(@Param("factureId") Long factureId);
    
    @Query("SELECT t FROM ThreeWayMatch t WHERE t.ligneFacture.factureFournisseur.idFactureFournisseur = :factureId")
    List<ThreeWayMatch> findByFactureFournisseurIdFactureFournisseur(@Param("factureId") Long factureId);
    
    @Query("SELECT COUNT(t) FROM ThreeWayMatch t WHERE t.statutMatch = 'ECART_DETECTE'")
    long countEcartsNonResolus();
}
