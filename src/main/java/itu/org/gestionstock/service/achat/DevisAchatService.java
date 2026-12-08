package itu.org.gestionstock.service.achat;

import itu.org.gestionstock.model.achat.DevisAchat;
import itu.org.gestionstock.model.fournisseur.Fournisseur;
import itu.org.gestionstock.repository.achat.DevisAchatRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class DevisAchatService {

    private final DevisAchatRepository devisAchatRepository;

    public List<DevisAchat> findAll() {
        return devisAchatRepository.findAll();
    }

    public Optional<DevisAchat> findById(Long id) {
        return devisAchatRepository.findById(id);
    }

    public Optional<DevisAchat> findByNumero(String numero) {
        return devisAchatRepository.findByNumeroDevis(numero);
    }

    public List<DevisAchat> findByFournisseur(Fournisseur fournisseur) {
        return devisAchatRepository.findByFournisseur(fournisseur);
    }

    public List<DevisAchat> findByFournisseurId(Long fournisseurId) {
        return devisAchatRepository.findByFournisseurIdFournisseur(fournisseurId);
    }

    public List<DevisAchat> findByStatut(String statut) {
        return devisAchatRepository.findByStatut(statut);
    }

    public List<DevisAchat> findByPeriode(LocalDate dateDebut, LocalDate dateFin) {
        return devisAchatRepository.findByDateDevisBetween(dateDebut, dateFin);
    }

    public DevisAchat save(DevisAchat devisAchat) {
        return devisAchatRepository.save(devisAchat);
    }

    public void deleteById(Long id) {
        devisAchatRepository.deleteById(id);
    }

    public boolean existsByNumero(String numero) {
        return devisAchatRepository.existsByNumeroDevis(numero);
    }
}
