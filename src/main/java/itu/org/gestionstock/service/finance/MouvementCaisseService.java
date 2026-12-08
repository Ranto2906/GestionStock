package itu.org.gestionstock.service.finance;

import itu.org.gestionstock.model.finance.MouvementCaisse;
import itu.org.gestionstock.model.finance.Caisse;
import itu.org.gestionstock.model.auth.Utilisateur;
import itu.org.gestionstock.repository.finance.MouvementCaisseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class MouvementCaisseService {

    private final MouvementCaisseRepository mouvementCaisseRepository;

    public List<MouvementCaisse> findAll() {
        return mouvementCaisseRepository.findAll();
    }

    public Optional<MouvementCaisse> findById(Long id) {
        return mouvementCaisseRepository.findById(id);
    }

    public List<MouvementCaisse> findByCaisse(Caisse caisse) {
        return mouvementCaisseRepository.findByCaisse(caisse);
    }

    public List<MouvementCaisse> findByCaisseId(Long caisseId) {
        return mouvementCaisseRepository.findByCaisseIdCaisse(caisseId);
    }

    public List<MouvementCaisse> findByTypeMouvement(String typeMouvement) {
        return mouvementCaisseRepository.findByTypeMouvement(typeMouvement);
    }

    public List<MouvementCaisse> findBySens(String sens) {
        return mouvementCaisseRepository.findBySens(sens);
    }

    public List<MouvementCaisse> findByUtilisateur(Utilisateur utilisateur) {
        return mouvementCaisseRepository.findByUtilisateur(utilisateur);
    }

    public List<MouvementCaisse> findByUtilisateurId(Long utilisateurId) {
        return mouvementCaisseRepository.findByUtilisateurIdUtilisateur(utilisateurId);
    }

    public List<MouvementCaisse> findByPeriode(LocalDateTime dateDebut, LocalDateTime dateFin) {
        return mouvementCaisseRepository.findByDateMouvementBetween(dateDebut, dateFin);
    }

    public MouvementCaisse save(MouvementCaisse mouvementCaisse) {
        return mouvementCaisseRepository.save(mouvementCaisse);
    }

    public void deleteById(Long id) {
        mouvementCaisseRepository.deleteById(id);
    }
}
