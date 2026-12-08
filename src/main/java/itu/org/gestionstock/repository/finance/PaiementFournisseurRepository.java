package itu.org.gestionstock.repository.finance;

import itu.org.gestionstock.model.finance.Caisse;
import itu.org.gestionstock.model.finance.FactureFournisseur;
import itu.org.gestionstock.model.finance.PaiementFournisseur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface PaiementFournisseurRepository extends JpaRepository<PaiementFournisseur, Long> {
    Optional<PaiementFournisseur> findByNumeroPaiement(String numeroPaiement);

    List<PaiementFournisseur> findByStatut(String statut);

    List<PaiementFournisseur> findByFactureFournisseur(FactureFournisseur factureFournisseur);

    List<PaiementFournisseur> findByFactureFournisseurIdFactureFournisseur(Long factureFournisseurId);

    List<PaiementFournisseur> findByCaisse(Caisse caisse);

    List<PaiementFournisseur> findByCaisseIdCaisse(Long caisseId);

    List<PaiementFournisseur> findByModePaiement(String modePaiement);

    List<PaiementFournisseur> findByDatePaiementBetween(LocalDate dateDebut, LocalDate dateFin);

    boolean existsByNumeroPaiement(String numeroPaiement);
}
