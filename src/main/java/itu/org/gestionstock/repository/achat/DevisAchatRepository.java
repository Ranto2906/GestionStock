package itu.org.gestionstock.repository.achat;

import itu.org.gestionstock.model.achat.DevisAchat;
import itu.org.gestionstock.model.fournisseur.Fournisseur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface DevisAchatRepository extends JpaRepository<DevisAchat, Long> {
    Optional<DevisAchat> findByNumeroDevis(String numeroDevis);

    List<DevisAchat> findByFournisseur(Fournisseur fournisseur);

    List<DevisAchat> findByFournisseurIdFournisseur(Long fournisseurId);

    List<DevisAchat> findByStatut(String statut);

    List<DevisAchat> findByDateDevisBetween(LocalDate dateDebut, LocalDate dateFin);

    boolean existsByNumeroDevis(String numeroDevis);
}
