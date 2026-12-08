package itu.org.gestionstock.service.organisation;

import itu.org.gestionstock.model.organisation.Employe;
import itu.org.gestionstock.model.organisation.Departement;
import itu.org.gestionstock.model.organisation.Site;
import itu.org.gestionstock.repository.organisation.EmployeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class EmployeService {

    private final EmployeRepository employeRepository;

    public List<Employe> findAll() {
        return employeRepository.findAll();
    }

    public Optional<Employe> findById(Long id) {
        return employeRepository.findById(id);
    }

    public Optional<Employe> findByPersonneId(Long personneId) {
        return employeRepository.findByPersonneIdPersonne(personneId);
    }

    public Optional<Employe> findByUtilisateurId(Long utilisateurId) {
        return employeRepository.findByUtilisateurIdUtilisateur(utilisateurId);
    }

    public List<Employe> findByDepartement(Departement departement) {
        return employeRepository.findByDepartement(departement);
    }

    public List<Employe> findByDepartementId(Long departementId) {
        return employeRepository.findByDepartementIdDepartement(departementId);
    }

    public List<Employe> findBySite(Site site) {
        return employeRepository.findBySite(site);
    }

    public List<Employe> findBySiteId(Long siteId) {
        return employeRepository.findBySiteIdSite(siteId);
    }

    public List<Employe> findEmployesActifs() {
        return employeRepository.findByDateFinContratIsNull();
    }

    public Employe save(Employe employe) {
        return employeRepository.save(employe);
    }

    public void deleteById(Long id) {
        employeRepository.deleteById(id);
    }
}
