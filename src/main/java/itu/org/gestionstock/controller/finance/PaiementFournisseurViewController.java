package itu.org.gestionstock.controller.finance;

import itu.org.gestionstock.model.auth.Utilisateur;
import itu.org.gestionstock.model.finance.*;
import itu.org.gestionstock.repository.auth.UtilisateurRepository;
import itu.org.gestionstock.repository.finance.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Contrôleur MVC pour les Paiements Fournisseur
 */
@Controller
@RequestMapping("/paiements-fournisseur")
@RequiredArgsConstructor
public class PaiementFournisseurViewController {

    private final PaiementFournisseurRepository paiementRepository;
    private final FactureFournisseurRepository factureRepository;
    private final CaisseRepository caisseRepository;
    private final MouvementCaisseRepository mouvementCaisseRepository;
    private final UtilisateurRepository utilisateurRepository;

    /**
     * Liste des paiements fournisseur
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('COMPTABLE', 'DIRECTEUR_FINANCIER', 'DIRECTEUR_GENERAL', 'ADMIN', 'TRESORIER')")
    public String list(
            @RequestParam(required = false) Long factureId,
            @RequestParam(required = false) Long caisseId,
            @RequestParam(required = false) String modePaiement,
            @RequestParam(required = false) LocalDate dateDebut,
            @RequestParam(required = false) LocalDate dateFin,
            Model model) {

        List<PaiementFournisseur> paiements = paiementRepository.findAll();

        // Appliquer les filtres
        if (factureId != null) {
            paiements = paiements.stream()
                    .filter(p -> p.getFactureFournisseur() != null && 
                            p.getFactureFournisseur().getIdFactureFournisseur().equals(factureId))
                    .collect(Collectors.toList());
        }
        if (caisseId != null) {
            paiements = paiements.stream()
                    .filter(p -> p.getCaisse() != null && 
                            p.getCaisse().getIdCaisse().equals(caisseId))
                    .collect(Collectors.toList());
        }
        if (modePaiement != null && !modePaiement.isEmpty()) {
            paiements = paiements.stream()
                    .filter(p -> modePaiement.equals(p.getModePaiement()))
                    .collect(Collectors.toList());
        }
        if (dateDebut != null) {
            paiements = paiements.stream()
                    .filter(p -> p.getDatePaiement() != null && 
                            !p.getDatePaiement().isBefore(dateDebut))
                    .collect(Collectors.toList());
        }
        if (dateFin != null) {
            paiements = paiements.stream()
                    .filter(p -> p.getDatePaiement() != null && 
                            !p.getDatePaiement().isAfter(dateFin))
                    .collect(Collectors.toList());
        }

        // Statistiques
        Map<String, Object> stats = new HashMap<>();
        List<PaiementFournisseur> allPaiements = paiementRepository.findAll();
        stats.put("total", allPaiements.size());
        
        BigDecimal montantTotal = allPaiements.stream()
                .map(p -> p.getMontant() != null ? p.getMontant() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        stats.put("montantTotal", montantTotal);

        // Paiements du mois
        LocalDate debutMois = LocalDate.now().withDayOfMonth(1);
        long paiementsMois = allPaiements.stream()
                .filter(p -> p.getDatePaiement() != null && !p.getDatePaiement().isBefore(debutMois))
                .count();
        stats.put("paiementsMois", paiementsMois);

        model.addAttribute("paiements", paiements);
        model.addAttribute("stats", stats);
        model.addAttribute("caisses", caisseRepository.findByStatut("OUVERTE"));

        return "paiements-fournisseur/list";
    }

    /**
     * Récupère la caisse principale de l'entreprise
     */
    private Caisse getCaissePrincipale() {
        // Chercher la caisse principale ouverte
        List<Caisse> caissesOuvertes = caisseRepository.findByStatut("OUVERTE");
        if (caissesOuvertes.isEmpty()) {
            throw new RuntimeException("Aucune caisse ouverte disponible. Veuillez ouvrir une caisse.");
        }
        // Retourner la première caisse ouverte (caisse principale)
        return caissesOuvertes.get(0);
    }

    /**
     * Formulaire de paiement pour une facture
     */
    @GetMapping("/nouveau")
    @PreAuthorize("hasAnyRole('COMPTABLE', 'DIRECTEUR_FINANCIER', 'ADMIN', 'TRESORIER')")
    public String nouveau(@RequestParam Long factureId, Model model, RedirectAttributes redirectAttributes) {
        try {
            FactureFournisseur facture = factureRepository.findById(factureId)
                    .orElseThrow(() -> new RuntimeException("Facture non trouvée"));

            // Vérifier que la facture est validée ou partiellement payée
            if (!"VALIDEE".equals(facture.getStatut()) && !"PARTIELLEMENT_PAYEE".equals(facture.getStatut())) {
                throw new RuntimeException("Cette facture n'est pas en état de paiement");
            }

            // Récupérer la caisse principale
            Caisse caisse = getCaissePrincipale();

            // Calculer le montant déjà payé
            List<PaiementFournisseur> paiementsExistants = paiementRepository.findByFactureFournisseur(facture);
            BigDecimal montantPaye = paiementsExistants.stream()
                    .filter(p -> "VALIDE".equals(p.getStatut()))
                    .map(p -> p.getMontant() != null ? p.getMontant() : BigDecimal.ZERO)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            BigDecimal montantRestant = facture.getMontantTtc().subtract(montantPaye);

            model.addAttribute("facture", facture);
            model.addAttribute("caisse", caisse);
            model.addAttribute("montantPaye", montantPaye);
            model.addAttribute("montantRestant", montantRestant);
            model.addAttribute("paiementsExistants", paiementsExistants);
            model.addAttribute("numeroPaiement", genererNumeroPaiement());

            return "paiements-fournisseur/form";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/factures-fournisseur/" + factureId;
        }
    }

    /**
     * Traitement du paiement
     */
    @PostMapping("/payer")
    @PreAuthorize("hasAnyRole('COMPTABLE', 'DIRECTEUR_FINANCIER', 'ADMIN', 'TRESORIER')")
    public String payer(
            @RequestParam Long factureId,
            @RequestParam BigDecimal montant,
            @RequestParam String modePaiement,
            @RequestParam(required = false) String referencePaiement,
            @RequestParam(required = false) String commentaire,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        try {
            // Récupérer la facture
            FactureFournisseur facture = factureRepository.findById(factureId)
                    .orElseThrow(() -> new RuntimeException("Facture non trouvée"));

            // Récupérer la caisse principale de l'entreprise
            Caisse caisse = getCaissePrincipale();

            // Vérifier le solde de la caisse
            if (caisse.getSoldeActuel().compareTo(montant) < 0) {
                throw new RuntimeException("Solde insuffisant dans la caisse. Solde actuel: " 
                        + caisse.getSoldeActuel() + " MGA");
            }

            // Vérifier que la facture est validée
            if (!"VALIDEE".equals(facture.getStatut()) && !"PARTIELLEMENT_PAYEE".equals(facture.getStatut())) {
                throw new RuntimeException("Cette facture n'est pas en état de paiement");
            }

            // Calculer le montant restant à payer
            List<PaiementFournisseur> paiementsExistants = paiementRepository.findByFactureFournisseur(facture);
            BigDecimal montantPaye = paiementsExistants.stream()
                    .filter(p -> "VALIDE".equals(p.getStatut()))
                    .map(p -> p.getMontant() != null ? p.getMontant() : BigDecimal.ZERO)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            BigDecimal montantRestant = facture.getMontantTtc().subtract(montantPaye);

            if (montant.compareTo(montantRestant) > 0) {
                throw new RuntimeException("Le montant dépasse le reste à payer (" + montantRestant + " MGA)");
            }

            // Récupérer l'utilisateur connecté
            Utilisateur utilisateur = null;
            if (authentication != null) {
                utilisateur = utilisateurRepository.findByUsername(authentication.getName()).orElse(null);
            }

            // Créer le paiement
            String numeroPaiement = genererNumeroPaiement();
            PaiementFournisseur paiement = PaiementFournisseur.builder()
                    .numeroPaiement(numeroPaiement)
                    .datePaiement(LocalDate.now())
                    .montant(montant)
                    .modePaiement(modePaiement)
                    .referencePaiement(referencePaiement)
                    .commentaire(commentaire)
                    .statut("VALIDE")
                    .factureFournisseur(facture)
                    .caisse(caisse)
                    .build();

            paiementRepository.save(paiement);

            // Créer le mouvement de caisse (SORTIE)
            String numeroMouvement = genererNumeroMouvement();
            MouvementCaisse mouvement = MouvementCaisse.builder()
                    .numeroMouvement(numeroMouvement)
                    .typeMouvement("PAIEMENT_FOURNISSEUR")
                    .montant(montant)
                    .sens("S") // Sortie
                    .dateMouvement(LocalDateTime.now())
                    .referenceDocument(facture.getNumeroFacture())
                    .motif("Paiement facture " + facture.getNumeroFacture() + 
                           " - " + facture.getFournisseur().getRaisonSociale())
                    .caisse(caisse)
                    .utilisateur(utilisateur)
                    .paiementFournisseur(paiement)
                    .build();

            mouvementCaisseRepository.save(mouvement);

            // Mettre à jour le solde de la caisse
            caisse.setSoldeActuel(caisse.getSoldeActuel().subtract(montant));
            caisseRepository.save(caisse);

            // Mettre à jour le statut de la facture
            BigDecimal nouveauMontantPaye = montantPaye.add(montant);
            if (nouveauMontantPaye.compareTo(facture.getMontantTtc()) >= 0) {
                facture.setStatut("PAYEE");
            } else {
                facture.setStatut("PARTIELLEMENT_PAYEE");
            }
            factureRepository.save(facture);

            redirectAttributes.addFlashAttribute("success", 
                    "Paiement de " + montant + " MGA effectué avec succès. " +
                    "N° Paiement: " + numeroPaiement + ", N° Mouvement: " + numeroMouvement);
            
            return "redirect:/factures-fournisseur/" + factureId;

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur: " + e.getMessage());
            return "redirect:/paiements-fournisseur/nouveau?factureId=" + factureId;
        }
    }

    /**
     * Détail d'un paiement
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('COMPTABLE', 'DIRECTEUR_FINANCIER', 'DIRECTEUR_GENERAL', 'ADMIN', 'TRESORIER')")
    public String detail(@PathVariable Long id, Model model) {
        PaiementFournisseur paiement = paiementRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Paiement non trouvé"));

        // Trouver le mouvement de caisse associé
        List<MouvementCaisse> mouvements = mouvementCaisseRepository.findAll().stream()
                .filter(m -> m.getPaiementFournisseur() != null && 
                        m.getPaiementFournisseur().getIdPaiementFournisseur().equals(id))
                .collect(Collectors.toList());

        model.addAttribute("paiement", paiement);
        model.addAttribute("mouvements", mouvements);

        return "paiements-fournisseur/detail";
    }

    /**
     * Génère le prochain numéro de paiement
     */
    private String genererNumeroPaiement() {
        String prefix = "PAY-F-" + LocalDate.now().getYear() + "-";
        List<PaiementFournisseur> paiements = paiementRepository.findAll();
        
        int maxNum = 0;
        for (PaiementFournisseur p : paiements) {
            if (p.getNumeroPaiement() != null && p.getNumeroPaiement().startsWith(prefix)) {
                try {
                    String numStr = p.getNumeroPaiement().substring(prefix.length());
                    int num = Integer.parseInt(numStr);
                    if (num > maxNum) maxNum = num;
                } catch (NumberFormatException ignored) {}
            }
        }
        return prefix + String.format("%05d", maxNum + 1);
    }

    /**
     * Génère le prochain numéro de mouvement
     */
    private String genererNumeroMouvement() {
        String prefix = "MVT-" + LocalDate.now().getYear() + "-";
        List<MouvementCaisse> mouvements = mouvementCaisseRepository.findAll();
        
        int maxNum = 0;
        for (MouvementCaisse m : mouvements) {
            if (m.getNumeroMouvement() != null && m.getNumeroMouvement().startsWith(prefix)) {
                try {
                    String numStr = m.getNumeroMouvement().substring(prefix.length());
                    int num = Integer.parseInt(numStr);
                    if (num > maxNum) maxNum = num;
                } catch (NumberFormatException ignored) {}
            }
        }
        return prefix + String.format("%05d", maxNum + 1);
    }
}
