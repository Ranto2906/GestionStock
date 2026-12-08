package itu.org.gestionstock.service.organisation;

import itu.org.gestionstock.model.organisation.EntiteLegale;
import itu.org.gestionstock.repository.organisation.EntiteLegaleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class EntiteLegaleService {

    private final EntiteLegaleRepository entiteLegaleRepository;

    public List<EntiteLegale> findAll() {
        return entiteLegaleRepository.findAll();
    }

    public Optional<EntiteLegale> findById(Long id) {
        return entiteLegaleRepository.findById(id);
    }

    public Optional<EntiteLegale> findByCode(String code) {
        return entiteLegaleRepository.findByCode(code);
    }

    public List<EntiteLegale> findAllActive() {
        return entiteLegaleRepository.findByActiveTrue();
    }

    public List<EntiteLegale> findByPays(String pays) {
        return entiteLegaleRepository.findByPaysIgnoreCase(pays);
    }

    public EntiteLegale save(EntiteLegale entiteLegale) {
        return entiteLegaleRepository.save(entiteLegale);
    }

    public void deleteById(Long id) {
        entiteLegaleRepository.deleteById(id);
    }

    public boolean existsByCode(String code) {
        return entiteLegaleRepository.existsByCode(code);
    }
}
