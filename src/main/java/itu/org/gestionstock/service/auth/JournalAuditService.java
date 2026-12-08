package itu.org.gestionstock.service.auth;

import itu.org.gestionstock.model.auth.JournalAudit;
import itu.org.gestionstock.model.auth.Utilisateur;
import itu.org.gestionstock.repository.auth.JournalAuditRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class JournalAuditService {

    private final JournalAuditRepository journalAuditRepository;

    public List<JournalAudit> findAll() {
        return journalAuditRepository.findAll();
    }

    public Optional<JournalAudit> findById(Long id) {
        return journalAuditRepository.findById(id);
    }

    public List<JournalAudit> findByUtilisateur(Utilisateur utilisateur) {
        return journalAuditRepository.findByUtilisateur(utilisateur);
    }

    public List<JournalAudit> findByUtilisateurId(Long utilisateurId) {
        return journalAuditRepository.findByUtilisateurIdUtilisateur(utilisateurId);
    }

    public List<JournalAudit> findByModule(String module) {
        return journalAuditRepository.findByModule(module);
    }

    public List<JournalAudit> findByEntite(String entite, Integer entiteId) {
        return journalAuditRepository.findByEntiteAndEntiteId(entite, entiteId);
    }

    public List<JournalAudit> findByPeriode(LocalDateTime debut, LocalDateTime fin) {
        return journalAuditRepository.findByTimestampBetween(debut, fin);
    }

    public List<JournalAudit> findByAction(String action) {
        return journalAuditRepository.findByAction(action);
    }

    public JournalAudit save(JournalAudit journalAudit) {
        return journalAuditRepository.save(journalAudit);
    }

    public void deleteById(Long id) {
        journalAuditRepository.deleteById(id);
    }
}
