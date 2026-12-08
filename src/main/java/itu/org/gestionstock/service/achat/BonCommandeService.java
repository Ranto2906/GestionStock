package itu.org.gestionstock.service.achat;

import itu.org.gestionstock.model.achat.BonCommande;
import itu.org.gestionstock.model.fournisseur.Fournisseur;
import itu.org.gestionstock.model.achat.DemandeAchat;
import itu.org.gestionstock.repository.achat.BonCommandeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class BonCommandeService {

    private final BonCommandeRepository bonCommandeRepository;

    public List<BonCommande> findAll() {
        return bonCommandeRepository.findAll();
    }

    public Optional<BonCommande> findById(Long id) {
        return bonCommandeRepository.findById(id);
    }

    public Optional<BonCommande> findByNumero(String numero) {
        return bonCommandeRepository.findByNumeroBc(numero);
    }

    public List<BonCommande> findByFournisseur(Fournisseur fournisseur) {
        return bonCommandeRepository.findByFournisseur(fournisseur);
    }

    public List<BonCommande> findByFournisseurId(Long fournisseurId) {
        return bonCommandeRepository.findByFournisseurIdFournisseur(fournisseurId);
    }

    public List<BonCommande> findByDemandeAchat(DemandeAchat demandeAchat) {
        return bonCommandeRepository.findByDemandeAchat(demandeAchat);
    }

    public List<BonCommande> findByDemandeAchatId(Long demandeAchatId) {
        return bonCommandeRepository.findByDemandeAchatIdDemandeAchat(demandeAchatId);
    }

    public List<BonCommande> findByStatut(String statut) {
        return bonCommandeRepository.findByStatut(statut);
    }

    public List<BonCommande> findByPeriode(LocalDate dateDebut, LocalDate dateFin) {
        return bonCommandeRepository.findByDateCommandeBetween(dateDebut, dateFin);
    }

    public BonCommande save(BonCommande bonCommande) {
        return bonCommandeRepository.save(bonCommande);
    }

    public void deleteById(Long id) {
        bonCommandeRepository.deleteById(id);
    }

    public boolean existsByNumero(String numero) {
        return bonCommandeRepository.existsByNumeroBc(numero);
    }
}
