package itu.org.gestionstock.repository.finance;

import itu.org.gestionstock.model.achat.BonCommande;
import itu.org.gestionstock.model.finance.FactureFournisseur;
import itu.org.gestionstock.model.fournisseur.Fournisseur;
import itu.org.gestionstock.model.achat.Reception;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface FactureFournisseurRepository extends JpaRepository<FactureFournisseur, Long> {
    Optional<FactureFournisseur> findByNumeroFactureAndFournisseur(String numeroFacture, Fournisseur fournisseur);

    List<FactureFournisseur> findByStatut(String statut);

    List<FactureFournisseur> findByFournisseur(Fournisseur fournisseur);

    List<FactureFournisseur> findByFournisseurIdFournisseur(Long fournisseurId);

    List<FactureFournisseur> findByBonCommande(BonCommande bonCommande);

    List<FactureFournisseur> findByBonCommandeIdBonCommande(Long bonCommandeId);

    List<FactureFournisseur> findByReception(Reception reception);

    List<FactureFournisseur> findByDateFactureBetween(LocalDate dateDebut, LocalDate dateFin);

    List<FactureFournisseur> findByDateEcheanceBefore(LocalDate date);

    List<FactureFournisseur> findByStatut3wayMatch(String statut3wayMatch);
}
