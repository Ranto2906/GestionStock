package itu.org.gestionstock.service.vente;

import itu.org.gestionstock.model.vente.Livraison;
import itu.org.gestionstock.model.vente.CommandeClient;
import itu.org.gestionstock.model.stock.Depot;
import itu.org.gestionstock.model.client.Client;
import itu.org.gestionstock.repository.vente.LivraisonRepository;
import itu.org.gestionstock.repository.vente.LigneLivraisonRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class LivraisonService {

    private final LivraisonRepository livraisonRepository;
    private final LigneLivraisonRepository ligneLivraisonRepository;

    public Page<Livraison> findAll(Pageable pageable) {
        return livraisonRepository.findAll(pageable);
    }

    public List<Livraison> findAll() {
        return livraisonRepository.findAll();
    }

    public Optional<Livraison> findById(Long id) {
        return livraisonRepository.findById(id);
    }

    public Optional<Livraison> findByNumero(String numero) {
        return livraisonRepository.findByNumeroLivraison(numero);
    }

    public List<Livraison> findByCommande(CommandeClient commande) {
        return livraisonRepository.findByCommande(commande);
    }

    public Page<Livraison> findByCommandeId(Long commandeId, Pageable pageable) {
        return livraisonRepository.findByCommandeIdCommandeClient(commandeId, pageable);
    }

    public List<Livraison> findByDepot(Depot depot) {
        return livraisonRepository.findByDepot(depot);
    }

    public List<Livraison> findByDepotId(Long depotId) {
        return livraisonRepository.findByDepotIdDepot(depotId);
    }

    public List<Livraison> findByClient(Client client) {
        return livraisonRepository.findByClient(client);
    }

    public List<Livraison> findByClientId(Long clientId) {
        return livraisonRepository.findByClientIdClient(clientId);
    }

    public Page<Livraison> findByStatut(String statut, Pageable pageable) {
        return livraisonRepository.findByStatut(statut, pageable);
    }

    public List<Livraison> findByStatut(String statut) {
        return livraisonRepository.findAllByStatut(statut);
    }

    public List<Livraison> findByPeriode(LocalDate dateDebut, LocalDate dateFin) {
        return livraisonRepository.findByDateLivraisonBetween(dateDebut, dateFin);
    }

    public long countByStatut(String statut) {
        return livraisonRepository.countByStatut(statut);
    }

    public long countLivreesMois() {
        LocalDate debut = LocalDate.now().withDayOfMonth(1);
        LocalDate fin = LocalDate.now();
        return livraisonRepository.countLivraisonsByPeriode(debut, fin);
    }

    public Livraison save(Livraison livraison) {
        return livraisonRepository.save(livraison);
    }

    public void deleteById(Long id) {
        ligneLivraisonRepository.deleteByLivraisonIdLivraison(id);
        livraisonRepository.deleteById(id);
    }

    public boolean existsByNumero(String numero) {
        return livraisonRepository.existsByNumeroLivraison(numero);
    }

    // ==================== GÉNÉRATION DE NUMÉRO ====================

    public String generateNumero() {
        String prefix = "BL-" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMM")) + "-";
        long count = livraisonRepository.countByNumeroLivraisonStartingWith(prefix);
        return prefix + String.format("%04d", count + 1);
    }

    // ==================== CHANGEMENT DE STATUT ====================

    public void changerStatut(Long id, String nouveauStatut) {
        Livraison livraison = livraisonRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Livraison non trouvée"));

        String statutActuel = livraison.getStatut();
        if (!isTransitionValide(statutActuel, nouveauStatut)) {
            throw new RuntimeException("Transition de statut invalide: " + statutActuel + " -> " + nouveauStatut);
        }

        livraison.setStatut(nouveauStatut);
        if ("LIVREE".equals(nouveauStatut)) {
            livraison.setDateLivraison(LocalDate.now());
        }
        livraisonRepository.save(livraison);

        log.info("Livraison {} passée au statut {}", livraison.getNumeroLivraison(), nouveauStatut);
    }

    private boolean isTransitionValide(String actuel, String nouveau) {
        return switch (actuel) {
            case "EN_PREPARATION" -> List.of("PRETE", "ANNULEE").contains(nouveau);
            case "PRETE" -> List.of("EN_COURS", "ANNULEE").contains(nouveau);
            case "EN_COURS" -> List.of("LIVREE", "PARTIELLE", "ANNULEE").contains(nouveau);
            case "PARTIELLE" -> List.of("LIVREE").contains(nouveau);
            default -> false;
        };
    }

    // ==================== ANNULATION ====================

    public void annuler(Long id, String motif) {
        Livraison livraison = livraisonRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Livraison non trouvée"));

        if ("LIVREE".equals(livraison.getStatut())) {
            throw new RuntimeException("Impossible d'annuler une livraison validée");
        }

        livraison.setStatut("ANNULEE");
        livraison.setCommentaire(motif);
        livraisonRepository.save(livraison);

        log.info("Livraison {} annulée. Motif: {}", livraison.getNumeroLivraison(), motif);
    }

    // ==================== SIGNATURE ====================

    public void enregistrerSignature(Long id, String nomRecepteur, String signatureBase64, String observations) {
        Livraison livraison = livraisonRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Livraison non trouvée"));

        // Les champs nomRecepteur et signatureRecepteur n'existent pas dans l'entité
        // On stocke les informations dans le commentaire
        livraison
                .setCommentaire("Réceptionné par: " + nomRecepteur + ". " + (observations != null ? observations : ""));
        livraison.setDateLivraison(LocalDate.now());
        livraison.setStatut("LIVREE");

        livraisonRepository.save(livraison);
        log.info("Livraison {} signée par {}", livraison.getNumeroLivraison(), nomRecepteur);
    }
}
