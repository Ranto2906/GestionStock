package itu.org.gestionstock.service.fournisseur;

import itu.org.gestionstock.model.fournisseur.Fournisseur;
import itu.org.gestionstock.repository.fournisseur.FournisseurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class FournisseurService {

    private final FournisseurRepository fournisseurRepository;

    public List<Fournisseur> findAll() {
        return fournisseurRepository.findAll();
    }

    public Optional<Fournisseur> findById(Long id) {
        return fournisseurRepository.findById(id);
    }

    public Optional<Fournisseur> findByCodeFournisseur(String codeFournisseur) {
        return fournisseurRepository.findByCodeFournisseur(codeFournisseur);
    }

    public List<Fournisseur> findAllActifs() {
        return fournisseurRepository.findByActifTrue();
    }

    public List<Fournisseur> findByTypeFournisseur(String typeFournisseur) {
        return fournisseurRepository.findByTypeFournisseur(typeFournisseur);
    }

    public List<Fournisseur> searchByRaisonSociale(String raisonSociale) {
        return fournisseurRepository.findByRaisonSocialeContainingIgnoreCase(raisonSociale);
    }

    public Fournisseur save(Fournisseur fournisseur) {
        return fournisseurRepository.save(fournisseur);
    }

    public void deleteById(Long id) {
        fournisseurRepository.deleteById(id);
    }

    public boolean existsByCodeFournisseur(String codeFournisseur) {
        return fournisseurRepository.existsByCodeFournisseur(codeFournisseur);
    }
}
