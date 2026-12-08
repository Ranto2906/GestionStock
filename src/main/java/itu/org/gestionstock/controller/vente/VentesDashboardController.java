package itu.org.gestionstock.controller.vente;

import itu.org.gestionstock.service.client.ClientService;
import itu.org.gestionstock.service.finance.FactureClientService;
import itu.org.gestionstock.service.vente.CommandeClientService;
import itu.org.gestionstock.service.vente.DevisClientService;
import itu.org.gestionstock.service.vente.LivraisonService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.math.BigDecimal;
import java.util.List;

/**
 * Tableau de bord des ventes avec KPIs
 */
@Controller
@RequestMapping("/ventes")
@RequiredArgsConstructor
@Slf4j
@PreAuthorize("hasAnyRole('COMMERCIAL', 'RESP_COMMERCIAL', 'DIRECTEUR_VENTES', 'ADMIN')")
public class VentesDashboardController {

    private final CommandeClientService commandeClientService;
    private final DevisClientService devisClientService;
    private final LivraisonService livraisonService;
    private final FactureClientService factureClientService;
    private final ClientService clientService;

    /**
     * Tableau de bord principal des ventes
     */
    @GetMapping
    public String dashboard(Model model) {
        // KPI Commandes
        long commandesEnCours = commandeClientService.countByStatuts(
                List.of("VALIDEE", "EN_PREPARATION", "EN_COURS_LIVRAISON"));
        long commandesLivrees = commandeClientService.countByStatut("LIVREE");
        long commandesEnRetard = commandeClientService.countEnRetard();
        BigDecimal tauxAnnulation = commandeClientService.calculerTauxAnnulation();

        // Backlog
        BigDecimal montantBacklog = commandeClientService.getMontantBacklog();
        int nombreCommandesBacklog = commandeClientService.getBacklog().size();

        // Factures et paiements
        BigDecimal totalFactures = factureClientService.getTotalFactures();
        BigDecimal totalPaiements = factureClientService.getTotalPaiements();
        BigDecimal totalCreances = totalFactures.subtract(totalPaiements);

        // Devis
        long devisBrouillon = devisClientService.findByStatut("BROUILLON", null).getTotalElements();
        long devisEnvoyes = devisClientService.findByStatut("ENVOYE", null).getTotalElements();
        long devisAcceptes = devisClientService.findByStatut("ACCEPTE", null).getTotalElements();

        // Livraisons en cours
        long livraisonsEnPreparation = livraisonService.findByStatut("EN_PREPARATION").size();
        long livraisonsEnCours = livraisonService.findByStatut("EN_COURS").size();

        // Clients actifs
        long clientsActifs = clientService.findAllActifs().size();

        // Ajouter au modèle
        model.addAttribute("commandesEnCours", commandesEnCours);
        model.addAttribute("commandesLivrees", commandesLivrees);
        model.addAttribute("commandesEnRetard", commandesEnRetard);
        model.addAttribute("tauxAnnulation", tauxAnnulation);

        model.addAttribute("montantBacklog", montantBacklog);
        model.addAttribute("nombreCommandesBacklog", nombreCommandesBacklog);

        model.addAttribute("totalFactures", totalFactures);
        model.addAttribute("totalPaiements", totalPaiements);
        model.addAttribute("totalCreances", totalCreances);

        model.addAttribute("devisBrouillon", devisBrouillon);
        model.addAttribute("devisEnvoyes", devisEnvoyes);
        model.addAttribute("devisAcceptes", devisAcceptes);

        model.addAttribute("livraisonsEnPreparation", livraisonsEnPreparation);
        model.addAttribute("livraisonsEnCours", livraisonsEnCours);

        model.addAttribute("clientsActifs", clientsActifs);

        model.addAttribute("pageTitle", "Tableau de bord Ventes");
        model.addAttribute("currentPage", "ventes-dashboard");

        return "ventes/dashboard";
    }

    /**
     * Redirection vers la page des devis
     */
    @GetMapping("/devis-redirect")
    public String redirectDevis() {
        return "redirect:/ventes/devis";
    }

    /**
     * Redirection vers la page des commandes
     */
    @GetMapping("/commandes-redirect")
    public String redirectCommandes() {
        return "redirect:/ventes/commandes";
    }
}
