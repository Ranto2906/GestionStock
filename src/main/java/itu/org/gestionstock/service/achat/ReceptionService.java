package itu.org.gestionstock.service.achat;

import itu.org.gestionstock.model.achat.Reception;
import itu.org.gestionstock.model.achat.BonCommande;
import itu.org.gestionstock.model.stock.Depot;
import itu.org.gestionstock.repository.achat.ReceptionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class ReceptionService {

    private final ReceptionRepository receptionRepository;

    public List<Reception> findAll() {
        return receptionRepository.findAll();
    }

    public Optional<Reception> findById(Long id) {
        return receptionRepository.findById(id);
    }

    public Optional<Reception> findByNumero(String numero) {
        return receptionRepository.findByNumeroReception(numero);
    }

    public List<Reception> findByBonCommande(BonCommande bonCommande) {
        return receptionRepository.findByBonCommande(bonCommande);
    }

    public List<Reception> findByBonCommandeId(Long bonCommandeId) {
        return receptionRepository.findByBonCommandeIdBonCommande(bonCommandeId);
    }

    public List<Reception> findByDepot(Depot depot) {
        return receptionRepository.findByDepot(depot);
    }

    public List<Reception> findByDepotId(Long depotId) {
        return receptionRepository.findByDepotIdDepot(depotId);
    }

    public List<Reception> findByStatut(String statut) {
        return receptionRepository.findByStatut(statut);
    }

    public List<Reception> findByPeriode(LocalDate dateDebut, LocalDate dateFin) {
        return receptionRepository.findByDateReceptionBetween(dateDebut, dateFin);
    }

    public Reception save(Reception reception) {
        return receptionRepository.save(reception);
    }

    public void deleteById(Long id) {
        receptionRepository.deleteById(id);
    }

    public boolean existsByNumero(String numero) {
        return receptionRepository.existsByNumeroReception(numero);
    }
}
