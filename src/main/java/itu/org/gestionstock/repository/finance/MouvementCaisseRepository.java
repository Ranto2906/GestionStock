package itu.org.gestionstock.repository.finance;

import itu.org.gestionstock.model.finance.Caisse;
import itu.org.gestionstock.model.finance.MouvementCaisse;
import itu.org.gestionstock.model.auth.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface MouvementCaisseRepository extends JpaRepository<MouvementCaisse, Long> {
    Optional<MouvementCaisse> findByNumeroMouvement(String numeroMouvement);

    List<MouvementCaisse> findByCaisse(Caisse caisse);

    List<MouvementCaisse> findByCaisseIdCaisse(Long caisseId);

    List<MouvementCaisse> findByTypeMouvement(String typeMouvement);

    List<MouvementCaisse> findBySens(String sens);

    List<MouvementCaisse> findByUtilisateur(Utilisateur utilisateur);

    List<MouvementCaisse> findByUtilisateurIdUtilisateur(Long utilisateurId);

    List<MouvementCaisse> findByDateMouvementBetween(LocalDateTime dateDebut, LocalDateTime dateFin);

    boolean existsByNumeroMouvement(String numeroMouvement);
}
