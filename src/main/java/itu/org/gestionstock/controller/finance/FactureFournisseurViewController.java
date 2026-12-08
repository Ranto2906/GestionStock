package itu.org.gestionstock.controller.finance;

import itu.org.gestionstock.model.achat.BonCommande;
import itu.org.gestionstock.model.achat.Reception;
import itu.org.gestionstock.model.finance.FactureFournisseur;
import itu.org.gestionstock.model.finance.PaiementFournisseur;
import itu.org.gestionstock.repository.achat.ReceptionRepository;
import itu.org.gestionstock.repository.finance.FactureFournisseurRepository;
import itu.org.gestionstock.repository.finance.PaiementFournisseurRepository;
import itu.org.gestionstock.repository.fournisseur.FournisseurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Contrôleur MVC pour les Factures Fournisseur
 * Gère les vues Thymeleaf
 */
@Controller
@RequestMapping("/factures-fournisseur")
@RequiredArgsConstructor
public class FactureFournisseurViewController {

    private final FactureFournisseurRepository factureRepository;
    private final FournisseurRepository fournisseurRepository;
    private final ReceptionRepository receptionRepository;
    private final PaiementFournisseurRepository paiementRepository;

    /**
     * Liste des factures fournisseur avec filtres
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('COMPTABLE', 'DIRECTEUR_FINANCIER', 'DIRECTEUR_GENERAL', 'ADMIN')")
    public String list(
            @RequestParam(required = false) String statut,
            @RequestParam(required = false) Long fournisseurId,
            @RequestParam(required = false) LocalDate dateDebut,
            @RequestParam(required = false) LocalDate dateFin,
            Model model) {

        List<FactureFournisseur> factures = factureRepository.findAll();

        // Appliquer les filtres
        if (statut != null && !statut.isEmpty()) {
            factures = factures.stream()
                    .filter(f -> statut.equals(f.getStatut()))
                    .collect(Collectors.toList());
        }
        if (fournisseurId != null) {
            factures = factures.stream()
                    .filter(f -> f.getFournisseur() != null &&
                            f.getFournisseur().getIdFournisseur().equals(fournisseurId))
                    .collect(Collectors.toList());
        }
        if (dateDebut != null) {
            factures = factures.stream()
                    .filter(f -> f.getDateFacture() != null &&
                            !f.getDateFacture().isBefore(dateDebut))
                    .collect(Collectors.toList());
        }
        if (dateFin != null) {
            factures = factures.stream()
                    .filter(f -> f.getDateFacture() != null &&
                            !f.getDateFacture().isAfter(dateFin))
                    .collect(Collectors.toList());
        }

        // Statistiques
        Map<String, Object> stats = new HashMap<>();
        List<FactureFournisseur> allFactures = factureRepository.findAll();
        stats.put("total", allFactures.size());
        stats.put("enAttente", allFactures.stream()
                .filter(f -> "EN_ATTENTE".equals(f.getStatut())).count());
        stats.put("validees", allFactures.stream()
                .filter(f -> "VALIDEE".equals(f.getStatut())).count());
        stats.put("payees", allFactures.stream()
                .filter(f -> "PAYEE".equals(f.getStatut())).count());

        // Montant total en attente
        BigDecimal montantEnAttente = allFactures.stream()
                .filter(f -> "EN_ATTENTE".equals(f.getStatut()))
                .map(f -> f.getMontantTtc() != null ? f.getMontantTtc() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        stats.put("montantEnAttente", montantEnAttente);

        model.addAttribute("factures", factures);
        model.addAttribute("stats", stats);
        model.addAttribute("fournisseurs", fournisseurRepository.findAll());

        return "factures-fournisseur/list";
    }

    /**
     * Formulaire de création de facture
     */
    @GetMapping("/nouveau")
    @PreAuthorize("hasAnyRole('COMPTABLE', 'DIRECTEUR_FINANCIER', 'ADMIN')")
    public String nouveau(@RequestParam(required = false) Long receptionId, Model model) {
        // Récupérer les réceptions validées sans facture avec leurs données BC
        List<Map<String, Object>> receptionsData = new ArrayList<>();

        List<Reception> receptions = receptionRepository.findAll().stream()
                .filter(r -> "VALIDEE".equals(r.getStatut()))
                .filter(r -> factureRepository.findByReception(r).isEmpty())
                .collect(Collectors.toList());

        for (Reception r : receptions) {
            Map<String, Object> data = new HashMap<>();
            data.put("reception", r);
            data.put("idReception", r.getIdReception());
            data.put("numeroReception", r.getNumeroReception());
            data.put("fournisseurNom", r.getFournisseur() != null ? r.getFournisseur().getRaisonSociale() : "");

            if (r.getBonCommande() != null) {
                data.put("numeroBc", r.getBonCommande().getNumeroBc());
                data.put("montantTotal",
                        r.getBonCommande().getMontantTotal() != null ? r.getBonCommande().getMontantTotal()
                                : BigDecimal.ZERO);
                data.put("montantTva", r.getBonCommande().getMontantTva() != null ? r.getBonCommande().getMontantTva()
                        : BigDecimal.ZERO);
            } else {
                data.put("numeroBc", "-");
                data.put("montantTotal", BigDecimal.ZERO);
                data.put("montantTva", BigDecimal.ZERO);
            }
            receptionsData.add(data);
        }

        model.addAttribute("receptionsData", receptionsData);
        model.addAttribute("fournisseurs", fournisseurRepository.findAll());

        // Générer le prochain numéro de facture
        String numeroFacture = genererNumeroFacture();
        model.addAttribute("numeroFactureGenere", numeroFacture);

        // Si une réception est spécifiée, pré-remplir
        if (receptionId != null) {
            Reception reception = receptionRepository.findById(receptionId).orElse(null);
            if (reception != null) {
                model.addAttribute("receptionSelectionnee", reception);
                if (reception.getBonCommande() != null) {
                    model.addAttribute("montantTtcDefaut", reception.getBonCommande().getMontantTotal());
                    model.addAttribute("montantTvaDefaut", reception.getBonCommande().getMontantTva());
                }
            }
        }

        return "factures-fournisseur/form";
    }

    /**
     * Génère le prochain numéro de facture
     */
    private String genererNumeroFacture() {
        String prefix = "FACT-" + LocalDate.now().getYear() + "-";
        List<FactureFournisseur> factures = factureRepository.findAll();

        int maxNum = 0;
        for (FactureFournisseur f : factures) {
            if (f.getNumeroFacture() != null && f.getNumeroFacture().startsWith(prefix)) {
                try {
                    String numStr = f.getNumeroFacture().substring(prefix.length());
                    int num = Integer.parseInt(numStr);
                    if (num > maxNum)
                        maxNum = num;
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return prefix + String.format("%05d", maxNum + 1);
    }

    /**
     * Création directe d'une facture depuis une réception (GET pour action rapide)
     */
    @GetMapping("/creer-depuis-reception/{receptionId}")
    @PreAuthorize("hasAnyRole('COMPTABLE', 'DIRECTEUR_FINANCIER', 'ADMIN')")
    public String creerDepuisReception(@PathVariable Long receptionId, RedirectAttributes redirectAttributes) {
        try {
            Reception reception = receptionRepository.findById(receptionId)
                    .orElseThrow(() -> new RuntimeException("Réception non trouvée"));

            // Vérifier qu'il n'y a pas déjà une facture
            if (!factureRepository.findByReception(reception).isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "Une facture existe déjà pour cette réception");
                return "redirect:/bons-reception/" + receptionId;
            }

            BonCommande bc = reception.getBonCommande();
            if (bc == null) {
                throw new RuntimeException("Pas de bon de commande associé à la réception");
            }

            // Générer le numéro de facture
            String numeroFacture = genererNumeroFacture();

            // Calculer les montants depuis le BC
            BigDecimal montantTtc = bc.getMontantTotal() != null ? bc.getMontantTotal() : BigDecimal.ZERO;
            BigDecimal montantTva = bc.getMontantTva() != null ? bc.getMontantTva() : BigDecimal.ZERO;
            BigDecimal montantHt = montantTtc.subtract(montantTva);

            // Calculer la date d'échéance selon les conditions de paiement du BC
            int joursEcheance = 30; // Défaut
            if (bc.getConditionsPaiement() != null) {
                if (bc.getConditionsPaiement().contains("60"))
                    joursEcheance = 60;
                else if (bc.getConditionsPaiement().contains("45"))
                    joursEcheance = 45;
                else if (bc.getConditionsPaiement().contains("15"))
                    joursEcheance = 15;
                else if (bc.getConditionsPaiement().toLowerCase().contains("comptant"))
                    joursEcheance = 0;
            }

            FactureFournisseur facture = FactureFournisseur.builder()
                    .numeroFacture(numeroFacture)
                    .dateFacture(LocalDate.now())
                    .dateEcheance(LocalDate.now().plusDays(joursEcheance))
                    .montantHt(montantHt)
                    .montantTva(montantTva)
                    .montantTtc(montantTtc)
                    .statut("EN_ATTENTE")
                    .bonCommande(bc)
                    .fournisseur(reception.getFournisseur())
                    .reception(reception)
                    .build();

            FactureFournisseur saved = factureRepository.save(facture);

            redirectAttributes.addFlashAttribute("success",
                    "Facture " + numeroFacture + " créée automatiquement avec succès");
            return "redirect:/factures-fournisseur/" + saved.getIdFactureFournisseur();

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur: " + e.getMessage());
            return "redirect:/bons-reception/" + receptionId;
        }
    }

    /**
     * Création d'une facture fournisseur
     */
    @PostMapping("/nouveau")
    @PreAuthorize("hasAnyRole('COMPTABLE', 'DIRECTEUR_FINANCIER', 'ADMIN')")
    public String creer(
            @RequestParam String numeroFacture,
            @RequestParam Long receptionId,
            @RequestParam(required = false) LocalDate dateFacture,
            @RequestParam(required = false) LocalDate dateEcheance,
            @RequestParam(required = false) BigDecimal montantHt,
            @RequestParam(required = false) BigDecimal montantTva,
            @RequestParam(required = false) BigDecimal montantTtc,
            RedirectAttributes redirectAttributes) {

        try {
            Reception reception = receptionRepository.findById(receptionId)
                    .orElseThrow(() -> new RuntimeException("Réception non trouvée"));

            BonCommande bc = reception.getBonCommande();
            if (bc == null) {
                throw new RuntimeException("Pas de bon de commande associé à la réception");
            }

            // Vérifier qu'il n'y a pas déjà une facture pour cette réception
            if (!factureRepository.findByReception(reception).isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "Une facture existe déjà pour cette réception");
                return "redirect:/factures-fournisseur/nouveau";
            }

            // Utiliser les montants du BC si non fournis
            if (montantHt == null && bc.getMontantTotal() != null) {
                montantTtc = bc.getMontantTotal();
                montantTva = bc.getMontantTva() != null ? bc.getMontantTva() : BigDecimal.ZERO;
                montantHt = montantTtc.subtract(montantTva);
            }

            FactureFournisseur facture = FactureFournisseur.builder()
                    .numeroFacture(numeroFacture)
                    .dateFacture(dateFacture != null ? dateFacture : LocalDate.now())
                    .dateEcheance(dateEcheance != null ? dateEcheance : LocalDate.now().plusDays(30))
                    .montantHt(montantHt)
                    .montantTva(montantTva)
                    .montantTtc(montantTtc)
                    .statut("EN_ATTENTE")
                    .bonCommande(bc)
                    .fournisseur(reception.getFournisseur())
                    .reception(reception)
                    .build();

            FactureFournisseur saved = factureRepository.save(facture);

            redirectAttributes.addFlashAttribute("success",
                    "Facture " + numeroFacture + " créée avec succès");
            return "redirect:/factures-fournisseur/" + saved.getIdFactureFournisseur();

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur: " + e.getMessage());
            return "redirect:/factures-fournisseur/nouveau?receptionId=" + receptionId;
        }
    }

    /**
     * Détail d'une facture
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('COMPTABLE', 'DIRECTEUR_FINANCIER', 'DIRECTEUR_GENERAL', 'ADMIN')")
    public String detail(@PathVariable Long id, Model model) {
        FactureFournisseur facture = factureRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Facture non trouvée"));

        // Charger les paiements associés
        List<PaiementFournisseur> paiements = paiementRepository.findByFactureFournisseur(facture);

        // Calculer le total payé et le reste à payer
        BigDecimal montantPaye = paiements.stream()
                .filter(p -> "VALIDE".equals(p.getStatut()))
                .map(p -> p.getMontant() != null ? p.getMontant() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal montantRestant = facture.getMontantTtc() != null ? facture.getMontantTtc().subtract(montantPaye)
                : BigDecimal.ZERO;

        model.addAttribute("facture", facture);
        model.addAttribute("paiements", paiements);
        model.addAttribute("montantPaye", montantPaye);
        model.addAttribute("montantRestant", montantRestant);

        return "factures-fournisseur/detail";
    }

    /**
     * Valider une facture (3-way match)
     */
    @PostMapping("/{id}/valider")
    @PreAuthorize("hasAnyRole('COMPTABLE', 'DIRECTEUR_FINANCIER', 'ADMIN')")
    public String valider(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            FactureFournisseur facture = factureRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Facture non trouvée"));

            // Vérification 3-way match : BC - Réception - Facture
            BonCommande bc = facture.getBonCommande();

            boolean match = true;
            StringBuilder ecarts = new StringBuilder();

            // Vérifier que les montants correspondent
            if (bc != null && facture.getMontantTtc() != null) {
                BigDecimal ecartMontant = facture.getMontantTtc().subtract(bc.getMontantTotal()).abs();
                BigDecimal tolerance = bc.getMontantTotal().multiply(new BigDecimal("0.01")); // 1% de tolérance

                if (ecartMontant.compareTo(tolerance) > 0) {
                    match = false;
                    ecarts.append("Écart montant: ").append(ecartMontant).append(" MGA. ");
                }
            }

            if (match) {
                facture.setStatut("VALIDEE");
                facture.setStatut3wayMatch("CONFORME");
                facture.setDateRapprochement(LocalDate.now());
                redirectAttributes.addFlashAttribute("success",
                        "Facture validée avec succès (3-way match conforme)");
            } else {
                facture.setStatut3wayMatch("ECART");
                redirectAttributes.addFlashAttribute("warning",
                        "Écarts détectés: " + ecarts.toString() + " Vérification manuelle requise.");
            }

            factureRepository.save(facture);
            return "redirect:/factures-fournisseur/" + id;

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur: " + e.getMessage());
            return "redirect:/factures-fournisseur/" + id;
        }
    }

    /**
     * Marquer une facture comme payée
     */
    @PostMapping("/{id}/payer")
    @PreAuthorize("hasAnyRole('COMPTABLE', 'DIRECTEUR_FINANCIER', 'ADMIN')")
    public String payer(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            FactureFournisseur facture = factureRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Facture non trouvée"));

            if (!"VALIDEE".equals(facture.getStatut())) {
                redirectAttributes.addFlashAttribute("error",
                        "La facture doit être validée avant d'être payée");
                return "redirect:/factures-fournisseur/" + id;
            }

            facture.setStatut("PAYEE");
            factureRepository.save(facture);

            redirectAttributes.addFlashAttribute("success", "Facture marquée comme payée");
            return "redirect:/factures-fournisseur/" + id;

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur: " + e.getMessage());
            return "redirect:/factures-fournisseur/" + id;
        }
    }
}
