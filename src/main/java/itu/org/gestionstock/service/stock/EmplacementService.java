package itu.org.gestionstock.service.stock;

import itu.org.gestionstock.model.stock.Depot;
import itu.org.gestionstock.model.stock.Emplacement;
import itu.org.gestionstock.repository.stock.EmplacementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class EmplacementService {

    private final EmplacementRepository emplacementRepository;

    public List<Emplacement> findAll() {
        return emplacementRepository.findAll();
    }

    public Optional<Emplacement> findById(Long id) {
        return emplacementRepository.findById(id);
    }

    public Optional<Emplacement> findByCodeEmplacement(String codeEmplacement) {
        return emplacementRepository.findByCodeEmplacement(codeEmplacement);
    }

    public List<Emplacement> findByDepot(Depot depot) {
        return emplacementRepository.findByDepot(depot);
    }

    public List<Emplacement> findByDepotId(Long depotId) {
        return emplacementRepository.findByDepotIdDepot(depotId);
    }

    public List<Emplacement> findByDepotAndActif(Depot depot) {
        return emplacementRepository.findByDepotAndActifTrue(depot);
    }

    public List<Emplacement> findByZone(String zone) {
        return emplacementRepository.findByZone(zone);
    }

    public List<Emplacement> findAllActifs() {
        return emplacementRepository.findByActifTrue();
    }

    public Emplacement save(Emplacement emplacement) {
        return emplacementRepository.save(emplacement);
    }

    public void deleteById(Long id) {
        emplacementRepository.deleteById(id);
    }

    public boolean existsByCodeEmplacement(String codeEmplacement) {
        return emplacementRepository.existsByCodeEmplacement(codeEmplacement);
    }
}
