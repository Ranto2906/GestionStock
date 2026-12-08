package itu.org.gestionstock.repository.achat;

import itu.org.gestionstock.model.achat.SignatureBonCommande;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SignatureBonCommandeRepository extends JpaRepository<SignatureBonCommande, Long> {
    
    List<SignatureBonCommande> findByBonCommandeIdBonCommandeOrderByOrdreSignatureAsc(Long bonCommandeId);
    
    List<SignatureBonCommande> findByBonCommandeIdBonCommande(Long bonCommandeId);
    
    List<SignatureBonCommande> findBySignataireIdUtilisateur(Long signataireId);
    
    @Query("SELECT COUNT(s) FROM SignatureBonCommande s WHERE s.bonCommande.idBonCommande = :bcId")
    long countSignaturesForBc(@Param("bcId") Long bonCommandeId);
    
    @Query("SELECT s FROM SignatureBonCommande s WHERE s.bonCommande.idBonCommande = :bcId " +
           "AND s.typeSignature = :type")
    List<SignatureBonCommande> findByBcAndType(
        @Param("bcId") Long bonCommandeId, 
        @Param("type") String typeSignature);
    
    boolean existsByBonCommandeIdBonCommandeAndSignataireIdUtilisateur(
        Long bonCommandeId, Long signataireId);
}
