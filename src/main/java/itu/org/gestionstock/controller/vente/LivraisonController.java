package itu.org.gestionstock.controller.vente;

import itu.org.gestionstock.dto.stock.SortieStockDTO;
import itu.org.gestionstock.model.auth.Utilisateur;
import itu.org.gestionstock.model.stock.Depot;
import itu.org.gestionstock.model.stock.enums.TypeMouvement;
import itu.org.gestionstock.model.vente.CommandeClient;
import itu.org.gestionstock.model.vente.LigneCommandeClient;
import itu.org.gestionstock.model.vente.LigneLivraison;
import itu.org.gestionstock.model.vente.Livraison;
import itu.org.gestionstock.service.auth.UtilisateurService;
import itu.org.gestionstock.service.stock.DepotService;
import itu.org.gestionstock.service.stock.GestionStockService;
import itu.org.gestionstock.service.stock.ReservationStockService;
import itu.org.gestionstock.service.vente.CommandeClientService;
import itu.org.gestionstock.service.vente.LigneCommandeClientService;
import itu.org.gestionstock.service.vente.LigneLivraisonService;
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
@RequestMapping("/ventes/livraisons")
@RequiredArgsConstructor
@Slf4j
@PreAuthorize("hasAnyRole('MAGASINIER', 'RESP_LOGISTIQUE', 'COMMERCIAL', 'RESP_COMMERCIAL', 'ADMIN')")
public class LivraisonController {

    private final LivraisonService livraisonService;
    private final LigneLivraisonService ligneLivraisonService;
    private final CommandeClientService commandeClientService;
    private final LigneCommandeClientService ligneCommandeClientService;
    private final DepotService depotService;
    private final UtilisateurService utilisateurService;
    private final ReservationStockService reservationStockService;
    private final GestionStockService gestionStockService;

    /**
     * Liste des livraisons
     */
    @GetMapping
    public String list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String statut,
            @RequestParam(required = false) Long commandeId,
            Model model) {

        PageRequest pageRequest = PageRequest.of(page, size, Sort.by("dateLivraison").descending());
        Page<Livraison> livraisons;

        if (statut != null && !statut.isEmpty()) {
            livraisons = livraisonService.findByStatut(statut, pageRequest);
        } else if (commandeId != null) {
            livraisons = livraisonService.findByCommandeId(commandeId, pageRequest);
        } else {
            livraisons = livraisonService.findAll(pageRequest);
        }

        // Compteurs pour les statistiques
        long aPreprarer = livraisonService.countByStatut("EN_PREPARATION");
        long pretes = livraisonService.countByStatut("PRETE");
        long enCours = livraisonService.countByStatut("EN_COURS");
        long livreesMois = livraisonService.countLivreesMois();

        model.addAttribute("livraisons", livraisons);
        model.addAttribute("livraisonsAPreprarer", aPreprarer);
        model.addAttribute("livraisonsPretes", pretes);
        model.addAttribute("livraisonsEnCours", enCours);
        model.addAttribute("livraisonsLivreesMois", livreesMois);
        model.addAttribute("statuts", List.of("EN_PREPARATION", "PRETE", "EN_COURS", "LIVREE", "PARTIELLE", "ANNULEE"));
        model.addAttribute("statut", statut);
        model.addAttribute("pageTitle", "Livraisons");
        model.addAttribute("currentPage", "livraisons");

        return "ventes/livraisons/list";
    }

    /**
     * Livraisons en préparation (picking)
     */
    @GetMapping("/picking")
    @PreAuthorize("hasAnyRole('MAGASINIER', 'RESP_LOGISTIQUE', 'ADMIN')")
    public String picking(Model model) {
        // Récupérer les livraisons par statut
        List<Livraison> livraisonsAPreprarer = livraisonService.findByStatut("EN_PREPARATION");
        List<Livraison> livraisonsPretes = livraisonService.findByStatut("PRETE");
        List<Livraison> livraisonsEnCours = livraisonService.findByStatut("EN_COURS");
        
        // Charger les lignes pour chaque livraison à préparer
        livraisonsAPreprarer.forEach(liv -> {
            liv.setLignes(ligneLivraisonService.findByLivraisonId(liv.getIdLivraison()));
        });

        model.addAttribute("livraisonsAPreprarer", livraisonsAPreprarer);
        model.addAttribute("livraisonsPretes", livraisonsPretes);
        model.addAttribute("livraisonsEnCours", livraisonsEnCours);
        model.addAttribute("pageTitle", "Picking - Préparation des commandes");
        model.addAttribute("currentPage", "livraisons");

        return "ventes/livraisons/picking";
    }

    /**
     * Créer une livraison pour une commande
     */
    @GetMapping("/nouvelle")
    public String showCreateForm(@RequestParam Long commandeId, Model model, RedirectAttributes redirectAttributes) {
        return commandeClientService.findById(commandeId)
                .map(commande -> {
                    if (!"VALIDEE".equals(commande.getStatut()) && !"EN_PREPARATION".equals(commande.getStatut())) {
                        redirectAttributes.addFlashAttribute("error",
                                "La commande doit être validée pour créer une livraison");
                        return "redirect:/ventes/commandes/" + commandeId;
                    }

                    Livraison livraison = new Livraison();
                    livraison.setCommande(commande);
                    livraison.setClient(commande.getClient());
                    livraison.setDateLivraison(LocalDate.now());
                    livraison.setAdresseLivraison(commande.getClient().getAdresseLivraison());

                    model.addAttribute("livraison", livraison);
                    model.addAttribute("commande", commande);
                    model.addAttribute("lignesCommande", ligneCommandeClientService.findByCommandeId(commandeId));
                    model.addAttribute("depots", depotService.findAll());
                    model.addAttribute("pageTitle", "Nouvelle Livraison");
                    model.addAttribute("currentPage", "livraisons");

                    return "ventes/livraisons/form";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("error", "Commande non trouvée");
                    return "redirect:/ventes/commandes";
                });
    }

    /**
     * Détails d'une livraison
     */
    @GetMapping("/{id}")
    public String details(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        return livraisonService.findById(id)
                .map(livraison -> {
                    model.addAttribute("livraison", livraison);
                    model.addAttribute("lignes", ligneLivraisonService.findByLivraisonId(id));
                    model.addAttribute("commande", livraison.getCommande());
                    model.addAttribute("pageTitle", "Livraison - " + livraison.getNumeroLivraison());
                    model.addAttribute("currentPage", "livraisons");
                    return "ventes/livraisons/details";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("error", "Livraison non trouvée");
                    return "redirect:/ventes/livraisons";
                });
    }

    /**
     * Enregistrer une livraison
     */
    @PostMapping("/enregistrer")
    @PreAuthorize("hasAnyRole('MAGASINIER', 'RESP_LOGISTIQUE', 'ADMIN')")
    public String save(@ModelAttribute Livraison livraison,
            @RequestParam Long commandeId,
            @RequestParam Long depotId,
            @RequestParam(required = false) List<Long> ligneCommandeIds,
            @RequestParam(required = false) List<BigDecimal> quantitesLivrees,
            @AuthenticationPrincipal UserDetails userDetails,
            RedirectAttributes redirectAttributes) {

        try {
            CommandeClient commande = commandeClientService.findById(commandeId)
                    .orElseThrow(() -> new RuntimeException("Commande non trouvée"));

            Depot depot = depotService.findById(depotId)
                    .orElseThrow(() -> new RuntimeException("Dépôt non trouvé"));

            Utilisateur magasinier = utilisateurService.findByUsername(userDetails.getUsername())
                    .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

            // Configurer la livraison
            livraison.setCommande(commande);
            livraison.setClient(commande.getClient());
            livraison.setDepot(depot);
            livraison.setMagasinier(magasinier);
            livraison.setNumeroLivraison(livraisonService.generateNumero());
            livraison.setStatut("EN_PREPARATION");

            Livraison savedLivraison = livraisonService.save(livraison);

            // Créer les lignes de livraison
            if (ligneCommandeIds != null && !ligneCommandeIds.isEmpty()) {
                for (int i = 0; i < ligneCommandeIds.size(); i++) {
                    if (quantitesLivrees.get(i) != null && quantitesLivrees.get(i).compareTo(BigDecimal.ZERO) > 0) {
                        LigneCommandeClient ligneCommande = ligneCommandeClientService.findById(ligneCommandeIds.get(i))
                                .orElseThrow(() -> new RuntimeException("Ligne commande non trouvée"));

                        LigneLivraison ligneLivraison = new LigneLivraison();
                        ligneLivraison.setLivraison(savedLivraison);
                        ligneLivraison.setLigneCommande(ligneCommande);
                        ligneLivraison.setArticle(ligneCommande.getArticle());
                        ligneLivraison.setQuantite(quantitesLivrees.get(i));

                        ligneLivraisonService.save(ligneLivraison);
                    }
                }
            }

            redirectAttributes.addFlashAttribute("success", "Livraison créée avec succès");
            return "redirect:/ventes/livraisons/" + savedLivraison.getIdLivraison();

        } catch (Exception e) {
            log.error("Erreur lors de la création de la livraison", e);
            redirectAttributes.addFlashAttribute("error", "Erreur: " + e.getMessage());
            return "redirect:/ventes/livraisons/nouvelle?commandeId=" + commandeId;
        }
    }

    /**
     * Marquer une livraison comme prête
     */
    @PostMapping("/{id}/prete")
    @PreAuthorize("hasAnyRole('MAGASINIER', 'RESP_LOGISTIQUE', 'ADMIN')")
    public String marquerPrete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            livraisonService.changerStatut(id, "PRETE");
            redirectAttributes.addFlashAttribute("success", "Livraison prête pour expédition");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur: " + e.getMessage());
        }
        return "redirect:/ventes/livraisons/" + id;
    }

    /**
     * Démarrer la livraison
     */
    @PostMapping("/{id}/demarrer")
    public String demarrerLivraison(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            livraisonService.changerStatut(id, "EN_COURS");
            redirectAttributes.addFlashAttribute("success", "Livraison en cours");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur: " + e.getMessage());
        }
        return "redirect:/ventes/livraisons/" + id;
    }

    /**
     * Valider la livraison (sortie de stock)
     */
    @PostMapping("/{id}/valider")
    @PreAuthorize("hasAnyRole('MAGASINIER', 'RESP_LOGISTIQUE', 'ADMIN')")
    public String validerLivraison(@PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails,
            RedirectAttributes redirectAttributes) {
        try {
            Livraison livraison = livraisonService.findById(id)
                    .orElseThrow(() -> new RuntimeException("Livraison non trouvée"));

            Utilisateur utilisateur = utilisateurService.findByUsername(userDetails.getUsername())
                    .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

            List<LigneLivraison> lignes = ligneLivraisonService.findByLivraisonId(id);

            // Déterminer le dépôt de sortie
            Long depotId = livraison.getDepot() != null 
                    ? livraison.getDepot().getIdDepot() 
                    : depotService.findAll().stream().findFirst()
                            .map(Depot::getIdDepot)
                            .orElseThrow(() -> new RuntimeException("Aucun dépôt configuré"));

            // Effectuer la sortie de stock pour chaque ligne
            for (LigneLivraison ligne : lignes) {
                // 1. Créer le DTO de sortie de stock
                SortieStockDTO sortieDTO = SortieStockDTO.builder()
                        .articleId(ligne.getArticle().getIdArticle())
                        .depotId(depotId)
                        .quantite(ligne.getQuantite())
                        .typeMouvement(TypeMouvement.LIVRAISON_CLIENT)
                        .referenceDocument(livraison.getNumeroLivraison())
                        .origineId(livraison.getIdLivraison())
                        .origine("LIVRAISON")
                        .commentaire("Livraison client - " + livraison.getNumeroLivraison())
                        .build();

                // 2. Effectuer la vraie sortie de stock (mouvement + mise à jour quantité)
                gestionStockService.enregistrerSortie(sortieDTO, utilisateur);

                // 3. Consommer la réservation
                if (livraison.getCommande() != null) {
                    reservationStockService.consommerReservation(
                            livraison.getCommande().getIdCommandeClient(),
                            ligne.getArticle().getIdArticle(),
                            ligne.getQuantite());
                }

                // 4. Mettre à jour la quantité livrée sur la ligne de commande
                LigneCommandeClient ligneCommande = ligne.getLigneCommande();
                if (ligneCommande != null) {
                    BigDecimal qteDejaLivree = ligneCommande.getQuantiteLivree() != null
                            ? ligneCommande.getQuantiteLivree()
                            : BigDecimal.ZERO;
                    ligneCommande.setQuantiteLivree(qteDejaLivree.add(ligne.getQuantite()));
                    ligneCommandeClientService.save(ligneCommande);
                }
            }

            // Mettre à jour le statut de la livraison
            livraison.setDateLivraison(LocalDate.now());
            livraison.setStatut("LIVREE");
            livraisonService.save(livraison);

            // Vérifier si la commande est complètement livrée
            if (livraison.getCommande() != null) {
                commandeClientService.verifierLivraisonComplete(livraison.getCommande().getIdCommandeClient());
            }

            redirectAttributes.addFlashAttribute("success", "Livraison validée - Stock mis à jour");

        } catch (Exception e) {
            log.error("Erreur lors de la validation de livraison", e);
            redirectAttributes.addFlashAttribute("error", "Erreur: " + e.getMessage());
        }
        return "redirect:/ventes/livraisons/" + id;
    }

    /**
     * Annuler une livraison
     */
    @PostMapping("/{id}/annuler")
    @PreAuthorize("hasAnyRole('RESP_LOGISTIQUE', 'ADMIN')")
    public String annuler(@PathVariable Long id,
            @RequestParam(required = false) String motif,
            RedirectAttributes redirectAttributes) {
        try {
            livraisonService.annuler(id, motif);
            redirectAttributes.addFlashAttribute("success", "Livraison annulée");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur: " + e.getMessage());
        }
        return "redirect:/ventes/livraisons/" + id;
    }

    /**
     * Générer le bon de livraison PDF
     */
    @GetMapping("/{id}/bon-livraison")
    public String genererBonLivraison(@PathVariable Long id, Model model) {
        return livraisonService.findById(id)
                .map(livraison -> {
                    model.addAttribute("livraison", livraison);
                    model.addAttribute("lignes", ligneLivraisonService.findByLivraisonId(id));
                    model.addAttribute("client", livraison.getClient());
                    return "ventes/livraisons/bon-livraison";
                })
                .orElse("redirect:/ventes/livraisons");
    }

    /**
     * Page de signature livraison
     */
    @GetMapping("/{id}/signature")
    public String pageSignature(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        return livraisonService.findById(id)
                .map(livraison -> {
                    model.addAttribute("livraison", livraison);
                    model.addAttribute("lignes", ligneLivraisonService.findByLivraisonId(id));
                    model.addAttribute("pageTitle", "Signature Livraison");
                    return "ventes/livraisons/signature";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("error", "Livraison non trouvée");
                    return "redirect:/ventes/livraisons";
                });
    }

    /**
     * Enregistrer la signature
     */
    @PostMapping("/{id}/signer")
    public String signer(@PathVariable Long id,
            @RequestParam String nomRecepteur,
            @RequestParam(required = false) String signatureBase64,
            @RequestParam(required = false) String observations,
            RedirectAttributes redirectAttributes) {
        try {
            livraisonService.enregistrerSignature(id, nomRecepteur, signatureBase64, observations);
            redirectAttributes.addFlashAttribute("success", "Livraison signée avec succès");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur: " + e.getMessage());
        }
        return "redirect:/ventes/livraisons/" + id;
    }
}
