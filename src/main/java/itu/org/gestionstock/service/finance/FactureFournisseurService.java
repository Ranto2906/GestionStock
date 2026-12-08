package itu.org.gestionstock.service.finance;

import itu.org.gestionstock.model.finance.FactureFournisseur;
import itu.org.gestionstock.model.fournisseur.Fournisseur;
import itu.org.gestionstock.repository.finance.FactureFournisseurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class FactureFournisseurService {

    private final FactureFournisseurRepository factureFournisseurRepository;

    public List<FactureFournisseur> findAll() {
        return factureFournisseurRepository.findAll();
    }

    public Optional<FactureFournisseur> findById(Long id) {
        return factureFournisseurRepository.findById(id);
    }

    public Optional<FactureFournisseur> findByNumeroAndFournisseur(String numero, Fournisseur fournisseur) {
        return factureFournisseurRepository.findByNumeroFactureAndFournisseur(numero, fournisseur);
    }

    public List<FactureFournisseur> findByFournisseur(Fournisseur fournisseur) {
        return factureFournisseurRepository.findByFournisseur(fournisseur);
    }

    public List<FactureFournisseur> findByFournisseurId(Long fournisseurId) {
        return factureFournisseurRepository.findByFournisseurIdFournisseur(fournisseurId);
    }

    public List<FactureFournisseur> findByStatut(String statut) {
        return factureFournisseurRepository.findByStatut(statut);
    }

    public List<FactureFournisseur> findByPeriode(LocalDate dateDebut, LocalDate dateFin) {
        return factureFournisseurRepository.findByDateFactureBetween(dateDebut, dateFin);
    }

    public List<FactureFournisseur> findByEcheanceAvant(LocalDate date) {
        return factureFournisseurRepository.findByDateEcheanceBefore(date);
    }

    public FactureFournisseur save(FactureFournisseur factureFournisseur) {
        return factureFournisseurRepository.save(factureFournisseur);
    }

    public void deleteById(Long id) {
        factureFournisseurRepository.deleteById(id);
    }
}
