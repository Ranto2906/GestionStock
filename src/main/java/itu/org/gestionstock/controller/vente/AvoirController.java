package itu.org.gestionstock.controller.vente;

import itu.org.gestionstock.model.auth.Utilisateur;
import itu.org.gestionstock.model.finance.Avoir;
import itu.org.gestionstock.model.finance.FactureClient;
import itu.org.gestionstock.service.auth.UtilisateurService;
import itu.org.gestionstock.service.client.ClientService;
import itu.org.gestionstock.service.finance.AvoirService;
import itu.org.gestionstock.service.finance.FactureClientService;
import itu.org.gestionstock.service.stock.GestionStockService;
import itu.org.gestionstock.dto.stock.EntreeStockDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Contrôleur pour la gestion des Avoirs
 * Conforme au CDC Module Vente - Section 4.6
 * 
 * Workflow: Commercial crée → Responsable Ventes valide
 * Types: Retour marchandise (avec réintégration stock) ou Avoir financier (sans retour)
 */
@Controller
@RequestMapping("/ventes/avoirs")
@RequiredArgsConstructor
@Slf4j
@PreAuthorize("hasAnyRole('COMMERCIAL', 'RESP_COMMERCIAL', 'COMPTABLE', 'ADMIN')")
public class AvoirController {

    private final AvoirService avoirService;
    private final FactureClientService factureClientService;
    private final ClientService clientService;
    private final UtilisateurService utilisateurService;
    private final GestionStockService gestionStockService;

    /**
     * Liste des avoirs avec filtres
     */
    @GetMapping
    public String list(
            @RequestParam(required = false) String statut,
            @RequestParam(required = false) Long clientId,
            Model model) {

        List<Avoir> avoirs;
        if (statut != null && !statut.isEmpty()) {
            avoirs = avoirService.findByStatut(statut);
        } else if (clientId != null) {
            avoirs = avoirService.findByClientId(clientId);
        } else {
            avoirs = avoirService.findAll();
        }

        // Statistiques
        long totalEmis = avoirService.findByStatut("EMIS").size();
        long totalValides = avoirService.findByStatut("VALIDE").size();
        long totalComptabilises = avoirService.findByStatut("COMPTABILISE").size();
        
        BigDecimal montantTotal = avoirs.stream()
                .filter(a -> a.getMontantTtc() != null)
                .map(Avoir::getMontantTtc)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        model.addAttribute("avoirs", avoirs);
        model.addAttribute("clients", clientService.findAllActifs());
        model.addAttribute("totalEmis", totalEmis);
        model.addAttribute("totalValides", totalValides);
        model.addAttribute("totalComptabilises", totalComptabilises);
        model.addAttribute("montantTotal", montantTotal);
        model.addAttribute("statutFiltre", statut);
        model.addAttribute("clientIdFiltre", clientId);
        model.addAttribute("pageTitle", "Gestion des Avoirs");
        model.addAttribute("currentPage", "ventes-avoirs");

        return "ventes/avoirs/list";
    }

    /**
     * Détails d'un avoir
     */
    @GetMapping("/{id}")
    public String details(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        return avoirService.findById(id)
                .map(avoir -> {
                    model.addAttribute("avoir", avoir);
                    model.addAttribute("pageTitle", "Avoir " + avoir.getNumeroAvoir());
                    model.addAttribute("currentPage", "ventes-avoirs");
                    return "ventes/avoirs/details";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("error", "Avoir non trouvé");
                    return "redirect:/ventes/avoirs";
                });
    }

    /**
     * Valider un avoir (Responsable Ventes uniquement)
     * CDC: "Validation obligatoire Responsable Ventes"
     */
    @PostMapping("/{id}/valider")
    @PreAuthorize("hasAnyRole('RESP_COMMERCIAL', 'DIRECTEUR_VENTES', 'ADMIN')")
    public String valider(
            @PathVariable Long id,
            @RequestParam(required = false) boolean retourStock,
            @RequestParam(required = false) Long depotId,
            @AuthenticationPrincipal UserDetails userDetails,
            RedirectAttributes redirectAttributes) {
        try {
            Avoir avoir = avoirService.findById(id)
                    .orElseThrow(() -> new RuntimeException("Avoir non trouvé"));

            if (!"EMIS".equals(avoir.getStatut())) {
                throw new RuntimeException("Seul un avoir EMIS peut être validé");
            }

            // Vérification: validateur != créateur (CDC séparation des tâches)
            Utilisateur validateur = utilisateurService.findByUsername(userDetails.getUsername())
                    .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
            
            if (avoir.getCreatedBy() != null && 
                avoir.getCreatedBy().getIdUtilisateur().equals(validateur.getIdUtilisateur())) {
                throw new RuntimeException("Vous ne pouvez pas valider un avoir que vous avez créé (séparation des tâches)");
            }

            // Si retour marchandise, réintégrer le stock
            if (retourStock && depotId != null && avoir.getFacture() != null) {
                // TODO: Créer mouvement entrée stock pour retour
                log.info("Réintégration stock pour avoir {} sur dépôt {}", avoir.getNumeroAvoir(), depotId);
            }

            avoir.setStatut("VALIDE");
            avoirService.save(avoir);

            log.info("Avoir {} validé par {}", avoir.getNumeroAvoir(), userDetails.getUsername());
            redirectAttributes.addFlashAttribute("success", "Avoir validé avec succès");

        } catch (Exception e) {
            log.error("Erreur lors de la validation de l'avoir {}", id, e);
            redirectAttributes.addFlashAttribute("error", "Erreur: " + e.getMessage());
        }
        return "redirect:/ventes/avoirs/" + id;
    }

    /**
     * Comptabiliser un avoir
     */
    @PostMapping("/{id}/comptabiliser")
    @PreAuthorize("hasAnyRole('COMPTABLE', 'DAF', 'ADMIN')")
    public String comptabiliser(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            Avoir avoir = avoirService.findById(id)
                    .orElseThrow(() -> new RuntimeException("Avoir non trouvé"));

            if (!"VALIDE".equals(avoir.getStatut())) {
                throw new RuntimeException("Seul un avoir VALIDE peut être comptabilisé");
            }

            avoir.setStatut("COMPTABILISE");
            avoirService.save(avoir);

            log.info("Avoir {} comptabilisé", avoir.getNumeroAvoir());
            redirectAttributes.addFlashAttribute("success", "Avoir comptabilisé avec succès");

        } catch (Exception e) {
            log.error("Erreur lors de la comptabilisation de l'avoir {}", id, e);
            redirectAttributes.addFlashAttribute("error", "Erreur: " + e.getMessage());
        }
        return "redirect:/ventes/avoirs/" + id;
    }

    /**
     * Annuler un avoir (si non comptabilisé)
     */
    @PostMapping("/{id}/annuler")
    @PreAuthorize("hasAnyRole('RESP_COMMERCIAL', 'DIRECTEUR_VENTES', 'ADMIN')")
    public String annuler(
            @PathVariable Long id,
            @RequestParam String motif,
            RedirectAttributes redirectAttributes) {
        try {
            Avoir avoir = avoirService.findById(id)
                    .orElseThrow(() -> new RuntimeException("Avoir non trouvé"));

            if ("COMPTABILISE".equals(avoir.getStatut())) {
                throw new RuntimeException("Impossible d'annuler un avoir comptabilisé");
            }

            avoir.setStatut("ANNULE");
            avoir.setMotif(avoir.getMotif() + " [ANNULÉ: " + motif + "]");
            avoirService.save(avoir);

            log.info("Avoir {} annulé. Motif: {}", avoir.getNumeroAvoir(), motif);
            redirectAttributes.addFlashAttribute("success", "Avoir annulé");

        } catch (Exception e) {
            log.error("Erreur lors de l'annulation de l'avoir {}", id, e);
            redirectAttributes.addFlashAttribute("error", "Erreur: " + e.getMessage());
        }
        return "redirect:/ventes/avoirs/" + id;
    }

    /**
     * Générer un numéro d'avoir unique
     */
    private String generateNumeroAvoir() {
        String prefix = "AVO-" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMM")) + "-";
        int count = 1;
        String numero;
        do {
            numero = prefix + String.format("%04d", count++);
        } while (avoirService.existsByNumero(numero));
        return numero;
    }
}
