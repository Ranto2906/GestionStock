package itu.org.gestionstock.service.achat;

import itu.org.gestionstock.model.achat.DemandeAchat;
import itu.org.gestionstock.model.organisation.Site;
import itu.org.gestionstock.model.auth.Utilisateur;
import itu.org.gestionstock.repository.achat.DemandeAchatRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class DemandeAchatService {

    private final DemandeAchatRepository demandeAchatRepository;

    public List<DemandeAchat> findAll() {
        return demandeAchatRepository.findAll();
    }

    public Optional<DemandeAchat> findById(Long id) {
        return demandeAchatRepository.findById(id);
    }

    public Optional<DemandeAchat> findByNumero(String numero) {
        return demandeAchatRepository.findByNumeroDa(numero);
    }

    public List<DemandeAchat> findBySite(Site site) {
        return demandeAchatRepository.findBySite(site);
    }

    public List<DemandeAchat> findBySiteId(Long siteId) {
        return demandeAchatRepository.findBySiteIdSite(siteId);
    }

    public List<DemandeAchat> findByStatut(String statut) {
        return demandeAchatRepository.findByStatut(statut);
    }

    public List<DemandeAchat> findByDemandeur(Utilisateur demandeur) {
        return demandeAchatRepository.findByDemandeur(demandeur);
    }

    public List<DemandeAchat> findByDemandeurId(Long demandeurId) {
        return demandeAchatRepository.findByDemandeurIdUtilisateur(demandeurId);
    }

    public List<DemandeAchat> findByPeriode(LocalDate dateDebut, LocalDate dateFin) {
        return demandeAchatRepository.findByDateDemandeBetween(dateDebut, dateFin);
    }

    public DemandeAchat save(DemandeAchat demandeAchat) {
        return demandeAchatRepository.save(demandeAchat);
    }

    public void deleteById(Long id) {
        demandeAchatRepository.deleteById(id);
    }

    public boolean existsByNumero(String numero) {
        return demandeAchatRepository.existsByNumeroDa(numero);
    }
}
