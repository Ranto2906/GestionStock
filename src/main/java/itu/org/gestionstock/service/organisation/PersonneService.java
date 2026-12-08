package itu.org.gestionstock.service.organisation;

import itu.org.gestionstock.model.organisation.Personne;
import itu.org.gestionstock.repository.organisation.PersonneRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class PersonneService {

    private final PersonneRepository personneRepository;

    public List<Personne> findAll() {
        return personneRepository.findAll();
    }

    public Optional<Personne> findById(Long id) {
        return personneRepository.findById(id);
    }

    public List<Personne> searchByNom(String nom) {
        return personneRepository.findByNomContainingIgnoreCase(nom);
    }

    public List<Personne> searchByPrenom(String prenom) {
        return personneRepository.findByPrenomContainingIgnoreCase(prenom);
    }

    public List<Personne> findByNomAndPrenom(String nom, String prenom) {
        return personneRepository.findByNomAndPrenom(nom, prenom);
    }

    public Personne save(Personne personne) {
        return personneRepository.save(personne);
    }

    public void deleteById(Long id) {
        personneRepository.deleteById(id);
    }
}
