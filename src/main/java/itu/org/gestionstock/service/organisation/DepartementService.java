package itu.org.gestionstock.service.organisation;

import itu.org.gestionstock.model.organisation.Departement;
import itu.org.gestionstock.repository.organisation.DepartementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class DepartementService {

    private final DepartementRepository departementRepository;

    public List<Departement> findAll() {
        return departementRepository.findAll();
    }

    public Optional<Departement> findById(Long id) {
        return departementRepository.findById(id);
    }

    public Optional<Departement> findByNomDepartement(String nomDepartement) {
        return departementRepository.findByNomDepartement(nomDepartement);
    }

    public Departement save(Departement departement) {
        return departementRepository.save(departement);
    }

    public void deleteById(Long id) {
        departementRepository.deleteById(id);
    }

    public boolean existsByNomDepartement(String nomDepartement) {
        return departementRepository.existsByNomDepartement(nomDepartement);
    }
}
