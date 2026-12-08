package itu.org.gestionstock.repository.achat;

import itu.org.gestionstock.model.achat.ControleSeparationTaches;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ControleSeparationTachesRepository extends JpaRepository<ControleSeparationTaches, Long> {

    @Query("SELECT c FROM ControleSeparationTaches c WHERE c.documentId = :documentId AND c.documentType = :documentType")
    List<ControleSeparationTaches> findByDocumentAndType(
        @Param("documentId") Long documentId, 
        @Param("documentType") String documentType);

    @Query("SELECT c FROM ControleSeparationTaches c WHERE c.utilisateurAction1.idUtilisateur = :utilisateurId " +
           "AND c.documentId = :documentId AND c.documentType = :documentType")
    List<ControleSeparationTaches> findByUtilisateurAndDocument(
        @Param("utilisateurId") Long utilisateurId,
        @Param("documentId") Long documentId,
        @Param("documentType") String documentType);

    List<ControleSeparationTaches> findByStatut(String statut);

    @Query("SELECT c FROM ControleSeparationTaches c WHERE c.statut = 'VIOLATION' " +
           "AND c.dateControle BETWEEN :debut AND :fin")
    List<ControleSeparationTaches> findViolationsByPeriode(
        @Param("debut") LocalDateTime debut, 
        @Param("fin") LocalDateTime fin);

    List<ControleSeparationTaches> findByUtilisateurAction1IdUtilisateur(Long utilisateurId);
}
