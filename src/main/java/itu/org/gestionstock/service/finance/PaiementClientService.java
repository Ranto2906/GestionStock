package itu.org.gestionstock.service.finance;

import itu.org.gestionstock.model.finance.PaiementClient;
import itu.org.gestionstock.model.finance.FactureClient;
import itu.org.gestionstock.model.finance.Caisse;
import itu.org.gestionstock.model.finance.MouvementCaisse;
import itu.org.gestionstock.repository.finance.FactureClientRepository;
import itu.org.gestionstock.repository.finance.PaiementClientRepository;
import itu.org.gestionstock.repository.finance.MouvementCaisseRepository;
import itu.org.gestionstock.repository.finance.CaisseRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class PaiementClientService {

    private final PaiementClientRepository paiementClientRepository;
    private final FactureClientRepository factureClientRepository;
    private final MouvementCaisseRepository mouvementCaisseRepository;
    private final CaisseRepository caisseRepository;

    public Page<PaiementClient> findAll(Pageable pageable) {
        return paiementClientRepository.findAll(pageable);
    }

    public List<PaiementClient> findAll() {
        return paiementClientRepository.findAll();
    }

    public Optional<PaiementClient> findById(Long id) {
        return paiementClientRepository.findById(id);
    }

    public Optional<PaiementClient> findByNumeroPaiement(String numeroPaiement) {
        return paiementClientRepository.findByNumeroPaiement(numeroPaiement);
    }

    public List<PaiementClient> findByFactureClient(FactureClient factureClient) {
        return paiementClientRepository.findByFactureClient(factureClient);
    }

    public List<PaiementClient> findByFactureClientId(Long factureClientId) {
        return paiementClientRepository.findByFactureClientIdFactureClient(factureClientId);
    }

    public List<PaiementClient> findByCaisse(Caisse caisse) {
        return paiementClientRepository.findByCaisse(caisse);
    }

    public List<PaiementClient> findByCaisseId(Long caisseId) {
        return paiementClientRepository.findByCaisseIdCaisse(caisseId);
    }

    public List<PaiementClient> findByModePaiement(String modePaiement) {
        return paiementClientRepository.findByModePaiement(modePaiement);
    }

    public List<PaiementClient> findByStatut(String statut) {
        return paiementClientRepository.findByStatut(statut);
    }

    public Page<PaiementClient> findByPeriode(LocalDate dateDebut, LocalDate dateFin, Pageable pageable) {
        return paiementClientRepository.findByDatePaiementBetween(dateDebut, dateFin, pageable);
    }

    public Page<PaiementClient> findByClientId(Long clientId, Pageable pageable) {
        return paiementClientRepository.findByClientIdClient(clientId, pageable);
    }

    public List<PaiementClient> findByDate(LocalDate date) {
        return paiementClientRepository.findByDatePaiement(date);
    }

    /**
     * Enregistrer un paiement et créer automatiquement le mouvement de caisse
     * Conforme au CDC Module Vente - Section 4.7.4
     */
    public PaiementClient save(PaiementClient paiementClient) {
        PaiementClient saved = paiementClientRepository.save(paiementClient);

        // Créer mouvement de caisse si caisse définie et paiement valide
        if (saved.getCaisse() != null && !"ANNULE".equals(saved.getStatut())) {
            creerMouvementCaisse(saved);
        }

        return saved;
    }

    /**
     * Créer le mouvement de caisse associé à un encaissement client
     * Type: ENCAISSEMENT_CLIENT, Sens: E (Entrée)
     */
    private void creerMouvementCaisse(PaiementClient paiement) {
        try {
            // Générer numéro mouvement
            String numeroMouvement = "MVC-" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) 
                    + "-" + String.format("%04d", mouvementCaisseRepository.count() + 1);

            MouvementCaisse mouvement = MouvementCaisse.builder()
                    .numeroMouvement(numeroMouvement)
                    .typeMouvement("ENCAISSEMENT_CLIENT")
                    .montant(paiement.getMontant())
                    .sens("E") // Entrée
                    .dateMouvement(LocalDateTime.now())
                    .referenceDocument(paiement.getNumeroPaiement())
                    .motif("Encaissement client - " + (paiement.getFactureClient() != null 
                            ? "Facture " + paiement.getFactureClient().getNumeroFacture() 
                            : "Paiement direct"))
                    .caisse(paiement.getCaisse())
                    .paiementClient(paiement)
                    .build();

            mouvementCaisseRepository.save(mouvement);

            // Mettre à jour le solde de la caisse
            Caisse caisse = paiement.getCaisse();
            if (caisse.getSoldeActuel() == null) {
                caisse.setSoldeActuel(BigDecimal.ZERO);
            }
            caisse.setSoldeActuel(caisse.getSoldeActuel().add(paiement.getMontant()));
            caisseRepository.save(caisse);

            log.info("Mouvement caisse {} créé pour paiement {} - Montant: {} Ar", 
                    numeroMouvement, paiement.getNumeroPaiement(), paiement.getMontant());
        } catch (Exception e) {
            log.error("Erreur lors de la création du mouvement de caisse pour le paiement {}", 
                    paiement.getNumeroPaiement(), e);
            // Ne pas bloquer le paiement si le mouvement échoue
        }
    }

    public void deleteById(Long id) {
        paiementClientRepository.deleteById(id);;
    }

    public boolean existsByNumeroPaiement(String numeroPaiement) {
        return paiementClientRepository.existsByNumeroPaiement(numeroPaiement);
    }

    // ==================== GÉNÉRATION DE RÉFÉRENCE ====================

    public String generateReference() {
        String prefix = "PAY-" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + "-";
        long count = paiementClientRepository.countByNumeroPaiementStartingWith(prefix);
        return prefix + String.format("%04d", count + 1);
    }

    // ==================== TOTAUX PAR MODE ====================

    public Map<String, BigDecimal> getTotauxParModePaiement(LocalDate dateDebut, LocalDate dateFin) {
        Map<String, BigDecimal> totaux = new HashMap<>();
        // Clés alignées avec le template
        List<String> modes = List.of("ESPECES", "CHEQUE", "VIREMENT", "CARTE", "MOBILE", "TRAITE");
        // Mapping vers les valeurs en base
        Map<String, String> mapping = Map.of(
                "ESPECES", "ESPECES",
                "CHEQUE", "CHEQUE",
                "VIREMENT", "VIREMENT",
                "CARTE", "CARTE_BANCAIRE",
                "MOBILE", "MOBILE_MONEY",
                "TRAITE", "TRAITE");

        for (String modeKey : modes) {
            String modeDb = mapping.getOrDefault(modeKey, modeKey);
            BigDecimal total;
            if (dateDebut != null && dateFin != null) {
                total = paiementClientRepository.sumMontantByModePaiementAndPeriode(modeDb, dateDebut, dateFin);
            } else {
                total = paiementClientRepository.sumMontantByModePaiement(modeDb);
            }
            totaux.put(modeKey, total != null ? total : BigDecimal.ZERO);
        }

        return totaux;
    }

    // ==================== RAPPROCHEMENT BANCAIRE ====================

    public List<PaiementClient> findNonRapproches(LocalDate dateDebut, LocalDate dateFin) {
        // Les champs rapproche n'existent pas, on retourne simplement les paiements de
        // la période
        return paiementClientRepository.findByDatePaiementBetween(dateDebut, dateFin);
    }

    public void rapprocher(List<Long> paiementIds, String referenceReleve) {
        // Les champs rapproche, referenceReleve, dateRapprochement n'existent pas dans
        // l'entité
        // On peut stocker dans le commentaire
        for (Long id : paiementIds) {
            paiementClientRepository.findById(id).ifPresent(paiement -> {
                String existingComment = paiement.getCommentaire() != null ? paiement.getCommentaire() : "";
                paiement.setCommentaire(existingComment + " | Rapproché: " + referenceReleve);
                paiementClientRepository.save(paiement);
            });
        }
        log.info("{} paiements rapprochés avec référence {}", paiementIds.size(), referenceReleve);
    }

    // ==================== AFFECTATION À FACTURE ====================

    public void affecterAFacture(Long paiementId, Long factureId, BigDecimal montant) {
        PaiementClient paiement = paiementClientRepository.findById(paiementId)
                .orElseThrow(() -> new RuntimeException("Paiement non trouvé"));

        FactureClient facture = factureClientRepository.findById(factureId)
                .orElseThrow(() -> new RuntimeException("Facture non trouvée"));

        // Calculer le montant déjà payé depuis les paiements existants
        BigDecimal montantDejaPaye = paiementClientRepository.findByFactureClientIdFactureClient(factureId)
                .stream()
                .filter(p -> !"ANNULE".equals(p.getStatut()))
                .map(PaiementClient::getMontant)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal nouveauMontantPaye = montantDejaPaye.add(montant);

        if (nouveauMontantPaye.compareTo(facture.getMontantTtc()) >= 0) {
            facture.setStatut("PAYEE");
        } else {
            facture.setStatut("PARTIELLEMENT_PAYEE");
        }

        factureClientRepository.save(facture);
        log.info("Montant {} affecté du paiement {} à la facture {}", montant, paiement.getNumeroPaiement(),
                facture.getNumeroFacture());
    }

    // ==================== ANNULATION ====================

    public void annuler(Long id, String motif) {
        PaiementClient paiement = paiementClientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Paiement non trouvé"));

        // Rétablir le statut de la facture si liée
        if (paiement.getFactureClient() != null) {
            FactureClient facture = paiement.getFactureClient();

            // Recalculer le montant payé sans ce paiement
            BigDecimal nouveauMontantPaye = paiementClientRepository
                    .findByFactureClientIdFactureClient(facture.getIdFactureClient())
                    .stream()
                    .filter(p -> !"ANNULE".equals(p.getStatut()) && !p.getIdPaiementClient().equals(id))
                    .map(PaiementClient::getMontant)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            if (nouveauMontantPaye.compareTo(BigDecimal.ZERO) <= 0) {
                facture.setStatut("EMISE");
            } else if (nouveauMontantPaye.compareTo(facture.getMontantTtc()) < 0) {
                facture.setStatut("PARTIELLEMENT_PAYEE");
            }

            factureClientRepository.save(facture);
        }

        paiement.setStatut("ANNULE");
        // Le champ motifAnnulation n'existe pas, on utilise commentaire
        String existingComment = paiement.getCommentaire() != null ? paiement.getCommentaire() : "";
        paiement.setCommentaire(existingComment + " | Annulé: " + motif);
        paiementClientRepository.save(paiement);

        log.info("Paiement {} annulé. Motif: {}", paiement.getNumeroPaiement(), motif);
    }

    // ==================== MONTANT PAYÉ POUR UNE FACTURE ====================

    /**
     * Calcule le montant total payé pour une facture donnée
     */
    public BigDecimal getMontantPayeFacture(Long factureId) {
        return paiementClientRepository.findByFactureClientIdFactureClient(factureId)
                .stream()
                .filter(p -> !"ANNULE".equals(p.getStatut()))
                .map(PaiementClient::getMontant)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
