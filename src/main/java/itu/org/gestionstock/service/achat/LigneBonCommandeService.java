package itu.org.gestionstock.service.achat;

import itu.org.gestionstock.model.achat.BonCommande;
import itu.org.gestionstock.model.achat.LigneBonCommande;
import itu.org.gestionstock.repository.achat.LigneBonCommandeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class LigneBonCommandeService {

    private final LigneBonCommandeRepository ligneBonCommandeRepository;

    public List<LigneBonCommande> findAll() {
        return ligneBonCommandeRepository.findAll();
    }

    public Optional<LigneBonCommande> findById(Long id) {
        return ligneBonCommandeRepository.findById(id);
    }

    public List<LigneBonCommande> findByBonCommande(BonCommande bonCommande) {
        return ligneBonCommandeRepository.findByBonCommande(bonCommande);
    }

    public List<LigneBonCommande> findByBonCommandeId(Long bonCommandeId) {
        return ligneBonCommandeRepository.findByBonCommandeIdBonCommande(bonCommandeId);
    }

    public LigneBonCommande save(LigneBonCommande ligneBonCommande) {
        return ligneBonCommandeRepository.save(ligneBonCommande);
    }

    public void deleteById(Long id) {
        ligneBonCommandeRepository.deleteById(id);
    }
}
