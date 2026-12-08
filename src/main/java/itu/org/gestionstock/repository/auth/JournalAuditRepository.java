package itu.org.gestionstock.repository.auth;

import itu.org.gestionstock.model.auth.JournalAudit;
import itu.org.gestionstock.model.auth.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface JournalAuditRepository extends JpaRepository<JournalAudit, Long> {
    List<JournalAudit> findByUtilisateur(Utilisateur utilisateur);

    List<JournalAudit> findByUtilisateurIdUtilisateur(Long utilisateurId);

    List<JournalAudit> findByModule(String module);

    List<JournalAudit> findByEntiteAndEntiteId(String entite, Integer entiteId);

    List<JournalAudit> findByTimestampBetween(LocalDateTime debut, LocalDateTime fin);

    List<JournalAudit> findByAction(String action);
}
