package itu.org.gestionstock.service.vente;

import itu.org.gestionstock.model.vente.CommandeClient;
import itu.org.gestionstock.model.vente.LigneCommandeClient;
import itu.org.gestionstock.model.vente.Livraison;
import itu.org.gestionstock.model.vente.LigneLivraison;
import itu.org.gestionstock.model.client.Client;
import itu.org.gestionstock.repository.vente.CommandeClientRepository;
import itu.org.gestionstock.repository.vente.LigneCommandeClientRepository;
import itu.org.gestionstock.repository.vente.LivraisonRepository;
import itu.org.gestionstock.repository.vente.LigneLivraisonRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class CommandeClientService {

    private final CommandeClientRepository commandeClientRepository;
    private final LigneCommandeClientRepository ligneCommandeClientRepository;
    private final LivraisonRepository livraisonRepository;
    private final LigneLivraisonRepository ligneLivraisonRepository;

    public Page<CommandeClient> findAll(Pageable pageable) {
        return commandeClientRepository.findAll(pageable);
    }

    public List<CommandeClient> findAll() {
        return commandeClientRepository.findAll();
    }

    public Optional<CommandeClient> findById(Long id) {
        return commandeClientRepository.findById(id);
    }

    public Optional<CommandeClient> findByNumero(String numero) {
        return commandeClientRepository.findByNumeroCommande(numero);
    }

    public List<CommandeClient> findByClient(Client client) {
        return commandeClientRepository.findByClient(client);
    }

    public Page<CommandeClient> findByClientId(Long clientId, Pageable pageable) {
        return commandeClientRepository.findByClientIdClient(clientId, pageable);
    }

    public Page<CommandeClient> findByStatut(String statut, Pageable pageable) {
        return commandeClientRepository.findByStatut(statut, pageable);
    }

    public List<CommandeClient> findByPeriode(LocalDate dateDebut, LocalDate dateFin) {
        return commandeClientRepository.findByDateCommandeBetween(dateDebut, dateFin);
    }

    public CommandeClient save(CommandeClient commandeClient) {
        return commandeClientRepository.save(commandeClient);
    }

    public void deleteById(Long id) {
        ligneCommandeClientRepository.deleteByCommandeIdCommandeClient(id);
        commandeClientRepository.deleteById(id);
    }

    public boolean existsByNumero(String numero) {
        return commandeClientRepository.existsByNumeroCommande(numero);
    }

    /**
     * Générer un numéro de commande unique
     */
    public String generateNumero() {
        String prefix = "CMD-" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMM")) + "-";
        long count = commandeClientRepository.countByNumeroCommandeStartingWith(prefix);
        return prefix + String.format("%04d", count + 1);
    }

    /**
     * Compter les commandes par statuts
     */
    public long countByStatuts(List<String> statuts) {
        return statuts.stream()
                .mapToLong(s -> commandeClientRepository.countByStatut(s))
                .sum();
    }

    /**
     * Compter les commandes par statut
     */
    public long countByStatut(String statut) {
        return commandeClientRepository.countByStatut(statut);
    }

    /**
     * Compter les commandes en retard
     */
    public long countEnRetard() {
        return commandeClientRepository.countByDateLivraisonSouhaiteeBeforeAndStatutIn(
                LocalDate.now(),
                List.of("VALIDEE", "EN_PREPARATION", "EN_COURS_LIVRAISON"));
    }

    /**
     * Calculer le taux d'annulation
     */
    public BigDecimal calculerTauxAnnulation() {
        long total = commandeClientRepository.count();
        if (total == 0)
            return BigDecimal.ZERO;

        long annulees = commandeClientRepository.countByStatut("ANNULEE");
        return new BigDecimal(annulees)
                .divide(new BigDecimal(total), 4, RoundingMode.HALF_UP)
                .multiply(new BigDecimal("100"));
    }

    /**
     * Changer le statut d'une commande
     */
    public void changerStatut(Long id, String nouveauStatut) {
        CommandeClient commande = commandeClientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Commande non trouvée"));

        String statutActuel = commande.getStatut();
        if (!isTransitionValide(statutActuel, nouveauStatut)) {
            throw new RuntimeException("Transition de statut invalide: " + statutActuel + " -> " + nouveauStatut);
        }

        commande.setStatut(nouveauStatut);
        commandeClientRepository.save(commande);
        log.info("Commande {} passée au statut {}", commande.getNumeroCommande(), nouveauStatut);
    }

    private boolean isTransitionValide(String actuel, String nouveau) {
        return switch (actuel) {
            case "BROUILLON" -> List.of("EN_ATTENTE_VALIDATION", "VALIDEE", "ANNULEE").contains(nouveau);
            case "EN_ATTENTE_VALIDATION" -> List.of("VALIDEE", "ANNULEE").contains(nouveau);
            case "VALIDEE" -> List.of("EN_PREPARATION", "ANNULEE").contains(nouveau);
            case "EN_PREPARATION" -> List.of("EN_COURS_LIVRAISON", "ANNULEE").contains(nouveau);
            case "EN_COURS_LIVRAISON" -> List.of("LIVREE", "PARTIELLEMENT_LIVREE").contains(nouveau);
            case "LIVREE" -> List.of("FACTUREE").contains(nouveau);
            case "PARTIELLEMENT_LIVREE" -> List.of("LIVREE", "ANNULEE").contains(nouveau);
            default -> false;
        };
    }

    /**
     * Annuler une commande
     */
    public void annuler(Long id, String motif) {
        CommandeClient commande = commandeClientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Commande non trouvée"));

        if (List.of("LIVREE", "FACTUREE").contains(commande.getStatut())) {
            throw new RuntimeException("Impossible d'annuler une commande livrée ou facturée");
        }

        commande.setStatut("ANNULEE");
        commande.setMotifAnnulation(motif);
        commandeClientRepository.save(commande);

        log.info("Commande {} annulée. Motif: {}", commande.getNumeroCommande(), motif);
    }

    /**
     * Valider une remise exceptionnelle (simplifié)
     */
    public void validerRemise(Long id) {
        CommandeClient commande = commandeClientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Commande non trouvée"));

        if ("EN_ATTENTE_VALIDATION".equals(commande.getStatut())) {
            commande.setStatut("BROUILLON");
        }
        commandeClientRepository.save(commande);

        log.info("Remise validée pour la commande {}", commande.getNumeroCommande());
    }

    /**
     * Créer une livraison depuis une commande
     */
    public Long creerLivraison(Long commandeId) {
        CommandeClient commande = commandeClientRepository.findById(commandeId)
                .orElseThrow(() -> new RuntimeException("Commande non trouvée"));

        if (!List.of("VALIDEE", "EN_PREPARATION", "PARTIELLEMENT_LIVREE").contains(commande.getStatut())) {
            throw new RuntimeException("La commande doit être validée pour créer une livraison");
        }

        // Créer la livraison
        Livraison livraison = new Livraison();
        livraison.setCommande(commande);
        livraison.setClient(commande.getClient());
        livraison.setNumeroLivraison(generateNumeroLivraison());
        livraison.setDateLivraison(LocalDate.now());
        livraison.setStatut("EN_PREPARATION");
        livraison.setAdresseLivraison(commande.getClient().getAdresseLivraison());

        Livraison savedLivraison = livraisonRepository.save(livraison);

        // Créer les lignes de livraison pour les quantités restantes
        List<LigneCommandeClient> lignesCommande = ligneCommandeClientRepository
                .findByCommandeIdCommandeClient(commandeId);
        for (LigneCommandeClient ligneCommande : lignesCommande) {
            BigDecimal quantiteRestante = ligneCommande.getQuantiteCommandee()
                    .subtract(ligneCommande.getQuantiteLivree() != null ? ligneCommande.getQuantiteLivree()
                            : BigDecimal.ZERO);

            if (quantiteRestante.compareTo(BigDecimal.ZERO) > 0) {
                LigneLivraison ligneLivraison = new LigneLivraison();
                ligneLivraison.setLivraison(savedLivraison);
                ligneLivraison.setLigneCommande(ligneCommande);
                ligneLivraison.setArticle(ligneCommande.getArticle());
                ligneLivraison.setQuantite(quantiteRestante);
                ligneLivraisonRepository.save(ligneLivraison);
            }
        }

        // Mettre à jour le statut de la commande
        if (!"EN_PREPARATION".equals(commande.getStatut())) {
            commande.setStatut("EN_PREPARATION");
            commandeClientRepository.save(commande);
        }

        log.info("Livraison {} créée pour la commande {}", savedLivraison.getNumeroLivraison(),
                commande.getNumeroCommande());
        return savedLivraison.getIdLivraison();
    }

    private String generateNumeroLivraison() {
        String prefix = "BL-" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMM")) + "-";
        long count = livraisonRepository.countByNumeroLivraisonStartingWith(prefix);
        return prefix + String.format("%04d", count + 1);
    }

    /**
     * Vérifier si une commande est complètement livrée
     */
    public void verifierLivraisonComplete(Long commandeId) {
        CommandeClient commande = commandeClientRepository.findById(commandeId)
                .orElseThrow(() -> new RuntimeException("Commande non trouvée"));

        List<LigneCommandeClient> lignes = ligneCommandeClientRepository.findByCommandeIdCommandeClient(commandeId);

        boolean toutLivre = true;
        boolean partiel = false;

        for (LigneCommandeClient ligne : lignes) {
            BigDecimal quantiteLivree = ligne.getQuantiteLivree() != null ? ligne.getQuantiteLivree() : BigDecimal.ZERO;
            if (quantiteLivree.compareTo(ligne.getQuantiteCommandee()) < 0) {
                toutLivre = false;
            }
            if (quantiteLivree.compareTo(BigDecimal.ZERO) > 0) {
                partiel = true;
            }
        }

        if (toutLivre) {
            commande.setStatut("LIVREE");
        } else if (partiel) {
            commande.setStatut("PARTIELLEMENT_LIVREE");
        }

        commandeClientRepository.save(commande);
    }

    /**
     * Obtenir les commandes en attente de livraison (backlog)
     */
    public List<CommandeClient> getBacklog() {
        return commandeClientRepository.findByStatutIn(
                List.of("VALIDEE", "EN_PREPARATION", "PARTIELLEMENT_LIVREE"));
    }

    /**
     * Calculer le montant total du backlog
     */
    public BigDecimal getMontantBacklog() {
        return getBacklog().stream()
                .map(CommandeClient::getMontantTtc)
                .filter(m -> m != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
