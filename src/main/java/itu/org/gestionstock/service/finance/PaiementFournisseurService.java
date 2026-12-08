package itu.org.gestionstock.service.finance;

import itu.org.gestionstock.model.finance.PaiementFournisseur;
import itu.org.gestionstock.model.finance.FactureFournisseur;
import itu.org.gestionstock.model.finance.Caisse;
import itu.org.gestionstock.repository.finance.PaiementFournisseurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class PaiementFournisseurService {

    private final PaiementFournisseurRepository paiementFournisseurRepository;

    public List<PaiementFournisseur> findAll() {
        return paiementFournisseurRepository.findAll();
    }

    public Optional<PaiementFournisseur> findById(Long id) {
        return paiementFournisseurRepository.findById(id);
    }

    public Optional<PaiementFournisseur> findByNumeroPaiement(String numeroPaiement) {
        return paiementFournisseurRepository.findByNumeroPaiement(numeroPaiement);
    }

    public List<PaiementFournisseur> findByFactureFournisseur(FactureFournisseur factureFournisseur) {
        return paiementFournisseurRepository.findByFactureFournisseur(factureFournisseur);
    }

    public List<PaiementFournisseur> findByFactureFournisseurId(Long factureFournisseurId) {
        return paiementFournisseurRepository.findByFactureFournisseurIdFactureFournisseur(factureFournisseurId);
    }

    public List<PaiementFournisseur> findByCaisse(Caisse caisse) {
        return paiementFournisseurRepository.findByCaisse(caisse);
    }

    public List<PaiementFournisseur> findByCaisseId(Long caisseId) {
        return paiementFournisseurRepository.findByCaisseIdCaisse(caisseId);
    }

    public List<PaiementFournisseur> findByModePaiement(String modePaiement) {
        return paiementFournisseurRepository.findByModePaiement(modePaiement);
    }

    public List<PaiementFournisseur> findByStatut(String statut) {
        return paiementFournisseurRepository.findByStatut(statut);
    }

    public List<PaiementFournisseur> findByPeriode(LocalDate dateDebut, LocalDate dateFin) {
        return paiementFournisseurRepository.findByDatePaiementBetween(dateDebut, dateFin);
    }

    public PaiementFournisseur save(PaiementFournisseur paiementFournisseur) {
        return paiementFournisseurRepository.save(paiementFournisseur);
    }

    public void deleteById(Long id) {
        paiementFournisseurRepository.deleteById(id);
    }

    public boolean existsByNumeroPaiement(String numeroPaiement) {
        return paiementFournisseurRepository.existsByNumeroPaiement(numeroPaiement);
    }
}
