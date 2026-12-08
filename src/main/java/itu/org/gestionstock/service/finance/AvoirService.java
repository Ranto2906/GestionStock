package itu.org.gestionstock.service.finance;

import itu.org.gestionstock.model.finance.Avoir;
import itu.org.gestionstock.model.client.Client;
import itu.org.gestionstock.model.finance.FactureClient;
import itu.org.gestionstock.repository.finance.AvoirRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class AvoirService {

    private final AvoirRepository avoirRepository;

    public List<Avoir> findAll() {
        return avoirRepository.findAll();
    }

    public Optional<Avoir> findById(Long id) {
        return avoirRepository.findById(id);
    }

    public Optional<Avoir> findByNumero(String numero) {
        return avoirRepository.findByNumeroAvoir(numero);
    }

    public List<Avoir> findByClient(Client client) {
        return avoirRepository.findByClient(client);
    }

    public List<Avoir> findByClientId(Long clientId) {
        return avoirRepository.findByClientIdClient(clientId);
    }

    public List<Avoir> findByFacture(FactureClient facture) {
        return avoirRepository.findByFacture(facture);
    }

    public List<Avoir> findByFactureId(Long factureId) {
        return avoirRepository.findByFactureIdFactureClient(factureId);
    }

    public List<Avoir> findByStatut(String statut) {
        return avoirRepository.findByStatut(statut);
    }

    public Avoir save(Avoir avoir) {
        return avoirRepository.save(avoir);
    }

    public void deleteById(Long id) {
        avoirRepository.deleteById(id);
    }

    public boolean existsByNumero(String numero) {
        return avoirRepository.existsByNumeroAvoir(numero);
    }
}
