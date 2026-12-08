package itu.org.gestionstock.repository.fournisseur;

import itu.org.gestionstock.model.fournisseur.Fournisseur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FournisseurRepository extends JpaRepository<Fournisseur, Long> {
    Optional<Fournisseur> findByCodeFournisseur(String codeFournisseur);

    List<Fournisseur> findByActifTrue();

    List<Fournisseur> findByTypeFournisseur(String typeFournisseur);

    List<Fournisseur> findByRaisonSocialeContainingIgnoreCase(String raisonSociale);

    boolean existsByCodeFournisseur(String codeFournisseur);
}
