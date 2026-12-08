package itu.org.gestionstock.repository.achat;

import itu.org.gestionstock.model.achat.BonCommande;
import itu.org.gestionstock.model.achat.DemandeAchat;
import itu.org.gestionstock.model.fournisseur.Fournisseur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface BonCommandeRepository extends JpaRepository<BonCommande, Long> {
    Optional<BonCommande> findByNumeroBc(String numeroBc);

    List<BonCommande> findByStatut(String statut);

    List<BonCommande> findByFournisseur(Fournisseur fournisseur);

    List<BonCommande> findByFournisseurIdFournisseur(Long fournisseurId);

    List<BonCommande> findByDemandeAchat(DemandeAchat demandeAchat);

    List<BonCommande> findByDemandeAchatIdDemandeAchat(Long demandeAchatId);

    List<BonCommande> findByDateCommandeBetween(LocalDate dateDebut, LocalDate dateFin);

    boolean existsByNumeroBc(String numeroBc);
}
