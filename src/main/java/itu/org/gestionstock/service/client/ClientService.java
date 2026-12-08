package itu.org.gestionstock.service.client;

import itu.org.gestionstock.model.client.Client;
import itu.org.gestionstock.model.client.TypeClient;
import itu.org.gestionstock.model.finance.FactureClient;
import itu.org.gestionstock.model.vente.CommandeClient;
import itu.org.gestionstock.repository.client.ClientRepository;
import itu.org.gestionstock.repository.client.TypeClientRepository;
import itu.org.gestionstock.repository.finance.FactureClientRepository;
import itu.org.gestionstock.repository.finance.PaiementClientRepository;
import itu.org.gestionstock.repository.vente.CommandeClientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class ClientService {

    private final ClientRepository clientRepository;
    private final TypeClientRepository typeClientRepository;
    private final CommandeClientRepository commandeClientRepository;
    private final FactureClientRepository factureClientRepository;
    private final PaiementClientRepository paiementClientRepository;

    public List<Client> findAll() {
        return clientRepository.findAll();
    }

    public Page<Client> findAll(Pageable pageable) {
        return clientRepository.findAll(pageable);
    }

    public Optional<Client> findById(Long id) {
        return clientRepository.findById(id);
    }

    public Optional<Client> findByCodeClient(String codeClient) {
        return clientRepository.findByCodeClient(codeClient);
    }

    public List<Client> findAllActifs() {
        return clientRepository.findByActifTrue();
    }

    public List<Client> findByTypeClient(TypeClient typeClient) {
        return clientRepository.findByTypeClient(typeClient);
    }

    public Page<Client> findByTypeClient(Long typeClientId, Pageable pageable) {
        return clientRepository.findByTypeClientIdTypeClient(typeClientId, pageable);
    }

    public List<Client> findByTypeClientId(Long typeClientId) {
        return clientRepository.findByTypeClientIdTypeClient(typeClientId);
    }

    public Page<Client> findByActif(Boolean actif, Pageable pageable) {
        return clientRepository.findByActif(actif, pageable);
    }

    public Page<Client> search(String search, Pageable pageable) {
        return clientRepository.findByRaisonSocialeContainingIgnoreCaseOrCodeClientContainingIgnoreCase(search, search,
                pageable);
    }

    public List<Client> searchByRaisonSociale(String raisonSociale) {
        return clientRepository.findByRaisonSocialeContainingIgnoreCase(raisonSociale);
    }

    public List<Client> searchByRaisonSocialeOrCode(String query) {
        return clientRepository.findByRaisonSocialeContainingIgnoreCaseOrCodeClientContainingIgnoreCase(query, query);
    }

    public Client save(Client client) {
        return clientRepository.save(client);
    }

    public void deleteById(Long id) {
        clientRepository.deleteById(id);
    }

    public boolean existsByCodeClient(String codeClient) {
        return clientRepository.existsByCodeClient(codeClient);
    }

    // ==================== GÉNÉRATION DE CODE ====================

    public String generateCode() {
        String prefix = "CLI-" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyMM")) + "-";
        long count = clientRepository.countByCodeClientStartingWith(prefix);
        return prefix + String.format("%04d", count + 1);
    }

    // ==================== TOGGLE ACTIF ====================

    public void toggleActif(Long id) {
        clientRepository.findById(id).ifPresent(client -> {
            client.setActif(!Boolean.TRUE.equals(client.getActif()));
            clientRepository.save(client);
        });
    }

    // ==================== COMMANDES CLIENT ====================

    public List<CommandeClient> getCommandesClient(Long clientId) {
        return commandeClientRepository.findByClientIdClient(clientId);
    }

    // ==================== FACTURES CLIENT ====================

    public List<FactureClient> getFacturesClient(Long clientId) {
        return factureClientRepository.findByClientIdClient(clientId);
    }

    // ==================== STATISTIQUES CLIENT ====================

    public Map<String, Object> getStatistiquesClient(Long clientId) {
        Map<String, Object> stats = new HashMap<>();

        List<CommandeClient> commandes = commandeClientRepository.findByClientIdClient(clientId);
        List<FactureClient> factures = factureClientRepository.findByClientIdClient(clientId);

        stats.put("nombreCommandes", commandes.size());
        stats.put("nombreFactures", factures.size());

        BigDecimal totalCommandes = commandes.stream()
                .filter(c -> c.getMontantTtc() != null)
                .map(CommandeClient::getMontantTtc)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        stats.put("totalCommandes", totalCommandes);

        BigDecimal totalFactures = factures.stream()
                .filter(f -> f.getMontantTtc() != null && !"ANNULEE".equals(f.getStatut()))
                .map(FactureClient::getMontantTtc)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        stats.put("totalFactures", totalFactures);

        // Calcul du total payé par le client
        BigDecimal totalPaye = paiementClientRepository.sumMontantByClientId(clientId);
        stats.put("totalPaye", totalPaye != null ? totalPaye : BigDecimal.ZERO);

        // Calcul de l'encours client (facturé - payé)
        BigDecimal encours = totalFactures.subtract(totalPaye != null ? totalPaye : BigDecimal.ZERO);
        stats.put("encours", encours.max(BigDecimal.ZERO));

        return stats;
    }
}
