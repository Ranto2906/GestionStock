package itu.org.gestionstock.repository.organisation;

import itu.org.gestionstock.model.organisation.Personne;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PersonneRepository extends JpaRepository<Personne, Long> {
    List<Personne> findByNomContainingIgnoreCase(String nom);

    List<Personne> findByPrenomContainingIgnoreCase(String prenom);

    List<Personne> findByNomAndPrenom(String nom, String prenom);
}
