package itu.org.gestionstock.service.vente;

import itu.org.gestionstock.dto.vente.ArticleVenteDTO;
import itu.org.gestionstock.dto.vente.DevisValidationDTO;
import itu.org.gestionstock.model.auth.Utilisateur;
import itu.org.gestionstock.model.vente.CommandeClient;
import itu.org.gestionstock.model.vente.DevisClient;
import itu.org.gestionstock.model.vente.LigneCommandeClient;
import itu.org.gestionstock.model.vente.LigneDevisClient;
import itu.org.gestionstock.model.client.Client;
import itu.org.gestionstock.repository.vente.CommandeClientRepository;
import itu.org.gestionstock.repository.vente.DevisClientRepository;
import itu.org.gestionstock.repository.vente.LigneCommandeClientRepository;
import itu.org.gestionstock.repository.vente.LigneDevisClientRepository;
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

/**
 * Service pour la gestion des devis clients.
 * Conforme au CDC Module Vente - Section 4.2
 * 
 * Règles métier implémentées :
 * - Contrôle des remises selon le rôle utilisateur
 * - Vérification de la disponibilité stock (alertes)
 * - Workflow de statuts avec transitions validées
 * - Traçabilité complète des actions
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class DevisClientService {

    private final DevisClientRepository devisClientRepository;
    private final LigneDevisClientRepository ligneDevisClientRepository;
    private final CommandeClientRepository commandeClientRepository;
    private final LigneCommandeClientRepository ligneCommandeClientRepository;
    private final ArticleVenteService articleVenteService;

    // Constantes pour les plafonds de remise (CDC Section 5.1)
    private static final BigDecimal PLAFOND_REMISE_LIGNE_COMMERCIAL = new BigDecimal("10");
    private static final BigDecimal PLAFOND_REMISE_GLOBALE_COMMERCIAL = new BigDecimal("5");
    private static final BigDecimal PLAFOND_REMISE_LIGNE_RESPONSABLE = new BigDecimal("20");
    private static final BigDecimal PLAFOND_REMISE_GLOBALE_RESPONSABLE = new BigDecimal("15");
    private static final BigDecimal TAUX_TVA_DEFAUT = new BigDecimal("20");

    public Page<DevisClient> findAll(Pageable pageable) {
        return devisClientRepository.findAll(pageable);
    }

    public List<DevisClient> findAll() {
        return devisClientRepository.findAll();
    }

    public Optional<DevisClient> findById(Long id) {
        return devisClientRepository.findById(id);
    }

    public Optional<DevisClient> findByNumero(String numero) {
        return devisClientRepository.findByNumeroDevis(numero);
    }

    public List<DevisClient> findByClient(Client client) {
        return devisClientRepository.findByClient(client);
    }

    public Page<DevisClient> findByClientId(Long clientId, Pageable pageable) {
        return devisClientRepository.findByClientIdClient(clientId, pageable);
    }

    public Page<DevisClient> findByStatut(String statut, Pageable pageable) {
        return devisClientRepository.findByStatut(statut, pageable);
    }

    public List<DevisClient> findByPeriode(LocalDate dateDebut, LocalDate dateFin) {
        return devisClientRepository.findByDateDevisBetween(dateDebut, dateFin);
    }

    public DevisClient save(DevisClient devisClient) {
        return devisClientRepository.save(devisClient);
    }

    public void deleteById(Long id) {
        // Supprimer d'abord les lignes
        ligneDevisClientRepository.deleteByDevisClientIdDevisClient(id);
        devisClientRepository.deleteById(id);
    }

    public boolean existsByNumero(String numero) {
        return devisClientRepository.existsByNumeroDevis(numero);
    }

    /**
     * Générer un numéro de devis unique
     */
    public String generateNumero() {
        String prefix = "DEV-" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMM")) + "-";
        long count = devisClientRepository.countByNumeroDevisStartingWith(prefix);
        return prefix + String.format("%04d", count + 1);
    }

    /**
     * Changer le statut d'un devis
     */
    public void changerStatut(Long id, String nouveauStatut) {
        DevisClient devis = devisClientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Devis non trouvé"));

        // Vérifier les transitions valides
        String statutActuel = devis.getStatut();
        if (!isTransitionValide(statutActuel, nouveauStatut)) {
            throw new RuntimeException("Transition de statut invalide: " + statutActuel + " -> " + nouveauStatut);
        }

        devis.setStatut(nouveauStatut);
        devisClientRepository.save(devis);
        log.info("Devis {} passé au statut {}", devis.getNumeroDevis(), nouveauStatut);
    }

    private boolean isTransitionValide(String actuel, String nouveau) {
        return switch (actuel) {
            case "BROUILLON" -> List.of("ENVOYE", "ANNULE").contains(nouveau);
            case "ENVOYE" -> List.of("ACCEPTE", "REFUSE", "EXPIRE").contains(nouveau);
            case "ACCEPTE" -> List.of("CONVERTI").contains(nouveau);
            default -> false;
        };
    }

    /**
     * Convertir un devis en commande client
     */
    public Long convertirEnCommande(Long devisId, Utilisateur commercial) {
        DevisClient devis = devisClientRepository.findById(devisId)
                .orElseThrow(() -> new RuntimeException("Devis non trouvé"));

        if (!"ACCEPTE".equals(devis.getStatut())) {
            throw new RuntimeException("Seuls les devis acceptés peuvent être convertis en commande");
        }

        // Créer la commande
        CommandeClient commande = new CommandeClient();
        commande.setClient(devis.getClient());
        commande.setCommercial(commercial);
        commande.setDateCommande(LocalDate.now());
        commande.setDateLivraisonSouhaitee(LocalDate.now().plusDays(7));
        commande.setNumeroCommande(generateNumeroCommande());
        commande.setDevisClient(devis);
        commande.setStatut("BROUILLON");
        commande.setMontantHt(devis.getMontantHt());
        commande.setMontantTva(devis.getMontantTva());
        commande.setMontantTtc(devis.getMontantTtc());
        commande.setTauxRemise(devis.getTauxRemise());

        CommandeClient savedCommande = commandeClientRepository.save(commande);

        // Copier les lignes
        List<LigneDevisClient> lignesDevis = ligneDevisClientRepository.findByDevisClientIdDevisClient(devisId);
        for (LigneDevisClient ligneDevis : lignesDevis) {
            LigneCommandeClient ligneCommande = new LigneCommandeClient();
            ligneCommande.setCommande(savedCommande);
            ligneCommande.setArticle(ligneDevis.getArticle());
            ligneCommande.setQuantiteCommandee(ligneDevis.getQuantite());
            ligneCommande.setQuantiteLivree(BigDecimal.ZERO);
            ligneCommande.setPrixUnitaire(ligneDevis.getPrixUnitaire());
            ligneCommande.setRemiseLigne(ligneDevis.getRemiseLigne());
            ligneCommande.setTauxTva(ligneDevis.getTauxTva());
            ligneCommandeClientRepository.save(ligneCommande);
        }

        // Mettre à jour le statut du devis
        devis.setStatut("CONVERTI");
        devisClientRepository.save(devis);

        log.info("Devis {} converti en commande {}", devis.getNumeroDevis(), savedCommande.getNumeroCommande());
        return savedCommande.getIdCommandeClient();
    }

    private String generateNumeroCommande() {
        String prefix = "CMD-" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMM")) + "-";
        long count = commandeClientRepository.countByNumeroCommandeStartingWith(prefix);
        return prefix + String.format("%04d", count + 1);
    }

    /**
     * Dupliquer un devis
     */
    public Long dupliquer(Long devisId) {
        DevisClient original = devisClientRepository.findById(devisId)
                .orElseThrow(() -> new RuntimeException("Devis non trouvé"));

        DevisClient copie = new DevisClient();
        copie.setClient(original.getClient());
        copie.setDateDevis(LocalDate.now());
        copie.setDateValidite(LocalDate.now().plusDays(30));
        copie.setNumeroDevis(generateNumero());
        copie.setStatut("BROUILLON");
        copie.setTauxRemise(original.getTauxRemise());
        copie.setMontantHt(original.getMontantHt());
        copie.setMontantTva(original.getMontantTva());
        copie.setMontantTtc(original.getMontantTtc());
        copie.setCommentaire("Copie de " + original.getNumeroDevis());

        DevisClient savedCopie = devisClientRepository.save(copie);

        // Copier les lignes
        List<LigneDevisClient> lignesOriginales = ligneDevisClientRepository.findByDevisClientIdDevisClient(devisId);
        for (LigneDevisClient ligneOriginale : lignesOriginales) {
            LigneDevisClient ligneCopie = new LigneDevisClient();
            ligneCopie.setDevisClient(savedCopie);
            ligneCopie.setArticle(ligneOriginale.getArticle());
            ligneCopie.setQuantite(ligneOriginale.getQuantite());
            ligneCopie.setPrixUnitaire(ligneOriginale.getPrixUnitaire());
            ligneCopie.setRemiseLigne(ligneOriginale.getRemiseLigne());
            ligneCopie.setTauxTva(ligneOriginale.getTauxTva());
            ligneDevisClientRepository.save(ligneCopie);
        }

        return savedCopie.getIdDevisClient();
    }

    /**
     * Vérifier et marquer les devis expirés
     */
    public void verifierDevisExpires() {
        LocalDate aujourdhui = LocalDate.now();
        List<DevisClient> devisEnvoyes = devisClientRepository.findByStatut("ENVOYE");

        for (DevisClient devis : devisEnvoyes) {
            if (devis.getDateValidite() != null && devis.getDateValidite().isBefore(aujourdhui)) {
                devis.setStatut("EXPIRE");
                devisClientRepository.save(devis);
                log.info("Devis {} marqué comme expiré", devis.getNumeroDevis());
            }
        }
    }

    // ==================== VALIDATION ET CONTRÔLES MÉTIER ====================

    /**
     * Valide un devis avant enregistrement.
     * Vérifie les règles métier du CDC :
     * - Disponibilité stock (alertes non bloquantes)
     * - Plafonds de remise selon le rôle
     * - Marge positive
     * 
     * @param devis Le devis à valider
     * @param lignes Les lignes du devis
     * @param roleUtilisateur Le rôle de l'utilisateur (COMMERCIAL, RESP_COMMERCIAL, etc.)
     * @return DTO contenant les alertes et la validation
     */
    public DevisValidationDTO validerDevis(DevisClient devis, List<LigneDevisClient> lignes, String roleUtilisateur) {
        DevisValidationDTO validation = DevisValidationDTO.builder().valide(true).build();

        // 1. Vérification du stock pour chaque ligne
        for (LigneDevisClient ligne : lignes) {
            if (ligne.getArticle() != null && ligne.getQuantite() != null) {
                // Utiliser ArticleVenteService pour obtenir les infos stock et coût
                Optional<ArticleVenteDTO> articleInfo = articleVenteService.findArticleVenteById(
                        ligne.getArticle().getIdArticle());
                
                if (articleInfo.isPresent()) {
                    ArticleVenteDTO dto = articleInfo.get();
                    BigDecimal stockDispo = dto.getStockDisponible() != null ? dto.getStockDisponible() : BigDecimal.ZERO;
                    
                    if (stockDispo.compareTo(ligne.getQuantite()) < 0) {
                        validation.ajouterAlerteStock(
                                ligne.getArticle().getIdArticle(),
                                ligne.getArticle().getCodeArticle(),
                                ligne.getArticle().getDesignation(),
                                ligne.getQuantite(),
                                stockDispo
                        );
                    }

                    // Vérification marge négative
                    BigDecimal coutAchat = dto.getCoutValorise();
                    if (coutAchat != null && ligne.getPrixUnitaire() != null 
                            && ligne.getPrixUnitaire().compareTo(coutAchat) < 0) {
                        validation.ajouterAlerteMargeNegative(
                                ligne.getArticle().getIdArticle(),
                                ligne.getArticle().getCodeArticle(),
                                ligne.getPrixUnitaire(),
                                coutAchat
                        );
                    }
                }
            }
        }

        // 2. Contrôle des remises selon le rôle
        BigDecimal plafondRemiseLigne = getPlafondRemiseLigne(roleUtilisateur);
        BigDecimal plafondRemiseGlobale = getPlafondRemiseGlobale(roleUtilisateur);

        BigDecimal remiseLigneMax = lignes.stream()
                .map(LigneDevisClient::getRemiseLigne)
                .filter(r -> r != null)
                .max(BigDecimal::compareTo)
                .orElse(BigDecimal.ZERO);

        boolean depassementLigne = remiseLigneMax.compareTo(plafondRemiseLigne) > 0;
        boolean depassementGlobale = devis.getTauxRemise() != null 
                && devis.getTauxRemise().compareTo(plafondRemiseGlobale) > 0;

        if (depassementLigne || depassementGlobale) {
            validation.setValidationRemiseRequise(true);
            validation.setRemiseValidation(DevisValidationDTO.RemiseValidationDTO.builder()
                    .tauxRemiseGlobale(devis.getTauxRemise())
                    .tauxRemiseLigneMax(remiseLigneMax)
                    .plafondRemiseGlobale(plafondRemiseGlobale)
                    .plafondRemiseLigne(plafondRemiseLigne)
                    .depassementRemiseGlobale(depassementGlobale)
                    .depassementRemiseLigne(depassementLigne)
                    .roleRequis(getRoleRequis(remiseLigneMax, devis.getTauxRemise()))
                    .build());
        }

        return validation;
    }

    /**
     * Retourne le plafond de remise ligne selon le rôle
     */
    private BigDecimal getPlafondRemiseLigne(String role) {
        if (role == null) return PLAFOND_REMISE_LIGNE_COMMERCIAL;
        
        return switch (role.toUpperCase()) {
            case "RESP_COMMERCIAL", "RESPONSABLE_VENTES", "DIRECTEUR_VENTES", "DAF", "ADMIN" 
                    -> PLAFOND_REMISE_LIGNE_RESPONSABLE;
            default -> PLAFOND_REMISE_LIGNE_COMMERCIAL;
        };
    }

    /**
     * Retourne le plafond de remise globale selon le rôle
     */
    private BigDecimal getPlafondRemiseGlobale(String role) {
        if (role == null) return PLAFOND_REMISE_GLOBALE_COMMERCIAL;
        
        return switch (role.toUpperCase()) {
            case "RESP_COMMERCIAL", "RESPONSABLE_VENTES", "DIRECTEUR_VENTES", "DAF", "ADMIN" 
                    -> PLAFOND_REMISE_GLOBALE_RESPONSABLE;
            default -> PLAFOND_REMISE_GLOBALE_COMMERCIAL;
        };
    }

    /**
     * Détermine le rôle minimum requis pour valider la remise
     */
    private String getRoleRequis(BigDecimal remiseLigneMax, BigDecimal remiseGlobale) {
        // Si remise > 20% ligne ou > 15% globale → DAF
        if ((remiseLigneMax != null && remiseLigneMax.compareTo(PLAFOND_REMISE_LIGNE_RESPONSABLE) > 0)
                || (remiseGlobale != null && remiseGlobale.compareTo(PLAFOND_REMISE_GLOBALE_RESPONSABLE) > 0)) {
            return "DIRECTEUR_VENTES";
        }
        // Sinon → Responsable Ventes
        return "RESP_COMMERCIAL";
    }

    /**
     * Calcule les montants du devis (HT, TVA, TTC)
     */
    public void calculerMontants(DevisClient devis, List<LigneDevisClient> lignes) {
        BigDecimal sousTotal = BigDecimal.ZERO;
        BigDecimal totalTva = BigDecimal.ZERO;

        for (LigneDevisClient ligne : lignes) {
            BigDecimal montantLigne = ligne.getPrixUnitaire()
                    .multiply(ligne.getQuantite())
                    .multiply(BigDecimal.ONE.subtract(
                            ligne.getRemiseLigne().divide(new BigDecimal("100"), 4, RoundingMode.HALF_UP)));
            
            sousTotal = sousTotal.add(montantLigne);
            
            BigDecimal tvaLigne = montantLigne.multiply(
                    ligne.getTauxTva().divide(new BigDecimal("100"), 4, RoundingMode.HALF_UP));
            totalTva = totalTva.add(tvaLigne);
        }

        // Appliquer la remise globale
        if (devis.getTauxRemise() != null && devis.getTauxRemise().compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal remise = sousTotal.multiply(
                    devis.getTauxRemise().divide(new BigDecimal("100"), 4, RoundingMode.HALF_UP));
            sousTotal = sousTotal.subtract(remise);
            // Recalculer TVA après remise
            totalTva = sousTotal.multiply(TAUX_TVA_DEFAUT.divide(new BigDecimal("100"), 4, RoundingMode.HALF_UP));
        }

        devis.setMontantHt(sousTotal.setScale(2, RoundingMode.HALF_UP));
        devis.setMontantTva(totalTva.setScale(2, RoundingMode.HALF_UP));
        devis.setMontantTtc(sousTotal.add(totalTva).setScale(2, RoundingMode.HALF_UP));
    }

    /**
     * Enregistre un devis avec ses lignes et effectue les validations
     * 
     * @param devis Le devis à enregistrer
     * @param lignes Les lignes du devis
     * @param utilisateur L'utilisateur créant/modifiant le devis
     * @return Le devis enregistré
     */
    public DevisClient enregistrerDevis(DevisClient devis, List<LigneDevisClient> lignes, Utilisateur utilisateur) {
        boolean isNouveau = devis.getIdDevisClient() == null;

        if (isNouveau) {
            devis.setNumeroDevis(generateNumero());
            devis.setStatut("BROUILLON");
            devis.setCreatedBy(utilisateur);
        } else {
            // Vérifier que le devis est modifiable
            if (!devis.isModifiable()) {
                throw new IllegalStateException("Seuls les devis en brouillon peuvent être modifiés");
            }
            // Supprimer les anciennes lignes
            ligneDevisClientRepository.deleteByDevisClientIdDevisClient(devis.getIdDevisClient());
        }

        devis.setUpdatedBy(utilisateur);
        
        // Sauvegarder le devis
        DevisClient savedDevis = devisClientRepository.save(devis);

        // Sauvegarder les lignes
        for (LigneDevisClient ligne : lignes) {
            ligne.setDevisClient(savedDevis);
            if (ligne.getTauxTva() == null) {
                ligne.setTauxTva(TAUX_TVA_DEFAUT);
            }
            ligneDevisClientRepository.save(ligne);
        }

        // Recalculer les montants
        calculerMontants(savedDevis, lignes);
        devisClientRepository.save(savedDevis);

        log.info("Devis {} {} par {}", savedDevis.getNumeroDevis(), 
                isNouveau ? "créé" : "modifié", utilisateur.getUsername());

        return savedDevis;
    }
}
