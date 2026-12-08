package itu.org.gestionstock.repository.achat;

import itu.org.gestionstock.model.achat.ConsultationProforma;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface ConsultationProformaRepository extends JpaRepository<ConsultationProforma, Long> {
    
    Optional<ConsultationProforma> findByNumeroConsultation(String numeroConsultation);
    
    List<ConsultationProforma> findByStatut(String statut);
    
    List<ConsultationProforma> findByDemandeAchatIdDemandeAchat(Long demandeAchatId);
    
    List<ConsultationProforma> findByCreateurIdUtilisateur(Long createurId);
    
    @Query("SELECT c FROM ConsultationProforma c WHERE c.statut = 'EN_COURS' " +
           "AND c.dateLimiteReponse < :today")
    List<ConsultationProforma> findConsultationsExpirees(@Param("today") LocalDate today);
    
    @Query("SELECT c FROM ConsultationProforma c WHERE c.statut = 'EN_COURS' " +
           "AND c.nbReponsesRecues >= :minReponses")
    List<ConsultationProforma> findConsultationsAvecReponses(@Param("minReponses") Integer minReponses);
}
