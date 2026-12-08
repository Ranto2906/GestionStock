package itu.org.gestionstock.controller.vente;

import itu.org.gestionstock.model.auth.Utilisateur;
import itu.org.gestionstock.model.finance.PaiementClient;
import itu.org.gestionstock.service.auth.UtilisateurService;
import itu.org.gestionstock.service.client.ClientService;
import itu.org.gestionstock.service.finance.FactureClientService;
import itu.org.gestionstock.service.finance.PaiementClientService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/ventes/paiements")
@RequiredArgsConstructor
@Slf4j
@PreAuthorize("hasAnyRole('COMPTABLE', 'TRESORIER', 'RESP_COMMERCIAL', 'ADMIN')")
public class PaiementClientController {

    private final PaiementClientService paiementClientService;
    private final FactureClientService factureClientService;
    private final ClientService clientService;
    private final UtilisateurService utilisateurService;

    /**
     * Liste des paiements
     */
    @GetMapping
    public String list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) Long clientId,
            @RequestParam(required = false) String modePaiement,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin,
            Model model) {

        PageRequest pageRequest = PageRequest.of(page, size, Sort.by("datePaiement").descending());
        Page<PaiementClient> paiements;

        if (clientId != null) {
            paiements = paiementClientService.findByClientId(clientId, pageRequest);
        } else if (dateDebut != null && dateFin != null) {
            paiements = paiementClientService.findByPeriode(dateDebut, dateFin, pageRequest);
        } else {
            paiements = paiementClientService.findAll(pageRequest);
        }

        // Totaux par mode de paiement
        Map<String, BigDecimal> totauxParMode = paiementClientService.getTotauxParModePaiement(dateDebut, dateFin);

        model.addAttribute("paiements", paiements);
        model.addAttribute("clients", clientService.findAllActifs());
        model.addAttribute("modesPaiement",
                List.of("ESPECES", "CHEQUE", "VIREMENT", "CARTE_BANCAIRE", "MOBILE_MONEY", "TRAITE"));
        model.addAttribute("totauxParMode", totauxParMode);
        model.addAttribute("clientId", clientId);
        model.addAttribute("modePaiement", modePaiement);
        model.addAttribute("dateDebut", dateDebut);
        model.addAttribute("dateFin", dateFin);
        model.addAttribute("pageTitle", "Paiements Clients");
        model.addAttribute("currentPage", "paiements-clients");

        return "ventes/paiements/list";
    }

    /**
     * Formulaire d'encaissement
     */
    @GetMapping("/nouveau")
    public String showCreateForm(@RequestParam(required = false) Long factureId,
            @RequestParam(required = false) Long clientId,
            Model model) {

        PaiementClient paiement = new PaiementClient();
        paiement.setDatePaiement(LocalDate.now());

        if (factureId != null) {
            factureClientService.findById(factureId).ifPresent(facture -> {
                paiement.setFactureClient(facture);
                // Le montant par défaut est le montant TTC de la facture
                paiement.setMontant(facture.getMontantTtc());
                model.addAttribute("facture", facture);
            });
        }

        model.addAttribute("paiement", paiement);
        model.addAttribute("clients", clientService.findAllActifs());
        model.addAttribute("modesPaiement",
                List.of("ESPECES", "CHEQUE", "VIREMENT", "CARTE_BANCAIRE", "MOBILE_MONEY", "TRAITE"));
        model.addAttribute("pageTitle", "Nouvel Encaissement");
        model.addAttribute("currentPage", "paiements-clients");

        return "ventes/paiements/form";
    }

    /**
     * Détails d'un paiement
     */
    @GetMapping("/{id}")
    public String details(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        return paiementClientService.findById(id)
                .map(paiement -> {
                    model.addAttribute("paiement", paiement);
                    model.addAttribute("pageTitle", "Paiement - " + paiement.getNumeroPaiement());
                    model.addAttribute("currentPage", "paiements-clients");
                    return "ventes/paiements/details";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("error", "Paiement non trouvé");
                    return "redirect:/ventes/paiements";
                });
    }

    /**
     * Enregistrer un paiement
     */
    @PostMapping("/enregistrer")
    public String save(@ModelAttribute PaiementClient paiement,
            @RequestParam(required = false) Long clientId,
            @RequestParam(required = false) Long factureId,
            @RequestParam(required = false) List<Long> factureIds,
            @RequestParam(required = false) List<BigDecimal> montantsParFacture,
            @AuthenticationPrincipal UserDetails userDetails,
            RedirectAttributes redirectAttributes) {

        try {
            Utilisateur utilisateur = utilisateurService.findByUsername(userDetails.getUsername())
                    .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

            // Générer le numéro de paiement
            if (paiement.getNumeroPaiement() == null || paiement.getNumeroPaiement().isEmpty()) {
                paiement.setNumeroPaiement(paiementClientService.generateReference());
            }

            // Cas 1: Paiement sur une seule facture
            if (factureId != null) {
                factureClientService.findById(factureId).ifPresent(paiement::setFactureClient);
            }
            // Cas 2: Répartition sur plusieurs factures - L'affectation sera gérée après
            // sauvegarde
            // Cas 3: Paiement global client - non supporté directement

            PaiementClient saved = paiementClientService.save(paiement);

            // Affecter aux factures si paiement multiple
            if (factureIds != null && !factureIds.isEmpty() && montantsParFacture != null) {
                for (int i = 0; i < factureIds.size(); i++) {
                    if (montantsParFacture.get(i) != null && montantsParFacture.get(i).compareTo(BigDecimal.ZERO) > 0) {
                        paiementClientService.affecterAFacture(saved.getIdPaiementClient(), factureIds.get(i),
                                montantsParFacture.get(i));
                    }
                }
            }

            redirectAttributes.addFlashAttribute("success", "Paiement enregistré avec succès");
            return "redirect:/ventes/paiements/" + saved.getIdPaiementClient();

        } catch (Exception e) {
            log.error("Erreur lors de l'enregistrement du paiement", e);
            redirectAttributes.addFlashAttribute("error", "Erreur: " + e.getMessage());
            return "redirect:/ventes/paiements/nouveau";
        }
    }

    /**
     * Annuler un paiement
     */
    @PostMapping("/{id}/annuler")
    @PreAuthorize("hasAnyRole('TRESORIER', 'ADMIN')")
    public String annuler(@PathVariable Long id,
            @RequestParam(required = false) String motif,
            RedirectAttributes redirectAttributes) {
        try {
            paiementClientService.annuler(id, motif);
            redirectAttributes.addFlashAttribute("success", "Paiement annulé");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur: " + e.getMessage());
        }
        return "redirect:/ventes/paiements/" + id;
    }

    /**
     * Rapprochement bancaire
     */
    @GetMapping("/rapprochement")
    @PreAuthorize("hasAnyRole('TRESORIER', 'COMPTABLE', 'ADMIN')")
    public String rapprochement(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin,
            Model model) {

        if (dateDebut == null)
            dateDebut = LocalDate.now().withDayOfMonth(1);
        if (dateFin == null)
            dateFin = LocalDate.now();

        List<PaiementClient> paiementsNonRapproches = paiementClientService.findNonRapproches(dateDebut, dateFin);
        BigDecimal totalNonRapproche = paiementsNonRapproches.stream()
                .map(PaiementClient::getMontant)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        model.addAttribute("paiements", paiementsNonRapproches);
        model.addAttribute("totalNonRapproche", totalNonRapproche);
        model.addAttribute("dateDebut", dateDebut);
        model.addAttribute("dateFin", dateFin);
        model.addAttribute("pageTitle", "Rapprochement Bancaire");
        model.addAttribute("currentPage", "paiements-clients");

        return "ventes/paiements/rapprochement";
    }

    /**
     * Marquer des paiements comme rapprochés
     */
    @PostMapping("/rapprocher")
    @PreAuthorize("hasAnyRole('TRESORIER', 'COMPTABLE', 'ADMIN')")
    public String rapprocher(@RequestParam List<Long> paiementIds,
            @RequestParam String referenceReleve,
            RedirectAttributes redirectAttributes) {
        try {
            paiementClientService.rapprocher(paiementIds, referenceReleve);
            redirectAttributes.addFlashAttribute("success", paiementIds.size() + " paiement(s) rapproché(s)");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur: " + e.getMessage());
        }
        return "redirect:/ventes/paiements/rapprochement";
    }

    /**
     * Journal des encaissements
     */
    @GetMapping("/journal")
    public String journal(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            Model model) {

        if (date == null)
            date = LocalDate.now();

        List<PaiementClient> paiementsDuJour = paiementClientService.findByDate(date);
        BigDecimal totalJour = paiementsDuJour.stream()
                .map(PaiementClient::getMontant)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Répartition par mode
        Map<String, BigDecimal> parMode = paiementClientService.getTotauxParModePaiement(date, date);

        model.addAttribute("paiements", paiementsDuJour);
        model.addAttribute("totalJour", totalJour);
        model.addAttribute("parMode", parMode);
        model.addAttribute("date", date);
        model.addAttribute("pageTitle", "Journal des Encaissements");
        model.addAttribute("currentPage", "paiements-clients");

        return "ventes/paiements/journal";
    }

    /**
     * API: Factures impayées d'un client
     */
    @GetMapping("/api/factures-client/{clientId}")
    @ResponseBody
    public List<Map<String, Object>> getFacturesClient(@PathVariable Long clientId) {
        return factureClientService.findImpayeesByClient(clientId).stream()
                .map(f -> {
                    BigDecimal montantPaye = paiementClientService.getMontantPayeFacture(f.getIdFactureClient());
                    BigDecimal resteAPayer = f.getMontantTtc().subtract(montantPaye);
                    Map<String, Object> result = new HashMap<>();
                    result.put("id", f.getIdFactureClient());
                    result.put("numero", f.getNumeroFacture());
                    result.put("montantTtc", f.getMontantTtc());
                    result.put("montantPaye", montantPaye);
                    result.put("resteAPayer", resteAPayer);
                    result.put("dateEcheance", f.getDateEcheance() != null ? f.getDateEcheance().toString() : "");
                    return result;
                })
                .toList();
    }

    /**
     * Reçu de paiement PDF
     */
    @GetMapping("/{id}/recu")
    public String genererRecu(@PathVariable Long id, Model model) {
        return paiementClientService.findById(id)
                .map(paiement -> {
                    model.addAttribute("paiement", paiement);
                    // Client is accessed via factureClient
                    if (paiement.getFactureClient() != null) {
                        model.addAttribute("client", paiement.getFactureClient().getClient());
                    }
                    return "ventes/paiements/recu";
                })
                .orElse("redirect:/ventes/paiements");
    }
}
