package itu.org.gestionstock.controller.vente;

import itu.org.gestionstock.model.auth.Utilisateur;
import itu.org.gestionstock.model.finance.FactureClient;

import itu.org.gestionstock.model.vente.CommandeClient;
import itu.org.gestionstock.model.vente.Livraison;
import itu.org.gestionstock.service.auth.UtilisateurService;
import itu.org.gestionstock.service.client.ClientService;
import itu.org.gestionstock.service.finance.FactureClientService;
import itu.org.gestionstock.service.finance.LigneFactureClientService;
import itu.org.gestionstock.service.finance.PaiementClientService;
import itu.org.gestionstock.service.vente.CommandeClientService;
import itu.org.gestionstock.service.vente.LivraisonService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/ventes/factures")
@RequiredArgsConstructor
@Slf4j
@PreAuthorize("hasAnyRole('COMPTABLE', 'RESP_COMMERCIAL', 'DIRECTEUR_VENTES', 'ADMIN')")
public class FactureClientController {

    private final FactureClientService factureClientService;
    private final LigneFactureClientService ligneFactureClientService;
    private final PaiementClientService paiementClientService;
    private final CommandeClientService commandeClientService;
    private final LivraisonService livraisonService;
    private final ClientService clientService;
    private final UtilisateurService utilisateurService;

    /**
     * Liste des factures avec filtres
     */
    @GetMapping
    public String list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String statut,
            @RequestParam(required = false) Long clientId,
            @RequestParam(required = false) String dateDebut,
            @RequestParam(required = false) String dateFin,
            Model model) {

        PageRequest pageRequest = PageRequest.of(page, size, Sort.by("dateFacture").descending());
        Page<FactureClient> factures;

        if (statut != null && !statut.isEmpty()) {
            factures = factureClientService.findByStatut(statut, pageRequest);
        } else if (clientId != null) {
            factures = factureClientService.findByClientId(clientId, pageRequest);
        } else {
            factures = factureClientService.findAll(pageRequest);
        }

        // Calculer le montant payé pour chaque facture
        factures.getContent().forEach(fac -> {
            BigDecimal montantPaye = paiementClientService.getMontantPayeFacture(fac.getIdFactureClient());
            fac.setMontantPaye(montantPaye);
        });

        // Calculer les totaux
        BigDecimal totalFacture = factureClientService.getTotalFactures();
        BigDecimal totalPaye = factureClientService.getTotalPaiements();
        BigDecimal totalDu = totalFacture.subtract(totalPaye);

        model.addAttribute("factures", factures);
        model.addAttribute("clients", clientService.findAllActifs());
        model.addAttribute("statuts", List.of("BROUILLON", "EMISE", "PARTIELLEMENT_PAYEE", "PAYEE", "ANNULEE"));
        model.addAttribute("statut", statut);
        model.addAttribute("clientId", clientId);
        model.addAttribute("totalFacture", totalFacture);
        model.addAttribute("totalPaye", totalPaye);
        model.addAttribute("totalDu", totalDu);
        model.addAttribute("pageTitle", "Factures Clients");
        model.addAttribute("currentPage", "factures-clients");

        return "ventes/factures/list";
    }

    /**
     * Factures impayées
     */
    @GetMapping("/impayees")
    public String facturesImpayees(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            Model model) {

        PageRequest pageRequest = PageRequest.of(page, size, Sort.by("dateEcheance").ascending());
        Page<FactureClient> factures = factureClientService.findImpayees(pageRequest);

        // Calculer le montant payé pour chaque facture
        factures.getContent().forEach(fac -> {
            BigDecimal montantPaye = paiementClientService.getMontantPayeFacture(fac.getIdFactureClient());
            fac.setMontantPaye(montantPaye);
        });

        // Séparer les factures échues et non échues
        LocalDate aujourdhui = LocalDate.now();
        List<FactureClient> echues = factures.getContent().stream()
                .filter(f -> f.getDateEcheance() != null && f.getDateEcheance().isBefore(aujourdhui))
                .toList();

        // Le montant total échu est simplement le montant TTC des factures échues
        BigDecimal totalEchu = echues.stream()
                .map(FactureClient::getMontantTtc)
                .filter(m -> m != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        model.addAttribute("factures", factures);
        model.addAttribute("facturesEchues", echues);
        model.addAttribute("totalEchu", totalEchu);
        model.addAttribute("pageTitle", "Factures Impayées");
        model.addAttribute("currentPage", "factures-clients");

        return "ventes/factures/impayees";
    }

    /**
     * Créer une facture depuis une livraison
     */
    @GetMapping("/nouvelle")
    public String showCreateForm(@RequestParam(required = false) Long livraisonId,
            @RequestParam(required = false) Long commandeId,
            Model model,
            RedirectAttributes redirectAttributes) {

        FactureClient facture = new FactureClient();
        facture.setDateFacture(LocalDate.now());
        facture.setDateEcheance(LocalDate.now().plusDays(30));

        if (livraisonId != null) {
            Livraison livraison = livraisonService.findById(livraisonId)
                    .orElse(null);
            if (livraison != null) {
                facture.setCommande(livraison.getCommande());
                facture.setClient(livraison.getCommande().getClient());
                model.addAttribute("livraison", livraison);
            }
        } else if (commandeId != null) {
            CommandeClient commande = commandeClientService.findById(commandeId)
                    .orElse(null);
            if (commande != null) {
                facture.setCommande(commande);
                facture.setClient(commande.getClient());
                model.addAttribute("commande", commande);
            }
        }

        model.addAttribute("facture", facture);
        model.addAttribute("clients", clientService.findAllActifs());
        model.addAttribute("pageTitle", "Nouvelle Facture");
        model.addAttribute("currentPage", "factures-clients");

        return "ventes/factures/form";
    }

    /**
     * Détails d'une facture
     */
    @GetMapping("/{id}")
    public String details(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        return factureClientService.findById(id)
                .map(facture -> {
                    // Calculer le montant payé
                    BigDecimal montantPaye = paiementClientService.getMontantPayeFacture(id);
                    facture.setMontantPaye(montantPaye);
                    
                    model.addAttribute("facture", facture);
                    model.addAttribute("lignes", ligneFactureClientService.findByFactureId(id));
                    model.addAttribute("paiements", factureClientService.getPaiements(id));
                    model.addAttribute("pageTitle", "Facture - " + facture.getNumeroFacture());
                    model.addAttribute("currentPage", "factures-clients");
                    return "ventes/factures/details";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("error", "Facture non trouvée");
                    return "redirect:/ventes/factures";
                });
    }

    /**
     * Générer une facture depuis une livraison
     */
    @PostMapping("/generer-depuis-livraison/{livraisonId}")
    public String genererDepuisLivraison(@PathVariable Long livraisonId,
            @AuthenticationPrincipal UserDetails userDetails,
            RedirectAttributes redirectAttributes) {
        try {
            Utilisateur utilisateur = utilisateurService.findByUsername(userDetails.getUsername())
                    .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

            Long factureId = factureClientService.genererDepuisLivraison(livraisonId, utilisateur);
            redirectAttributes.addFlashAttribute("success", "Facture générée avec succès");
            return "redirect:/ventes/factures/" + factureId;

        } catch (Exception e) {
            log.error("Erreur lors de la génération de facture", e);
            redirectAttributes.addFlashAttribute("error", "Erreur: " + e.getMessage());
            return "redirect:/ventes/livraisons/" + livraisonId;
        }
    }

    /**
     * Générer une facture depuis une commande
     */
    @PostMapping("/generer-depuis-commande/{commandeId}")
    public String genererDepuisCommande(@PathVariable Long commandeId,
            @AuthenticationPrincipal UserDetails userDetails,
            RedirectAttributes redirectAttributes) {
        try {
            Utilisateur utilisateur = utilisateurService.findByUsername(userDetails.getUsername())
                    .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

            Long factureId = factureClientService.genererDepuisCommande(commandeId, utilisateur);
            redirectAttributes.addFlashAttribute("success", "Facture générée avec succès");
            return "redirect:/ventes/factures/" + factureId;

        } catch (Exception e) {
            log.error("Erreur lors de la génération de facture", e);
            redirectAttributes.addFlashAttribute("error", "Erreur: " + e.getMessage());
            return "redirect:/ventes/commandes/" + commandeId;
        }
    }

    /**
     * Émettre une facture
     */
    @PostMapping("/{id}/emettre")
    public String emettre(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            factureClientService.emettre(id);
            redirectAttributes.addFlashAttribute("success", "Facture émise");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur: " + e.getMessage());
        }
        return "redirect:/ventes/factures/" + id;
    }

    /**
     * Annuler une facture
     */
    @PostMapping("/{id}/annuler")
    @PreAuthorize("hasAnyRole('RESP_COMMERCIAL', 'DIRECTEUR_VENTES', 'ADMIN')")
    public String annuler(@PathVariable Long id,
            @RequestParam(required = false) String motif,
            RedirectAttributes redirectAttributes) {
        try {
            factureClientService.annuler(id, motif);
            redirectAttributes.addFlashAttribute("success", "Facture annulée");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur: " + e.getMessage());
        }
        return "redirect:/ventes/factures/" + id;
    }

    /**
     * Afficher le formulaire de création d'avoir
     */
    @GetMapping("/{id}/creer-avoir")
    @PreAuthorize("hasAnyRole('COMPTABLE', 'RESP_COMMERCIAL', 'ADMIN')")
    public String showCreerAvoirForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        return factureClientService.findById(id)
                .map(facture -> {
                    // Calculer le montant payé
                    BigDecimal montantPaye = paiementClientService.getMontantPayeFacture(id);
                    facture.setMontantPaye(montantPaye);
                    
                    model.addAttribute("facture", facture);
                    model.addAttribute("lignes", ligneFactureClientService.findByFactureId(id));
                    model.addAttribute("pageTitle", "Créer un avoir - " + facture.getNumeroFacture());
                    model.addAttribute("currentPage", "factures-clients");
                    return "ventes/factures/avoir";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("error", "Facture non trouvée");
                    return "redirect:/ventes/factures";
                });
    }

    /**
     * Créer un avoir (POST)
     */
    @PostMapping("/{id}/creer-avoir")
    @PreAuthorize("hasAnyRole('COMPTABLE', 'RESP_COMMERCIAL', 'ADMIN')")
    public String creerAvoir(@PathVariable Long id,
            @RequestParam BigDecimal montant,
            @RequestParam String motif,
            RedirectAttributes redirectAttributes) {
        try {
            Long avoirId = factureClientService.creerAvoir(id, montant, motif);
            redirectAttributes.addFlashAttribute("success", "Avoir créé avec succès");
            return "redirect:/ventes/avoirs/" + avoirId;
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur: " + e.getMessage());
            return "redirect:/ventes/factures/" + id;
        }
    }

    /**
     * Afficher le formulaire de paiement
     */
    @GetMapping("/{id}/paiement")
    public String showPaiementForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        return factureClientService.findById(id)
                .map(facture -> {
                    // Calculer le montant payé
                    BigDecimal montantPaye = paiementClientService.getMontantPayeFacture(id);
                    facture.setMontantPaye(montantPaye);
                    
                    BigDecimal resteAPayer = facture.getMontantTtc() != null 
                            ? facture.getMontantTtc().subtract(montantPaye)
                            : BigDecimal.ZERO;
                    
                    model.addAttribute("facture", facture);
                    model.addAttribute("resteAPayer", resteAPayer);
                    model.addAttribute("paiements", factureClientService.getPaiements(id));
                    model.addAttribute("pageTitle", "Encaisser - " + facture.getNumeroFacture());
                    model.addAttribute("currentPage", "factures-clients");
                    return "ventes/factures/paiement";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("error", "Facture non trouvée");
                    return "redirect:/ventes/factures";
                });
    }

    /**
     * Enregistrer un paiement (POST)
     */
    @PostMapping("/{id}/paiement")
    public String enregistrerPaiement(@PathVariable Long id,
            @RequestParam BigDecimal montant,
            @RequestParam String modePaiement,
            @RequestParam(required = false) String reference,
            @AuthenticationPrincipal UserDetails userDetails,
            RedirectAttributes redirectAttributes) {
        try {
            factureClientService.enregistrerPaiement(id, montant, modePaiement, reference);
            redirectAttributes.addFlashAttribute("success", "Paiement enregistré");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur: " + e.getMessage());
        }
        return "redirect:/ventes/factures/" + id;
    }

    /**
     * Imprimer la facture
     */
    @GetMapping("/{id}/pdf")
    public String genererPdf(@PathVariable Long id, Model model) {
        return factureClientService.findById(id)
                .map(facture -> {
                    model.addAttribute("facture", facture);
                    model.addAttribute("lignes", ligneFactureClientService.findByFactureId(id));
                    model.addAttribute("client", facture.getClient());
                    return "ventes/factures/pdf";
                })
                .orElse("redirect:/ventes/factures");
    }

    /**
     * Relancer un client pour facture impayée
     */
    @PostMapping("/{id}/relance")
    public String envoyerRelance(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            factureClientService.envoyerRelance(id);
            redirectAttributes.addFlashAttribute("success", "Relance envoyée au client");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur: " + e.getMessage());
        }
        return "redirect:/ventes/factures/" + id;
    }

    /**
     * Rapport de créances par client
     */
    @GetMapping("/rapport-creances")
    public String rapportCreances(Model model) {
        var creancesParClient = factureClientService.getCreancesParClient();
        BigDecimal totalCreances = creancesParClient.values().stream()
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        model.addAttribute("creancesParClient", creancesParClient);
        model.addAttribute("totalCreances", totalCreances);
        model.addAttribute("pageTitle", "Rapport des Créances");
        model.addAttribute("currentPage", "factures-clients");

        return "ventes/factures/rapport-creances";
    }
}
