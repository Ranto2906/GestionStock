package itu.org.gestionstock.repository.achat;

import itu.org.gestionstock.model.achat.BonCommande;
import itu.org.gestionstock.model.achat.LigneBonCommande;
import itu.org.gestionstock.model.achat.LigneDemandeAchat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LigneBonCommandeRepository extends JpaRepository<LigneBonCommande, Long> {
    List<LigneBonCommande> findByBonCommande(BonCommande bonCommande);

    List<LigneBonCommande> findByBonCommandeIdBonCommande(Long bonCommandeId);

    List<LigneBonCommande> findByLigneDa(LigneDemandeAchat ligneDa);

    List<LigneBonCommande> findByLigneDaIdLigneDemandeAchat(Long ligneDaId);
}
