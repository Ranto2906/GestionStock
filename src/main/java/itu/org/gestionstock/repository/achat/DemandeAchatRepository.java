package itu.org.gestionstock.repository.achat;

import itu.org.gestionstock.model.achat.DemandeAchat;
import itu.org.gestionstock.model.organisation.Departement;
import itu.org.gestionstock.model.organisation.Site;
import itu.org.gestionstock.model.auth.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface DemandeAchatRepository extends JpaRepository<DemandeAchat, Long> {
    Optional<DemandeAchat> findByNumeroDa(String numeroDa);

    List<DemandeAchat> findByStatut(String statut);

    List<DemandeAchat> findByDemandeur(Utilisateur demandeur);

    List<DemandeAchat> findByDemandeurIdUtilisateur(Long demandeurId);

    List<DemandeAchat> findByDepartement(Departement departement);

    List<DemandeAchat> findByDepartementIdDepartement(Long departementId);

    List<DemandeAchat> findBySite(Site site);

    List<DemandeAchat> findBySiteIdSite(Long siteId);

    List<DemandeAchat> findByDateDemandeBetween(LocalDate dateDebut, LocalDate dateFin);

    List<DemandeAchat> findByPriorite(String priorite);

    boolean existsByNumeroDa(String numeroDa);
}
