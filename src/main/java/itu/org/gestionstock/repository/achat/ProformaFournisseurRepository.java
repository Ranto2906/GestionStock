package itu.org.gestionstock.repository.achat;

import itu.org.gestionstock.model.achat.ProformaFournisseur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProformaFournisseurRepository extends JpaRepository<ProformaFournisseur, Long> {
    
    Optional<ProformaFournisseur> findByReferenceInterne(String referenceInterne);
    
    List<ProformaFournisseur> findByConsultationIdConsultation(Long consultationId);
    
    List<ProformaFournisseur> findByFournisseurIdFournisseur(Long fournisseurId);
    
    Optional<ProformaFournisseur> findByConsultationIdConsultationAndFournisseurIdFournisseur(
        Long consultationId, Long fournisseurId);
    
    @Query("SELECT p FROM ProformaFournisseur p WHERE p.consultation.idConsultation = :consultationId " +
           "ORDER BY p.montantTtc ASC")
    List<ProformaFournisseur> findByConsultationOrderByMontant(@Param("consultationId") Long consultationId);
    
    @Query("SELECT p FROM ProformaFournisseur p WHERE p.consultation.idConsultation = :consultationId " +
           "AND p.estMoinsDisant = true")
    Optional<ProformaFournisseur> findMoinsDisant(@Param("consultationId") Long consultationId);
    
    @Query("SELECT p FROM ProformaFournisseur p WHERE p.consultation.idConsultation = :consultationId " +
           "AND p.estSelectionne = true")
    Optional<ProformaFournisseur> findSelectionne(@Param("consultationId") Long consultationId);
    
    @Query("SELECT p FROM ProformaFournisseur p WHERE p.estSelectionne = true " +
           "AND p.consultation.statut = 'VALIDEE' " +
           "AND NOT EXISTS (SELECT bc FROM BonCommande bc WHERE bc.proforma = p) " +
           "ORDER BY p.consultation.createdAt DESC")
    List<ProformaFournisseur> findProformasValidesDisponibles();
    
    @Query("SELECT COUNT(p) FROM ProformaFournisseur p WHERE p.consultation.idConsultation = :consultationId")
    long countByConsultation(@Param("consultationId") Long consultationId);
}
