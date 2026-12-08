package itu.org.gestionstock.repository.achat;

import itu.org.gestionstock.model.achat.HabilitationSignature;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface HabilitationSignatureRepository extends JpaRepository<HabilitationSignature, Long> {

    @Query("SELECT h FROM HabilitationSignature h WHERE h.utilisateur.idUtilisateur = :utilisateurId " +
           "AND h.typeDocument = :typeDocument AND h.entiteLegale.idEntiteLegale = :entiteId " +
           "AND h.actif = true AND (h.dateFin IS NULL OR h.dateFin >= CURRENT_DATE)")
    Optional<HabilitationSignature> findByUtilisateurAndTypeDocumentAndEntite(
        @Param("utilisateurId") Long utilisateurId,
        @Param("typeDocument") String typeDocument,
        @Param("entiteId") Long entiteId);

    @Query("SELECT h.entiteLegale.idEntiteLegale FROM HabilitationSignature h " +
           "WHERE h.utilisateur.idUtilisateur = :utilisateurId " +
           "AND h.typeDocument = :typeDocument " +
           "AND h.actif = true AND (h.dateFin IS NULL OR h.dateFin >= CURRENT_DATE)")
    List<Long> findEntitesHabiliteesForUtilisateur(
        @Param("utilisateurId") Long utilisateurId,
        @Param("typeDocument") String typeDocument);

    List<HabilitationSignature> findByUtilisateurIdUtilisateur(Long utilisateurId);

    List<HabilitationSignature> findByTypeDocumentAndActifTrue(String typeDocument);
}
