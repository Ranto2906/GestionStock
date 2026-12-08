package itu.org.gestionstock.repository.auth;

import itu.org.gestionstock.model.auth.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {
    Optional<Utilisateur> findByUsername(String username);

    List<Utilisateur> findByActifTrue();

    boolean existsByUsername(String username);
}
