package itu.org.gestionstock.repository.achat;

import itu.org.gestionstock.model.achat.HistoriqueApprobation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HistoriqueApprobationRepository extends JpaRepository<HistoriqueApprobation, Long> {
    
    List<HistoriqueApprobation> findByTypeDocumentAndDocumentIdOrderByDateDecisionDesc(
        String typeDocument, Long documentId);
    
    List<HistoriqueApprobation> findByApprobateurIdUtilisateurOrderByDateDecisionDesc(Long approbateurId);
    
    @Query("SELECT h FROM HistoriqueApprobation h WHERE h.typeDocument = :type AND h.documentId = :docId " +
           "AND h.decision = 'APPROUVE' ORDER BY h.niveauValidation DESC")
    List<HistoriqueApprobation> findApprobationsForDocument(
        @Param("type") String typeDocument, 
        @Param("docId") Long documentId);
    
    @Query("SELECT COUNT(h) FROM HistoriqueApprobation h WHERE h.typeDocument = :type " +
           "AND h.documentId = :docId AND h.decision = 'APPROUVE'")
    long countApprobationsForDocument(
        @Param("type") String typeDocument, 
        @Param("docId") Long documentId);
    
    boolean existsByTypeDocumentAndDocumentIdAndApprobateurIdUtilisateur(
        String typeDocument, Long documentId, Long approbateurId);
}
