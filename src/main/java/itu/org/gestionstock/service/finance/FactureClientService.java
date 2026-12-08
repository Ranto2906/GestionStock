package itu.org.gestionstock.service.finance;

import itu.org.gestionstock.model.auth.Utilisateur;
import itu.org.gestionstock.model.client.Client;
import itu.org.gestionstock.model.finance.Avoir;
import itu.org.gestionstock.model.finance.FactureClient;
import itu.org.gestionstock.model.finance.LigneFactureClient;
import itu.org.gestionstock.model.finance.PaiementClient;
import itu.org.gestionstock.model.vente.CommandeClient;
import itu.org.gestionstock.model.vente.LigneCommandeClient;
import itu.org.gestionstock.model.vente.Livraison;
import itu.org.gestionstock.model.vente.LigneLivraison;
import itu.org.gestionstock.repository.finance.AvoirRepository;
import itu.org.gestionstock.repository.finance.FactureClientRepository;
import itu.org.gestionstock.repository.finance.LigneFactureClientRepository;
import itu.org.gestionstock.repository.finance.PaiementClientRepository;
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
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class FactureClientService {

    private final FactureClientRepository factureClientRepository;
    private final LigneFactureClientRepository ligneFactureClientRepository;
    private final CommandeClientRepository commandeClientRepository;
    private final LigneCommandeClientRepository ligneCommandeClientRepository;
    private final LivraisonRepository livraisonRepository;
    private final LigneLivraisonRepository ligneLivraisonRepository;
    private final PaiementClientRepository paiementClientRepository;
    private final AvoirRepository avoirRepository;

    public Page<FactureClient> findAll(Pageable pageable) {
        return factureClientRepository.findAll(pageable);
    }

    public List<FactureClient> findAll() {
        return factureClientRepository.findAll();
    }

    public Optional<FactureClient> findById(Long id) {
        return factureClientRepository.findById(id);
    }

    public Optional<FactureClient> findByNumero(String numero) {
        return factureClientRepository.findByNumeroFacture(numero);
    }

    public List<FactureClient> findByClient(Client client) {
        return factureClientRepository.findByClient(client);
    }

    public Page<FactureClient> findByClientId(Long clientId, Pageable pageable) {
        return factureClientRepository.findByClientIdClient(clientId, pageable);
    }

    public List<FactureClient> findByLivraison(Livraison livraison) {
        return factureClientRepository.findByLivraison(livraison);
    }

    public List<FactureClient> findByCommande(CommandeClient commande) {
        return factureClientRepository.findByCommande(commande);
    }

    public List<FactureClient> findByCommandeId(Long commandeId) {
        return factureClientRepository.findByCommandeIdCommandeClient(commandeId);
    }

    public Page<FactureClient> findByStatut(String statut, Pageable pageable) {
        return factureClientRepository.findByStatut(statut, pageable);
    }

    public List<FactureClient> findByPeriode(LocalDate dateDebut, LocalDate dateFin) {
        return factureClientRepository.findByDateFactureBetween(dateDebut, dateFin);
    }

    public List<FactureClient> findByEcheanceAvant(LocalDate date) {
        return factureClientRepository.findByDateEcheanceBefore(date);
    }

    public FactureClient save(FactureClient factureClient) {
        return factureClientRepository.save(factureClient);
    }

    public void deleteById(Long id) {
        ligneFactureClientRepository.deleteByFactureClientIdFactureClient(id);
        factureClientRepository.deleteById(id);
    }

    public boolean existsByNumero(String numero) {
        return factureClientRepository.existsByNumeroFacture(numero);
    }

    // ==================== GÉNÉRATION DE NUMÉRO ====================

    public String generateNumero() {
        String prefix = "FAC-" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMM")) + "-";
        long count = factureClientRepository.countByNumeroFactureStartingWith(prefix);
        return prefix + String.format("%04d", count + 1);
    }

    // ==================== FACTURES IMPAYÉES ====================

    public Page<FactureClient> findImpayees(Pageable pageable) {
        return factureClientRepository.findByStatutIn(
                List.of("EMISE", "PARTIELLEMENT_PAYEE"), pageable);
    }

    public List<FactureClient> findImpayeesByClient(Long clientId) {
        return factureClientRepository.findByClientIdClientAndStatutIn(
                clientId, List.of("EMISE", "PARTIELLEMENT_PAYEE"));
    }

    // ==================== TOTAUX ====================

    public BigDecimal getTotalFactures() {
        return factureClientRepository.sumMontantTtcByStatutNot("ANNULEE");
    }

    public BigDecimal getTotalPaiements() {
        return paiementClientRepository.sumMontantByStatutNot("ANNULE");
    }

    // ==================== GÉNÉRATION DEPUIS LIVRAISON ====================

    public Long genererDepuisLivraison(Long livraisonId, Utilisateur utilisateur) {
        Livraison livraison = livraisonRepository.findById(livraisonId)
                .orElseThrow(() -> new RuntimeException("Livraison non trouvée"));

        if (!"LIVREE".equals(livraison.getStatut())) {
            throw new RuntimeException("La livraison doit être validée pour facturer");
        }

        CommandeClient commande = livraison.getCommande();

        // Créer la facture
        FactureClient facture = new FactureClient();
        facture.setNumeroFacture(generateNumero());
        facture.setDateFacture(LocalDate.now());
        facture.setDateEcheance(LocalDate.now().plusDays(30));
        facture.setClient(commande.getClient());
        facture.setCommande(commande);
        facture.setLivraison(livraison);
        facture.setStatut("BROUILLON");

        // Calculer les montants depuis les lignes de livraison
        List<LigneLivraison> lignesLivraison = ligneLivraisonRepository.findByLivraisonIdLivraison(livraisonId);
        BigDecimal montantHt = BigDecimal.ZERO;
        BigDecimal montantTva = BigDecimal.ZERO;

        FactureClient savedFacture = factureClientRepository.save(facture);

        for (LigneLivraison ligneLivraison : lignesLivraison) {
            LigneCommandeClient ligneCommande = ligneLivraison.getLigneCommande();

            LigneFactureClient ligneFacture = new LigneFactureClient();
            ligneFacture.setFactureClient(savedFacture);
            ligneFacture.setArticle(ligneLivraison.getArticle());
            ligneFacture.setQuantite(ligneLivraison.getQuantite());
            ligneFacture.setPrixUnitaire(ligneCommande.getPrixUnitaire());
            ligneFacture.setRemiseLigne(
                    ligneCommande.getRemiseLigne() != null ? ligneCommande.getRemiseLigne() : BigDecimal.ZERO);
            ligneFacture
                    .setTauxTva(ligneCommande.getTauxTva() != null ? ligneCommande.getTauxTva() : new BigDecimal("20"));

            // Calculer le montant de la ligne
            BigDecimal montantLigne = ligneFacture.getPrixUnitaire()
                    .multiply(ligneFacture.getQuantite())
                    .multiply(BigDecimal.ONE.subtract(
                            ligneFacture.getRemiseLigne().divide(new BigDecimal("100"), 4, RoundingMode.HALF_UP)));

            montantHt = montantHt.add(montantLigne);
            montantTva = montantTva.add(montantLigne
                    .multiply(ligneFacture.getTauxTva().divide(new BigDecimal("100"), 4, RoundingMode.HALF_UP)));

            ligneFactureClientRepository.save(ligneFacture);
        }

        // Appliquer la remise globale de la commande si applicable
        if (commande.getTauxRemise() != null && commande.getTauxRemise().compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal remise = montantHt
                    .multiply(commande.getTauxRemise().divide(new BigDecimal("100"), 4, RoundingMode.HALF_UP));
            montantHt = montantHt.subtract(remise);
            montantTva = montantHt.multiply(new BigDecimal("0.20"));
        }

        savedFacture.setMontantHt(montantHt);
        savedFacture.setMontantTva(montantTva);
        savedFacture.setMontantTtc(montantHt.add(montantTva));
        factureClientRepository.save(savedFacture);

        log.info("Facture {} générée depuis livraison {}", savedFacture.getNumeroFacture(),
                livraison.getNumeroLivraison());
        return savedFacture.getIdFactureClient();
    }

    // ==================== GÉNÉRATION DEPUIS COMMANDE ====================

    public Long genererDepuisCommande(Long commandeId, Utilisateur utilisateur) {
        CommandeClient commande = commandeClientRepository.findById(commandeId)
                .orElseThrow(() -> new RuntimeException("Commande non trouvée"));

        if (!List.of("LIVREE", "PARTIELLEMENT_LIVREE").contains(commande.getStatut())) {
            throw new RuntimeException("La commande doit être livrée pour facturer");
        }

        // Créer la facture
        FactureClient facture = new FactureClient();
        facture.setNumeroFacture(generateNumero());
        facture.setDateFacture(LocalDate.now());
        facture.setDateEcheance(LocalDate.now().plusDays(30));
        facture.setClient(commande.getClient());
        facture.setCommande(commande);
        facture.setStatut("BROUILLON");
        facture.setMontantHt(commande.getMontantHt());
        facture.setMontantTva(commande.getMontantTva());
        facture.setMontantTtc(commande.getMontantTtc());

        FactureClient savedFacture = factureClientRepository.save(facture);

        // Copier les lignes de commande
        List<LigneCommandeClient> lignesCommande = ligneCommandeClientRepository
                .findByCommandeIdCommandeClient(commandeId);
        for (LigneCommandeClient ligneCommande : lignesCommande) {
            LigneFactureClient ligneFacture = new LigneFactureClient();
            ligneFacture.setFactureClient(savedFacture);
            ligneFacture.setArticle(ligneCommande.getArticle());
            ligneFacture.setQuantite(ligneCommande.getQuantiteLivree() != null ? ligneCommande.getQuantiteLivree()
                    : ligneCommande.getQuantiteCommandee());
            ligneFacture.setPrixUnitaire(ligneCommande.getPrixUnitaire());
            ligneFacture.setRemiseLigne(
                    ligneCommande.getRemiseLigne() != null ? ligneCommande.getRemiseLigne() : BigDecimal.ZERO);
            ligneFacture
                    .setTauxTva(ligneCommande.getTauxTva() != null ? ligneCommande.getTauxTva() : new BigDecimal("20"));
            ligneFactureClientRepository.save(ligneFacture);
        }

        // Mettre à jour le statut de la commande
        commande.setStatut("FACTUREE");
        commandeClientRepository.save(commande);

        log.info("Facture {} générée depuis commande {}", savedFacture.getNumeroFacture(),
                commande.getNumeroCommande());
        return savedFacture.getIdFactureClient();
    }

    // ==================== ACTIONS SUR FACTURE ====================

    public void emettre(Long id) {
        FactureClient facture = factureClientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Facture non trouvée"));

        if (!"BROUILLON".equals(facture.getStatut())) {
            throw new RuntimeException("Seules les factures en brouillon peuvent être émises");
        }

        facture.setStatut("EMISE");
        factureClientRepository.save(facture);

        log.info("Facture {} émise", facture.getNumeroFacture());
    }

    public void annuler(Long id, String motif) {
        FactureClient facture = factureClientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Facture non trouvée"));

        if ("PAYEE".equals(facture.getStatut())) {
            throw new RuntimeException("Impossible d'annuler une facture payée");
        }

        facture.setStatut("ANNULEE");
        // Le champ motifAnnulation n'existe pas dans l'entité, on ne le set pas
        factureClientRepository.save(facture);

        log.info("Facture {} annulée. Motif: {}", facture.getNumeroFacture(), motif);
    }

    // ==================== PAIEMENTS ====================

    public List<PaiementClient> getPaiements(Long factureId) {
        return paiementClientRepository.findByFactureClientIdFactureClient(factureId);
    }

    public void enregistrerPaiement(Long factureId, BigDecimal montant, String modePaiement, String reference) {
        FactureClient facture = factureClientRepository.findById(factureId)
                .orElseThrow(() -> new RuntimeException("Facture non trouvée"));

        // Calculer le montant déjà payé à partir des paiements existants
        BigDecimal montantDejaPaye = paiementClientRepository.findByFactureClientIdFactureClient(factureId)
                .stream()
                .filter(p -> !"ANNULE".equals(p.getStatut()))
                .map(PaiementClient::getMontant)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal resteAPayer = facture.getMontantTtc().subtract(montantDejaPaye);

        if (montant.compareTo(resteAPayer) > 0) {
            throw new RuntimeException("Le montant dépasse le reste à payer");
        }

        // Générer un numéro de paiement
        String numeroPaiement = "PAI-" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + "-" +
                String.format("%04d", paiementClientRepository.count() + 1);

        PaiementClient paiement = new PaiementClient();
        paiement.setNumeroPaiement(numeroPaiement);
        paiement.setFactureClient(facture);
        paiement.setMontant(montant);
        paiement.setDatePaiement(LocalDate.now());
        paiement.setModePaiement(modePaiement);
        paiement.setReferencePaiement(reference);
        paiement.setStatut("VALIDE");
        paiementClientRepository.save(paiement);

        // Mettre à jour le statut de la facture
        BigDecimal nouveauMontantPaye = montantDejaPaye.add(montant);

        if (nouveauMontantPaye.compareTo(facture.getMontantTtc()) >= 0) {
            facture.setStatut("PAYEE");
        } else {
            facture.setStatut("PARTIELLEMENT_PAYEE");
        }

        factureClientRepository.save(facture);
        log.info("Paiement de {} enregistré sur facture {}", montant, facture.getNumeroFacture());
    }

    // ==================== AVOIR ====================

    public Long creerAvoir(Long factureId, BigDecimal montant, String motif) {
        FactureClient facture = factureClientRepository.findById(factureId)
                .orElseThrow(() -> new RuntimeException("Facture non trouvée"));

        String numeroAvoir = "AV-" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMM")) + "-"
                + String.format("%04d", avoirRepository.count() + 1);

        Avoir avoir = new Avoir();
        avoir.setNumeroAvoir(numeroAvoir);
        avoir.setFacture(facture);
        avoir.setClient(facture.getClient());
        avoir.setMontantHt(montant);
        avoir.setMontantTva(montant.multiply(new BigDecimal("0.20")));
        avoir.setMontantTtc(montant.multiply(new BigDecimal("1.20")));
        avoir.setMotif(motif);
        avoir.setStatut("EMIS");

        Avoir savedAvoir = avoirRepository.save(avoir);
        log.info("Avoir {} créé pour facture {}", numeroAvoir, facture.getNumeroFacture());

        return savedAvoir.getIdAvoir();
    }

    // ==================== RELANCE ====================

    public void envoyerRelance(Long factureId) {
        FactureClient facture = factureClientRepository.findById(factureId)
                .orElseThrow(() -> new RuntimeException("Facture non trouvée"));

        // Pas de champ nombreRelances dans l'entité, on log simplement
        log.info("Relance envoyée pour facture {}", facture.getNumeroFacture());
    }

    // ==================== CRÉANCES ====================

    public Map<Client, BigDecimal> getCreancesParClient() {
        Map<Client, BigDecimal> creances = new HashMap<>();
        List<FactureClient> impayees = factureClientRepository.findByStatutIn(List.of("EMISE", "PARTIELLEMENT_PAYEE"));

        for (FactureClient facture : impayees) {
            // Calculer le montant déjà payé à partir des paiements
            BigDecimal montantPaye = paiementClientRepository
                    .findByFactureClientIdFactureClient(facture.getIdFactureClient())
                    .stream()
                    .filter(p -> !"ANNULE".equals(p.getStatut()))
                    .map(PaiementClient::getMontant)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            BigDecimal reste = facture.getMontantTtc().subtract(montantPaye);

            creances.merge(facture.getClient(), reste, BigDecimal::add);
        }

        return creances;
    }
}
