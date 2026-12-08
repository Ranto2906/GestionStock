package itu.org.gestionstock.controller.vente;

import itu.org.gestionstock.dto.vente.ArticleVenteDTO;
import itu.org.gestionstock.model.article.Article;
import itu.org.gestionstock.model.auth.Utilisateur;
import itu.org.gestionstock.model.client.Client;
import itu.org.gestionstock.model.vente.CommandeClient;
import itu.org.gestionstock.model.vente.LigneCommandeClient;
import itu.org.gestionstock.service.article.ArticleService;
import itu.org.gestionstock.service.auth.UtilisateurService;
import itu.org.gestionstock.service.client.ClientService;
import itu.org.gestionstock.service.vente.ArticleVenteService;
import itu.org.gestionstock.service.vente.CommandeClientService;
import itu.org.gestionstock.service.vente.LigneCommandeClientService;
import itu.org.gestionstock.service.stock.ReservationStockService;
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
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/ventes/commandes")
@RequiredArgsConstructor
@Slf4j
@PreAuthorize("hasAnyRole('COMMERCIAL', 'RESP_COMMERCIAL', 'DIRECTEUR_VENTES', 'ADMIN')")
public class CommandeClientController {

    private final CommandeClientService commandeClientService;
    private final LigneCommandeClientService ligneCommandeClientService;
    private final ClientService clientService;
    private final ArticleService articleService;
    private final ArticleVenteService articleVenteService;
    private final UtilisateurService utilisateurService;
    private final ReservationStockService reservationStockService;

    // Plafonds de remise par rôle
    private static final Map<String, BigDecimal> PLAFONDS_REMISE = Map.of(
            "COMMERCIAL", new BigDecimal("10"),
            "RESP_COMMERCIAL", new BigDecimal("20"),
            "DIRECTEUR_VENTES", new BigDecimal("30"));

    /**
     * Liste des commandes avec filtres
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

        PageRequest pageRequest = PageRequest.of(page, size, Sort.by("dateCommande").descending());
        Page<CommandeClient> commandes;

        if (statut != null && !statut.isEmpty()) {
            commandes = commandeClientService.findByStatut(statut, pageRequest);
        } else if (clientId != null) {
            commandes = commandeClientService.findByClientId(clientId, pageRequest);
        } else {
            commandes = commandeClientService.findAll(pageRequest);
        }

        model.addAttribute("commandes", commandes);
        model.addAttribute("clients", clientService.findAllActifs());
        model.addAttribute("statuts", List.of(
                "BROUILLON", "EN_ATTENTE_VALIDATION", "VALIDEE",
                "EN_PREPARATION", "EN_COURS_LIVRAISON", "LIVREE",
                "FACTUREE", "ANNULEE"));
        model.addAttribute("statut", statut);
        model.addAttribute("clientId", clientId);
        model.addAttribute("pageTitle", "Commandes Clients");
        model.addAttribute("currentPage", "commandes-clients");

        return "ventes/commandes/list";
    }

    /**
     * Tableau de bord des commandes
     */
    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        // Statistiques des commandes
        long enCours = commandeClientService.countByStatuts(List.of("VALIDEE", "EN_PREPARATION", "EN_COURS_LIVRAISON"));
        long livrees = commandeClientService.countByStatut("LIVREE");
        long enRetard = commandeClientService.countEnRetard();
        BigDecimal tauxAnnulation = commandeClientService.calculerTauxAnnulation();

        model.addAttribute("commandesEnCours", enCours);
        model.addAttribute("commandesLivrees", livrees);
        model.addAttribute("commandesEnRetard", enRetard);
        model.addAttribute("tauxAnnulation", tauxAnnulation);
        model.addAttribute("pageTitle", "Tableau de bord Commandes");
        model.addAttribute("currentPage", "commandes-clients");

        return "ventes/commandes/dashboard";
    }

    /**
     * Formulaire de création d'une commande
     */
    @GetMapping("/nouvelle")
    public String showCreateForm(@RequestParam(required = false) Long clientId, Model model) {
        CommandeClient commande = new CommandeClient();
        commande.setDateCommande(LocalDate.now());
        commande.setDateLivraisonSouhaitee(LocalDate.now().plusDays(7));
        commande.setTauxRemise(BigDecimal.ZERO);

        if (clientId != null) {
            clientService.findById(clientId).ifPresent(commande::setClient);
        }

        // Utiliser le service ArticleVente pour avoir les prix valorisés
        List<ArticleVenteDTO> articlesVente = articleVenteService.findAllArticlesDisponibles();

        model.addAttribute("commande", commande);
        model.addAttribute("clients", clientService.findAllActifs());
        model.addAttribute("articles", articlesVente);
        model.addAttribute("pageTitle", "Nouvelle Commande");
        model.addAttribute("currentPage", "commandes-clients");
        model.addAttribute("isEdit", false);

        return "ventes/commandes/form";
    }

    /**
     * Détails d'une commande
     */
    @GetMapping("/{id}")
    public String details(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        return commandeClientService.findById(id)
                .map(commande -> {
                    model.addAttribute("commande", commande);
                    model.addAttribute("lignes", ligneCommandeClientService.findByCommandeId(id));
                    model.addAttribute("reservations", reservationStockService.findByCommandeId(id));
                    model.addAttribute("pageTitle", "Commande - " + commande.getNumeroCommande());
                    model.addAttribute("currentPage", "commandes-clients");
                    return "ventes/commandes/details";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("error", "Commande non trouvée");
                    return "redirect:/ventes/commandes";
                });
    }

    /**
     * Modifier une commande
     */
    @GetMapping("/{id}/modifier")
    public String showEditForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        return commandeClientService.findById(id)
                .map(commande -> {
                    if (!"BROUILLON".equals(commande.getStatut())) {
                        redirectAttributes.addFlashAttribute("error",
                                "Seules les commandes en brouillon peuvent être modifiées");
                        return "redirect:/ventes/commandes/" + id;
                    }
                    // Utiliser le service ArticleVente pour avoir les prix valorisés
                    List<ArticleVenteDTO> articlesVente = articleVenteService.findAllArticlesDisponibles();

                    model.addAttribute("commande", commande);
                    model.addAttribute("lignes", ligneCommandeClientService.findByCommandeId(id));
                    model.addAttribute("clients", clientService.findAllActifs());
                    model.addAttribute("articles", articlesVente);
                    model.addAttribute("pageTitle", "Modifier Commande - " + commande.getNumeroCommande());
                    model.addAttribute("currentPage", "commandes-clients");
                    model.addAttribute("isEdit", true);
                    return "ventes/commandes/form";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("error", "Commande non trouvée");
                    return "redirect:/ventes/commandes";
                });
    }

    /**
     * Enregistrer une commande
     */
    @PostMapping("/enregistrer")
    public String save(@ModelAttribute CommandeClient commande,
            @RequestParam Long clientId,
            @RequestParam(required = false) List<Long> articleIds,
            @RequestParam(required = false) List<BigDecimal> quantites,
            @RequestParam(required = false) List<BigDecimal> prixUnitaires,
            @RequestParam(required = false) List<BigDecimal> remisesLigne,
            @AuthenticationPrincipal UserDetails userDetails,
            RedirectAttributes redirectAttributes) {

        try {
            // Récupérer l'utilisateur
            Utilisateur commercial = utilisateurService.findByUsername(userDetails.getUsername())
                    .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

            // Vérifier le plafond de remise globale et lignes
            BigDecimal plafondRemise = getPlafondRemise(commercial);
            boolean remiseExceptionnelle = false;
            
            // Vérifier remise globale
            if (commande.getTauxRemise() != null && commande.getTauxRemise().compareTo(plafondRemise) > 0) {
                remiseExceptionnelle = true;
                log.info("Remise globale {}% dépasse plafond {}% pour {}",
                        commande.getTauxRemise(), plafondRemise, commercial.getUsername());
            }
            
            // Vérifier remises ligne
            if (remisesLigne != null) {
                BigDecimal maxRemiseLigne = remisesLigne.stream()
                        .filter(r -> r != null)
                        .max(BigDecimal::compareTo)
                        .orElse(BigDecimal.ZERO);
                if (maxRemiseLigne.compareTo(plafondRemise) > 0) {
                    remiseExceptionnelle = true;
                    log.info("Remise ligne max {}% dépasse plafond {}% pour {}",
                            maxRemiseLigne, plafondRemise, commercial.getUsername());
                }
            }
            
            // Statut selon dépassement
            if (remiseExceptionnelle) {
                commande.setStatut("EN_ATTENTE_VALIDATION");
            } else {
                commande.setStatut("BROUILLON");
            }

            // Associer le client
            Client client = clientService.findById(clientId)
                    .orElseThrow(() -> new RuntimeException("Client non trouvé"));
            commande.setClient(client);
            commande.setCommercial(commercial);

            // Générer le numéro si nouvelle commande
            if (commande.getIdCommandeClient() == null) {
                commande.setNumeroCommande(commandeClientService.generateNumero());
            }

            // Calculer les montants et sauvegarder les lignes
            BigDecimal montantHt = BigDecimal.ZERO;
            CommandeClient savedCommande = commandeClientService.save(commande);

            if (articleIds != null && !articleIds.isEmpty()) {
                // Supprimer les anciennes lignes si modification
                if (commande.getIdCommandeClient() != null) {
                    ligneCommandeClientService.deleteByCommandeId(commande.getIdCommandeClient());
                }

                for (int i = 0; i < articleIds.size(); i++) {
                    Article article = articleService.findById(articleIds.get(i))
                            .orElseThrow(() -> new RuntimeException("Article non trouvé"));

                    LigneCommandeClient ligne = new LigneCommandeClient();
                    ligne.setCommande(savedCommande);
                    ligne.setArticle(article);
                    ligne.setQuantiteCommandee(quantites.get(i));
                    ligne.setQuantiteLivree(BigDecimal.ZERO);
                    ligne.setPrixUnitaire(prixUnitaires.get(i));
                    ligne.setRemiseLigne(
                            remisesLigne != null && i < remisesLigne.size() ? remisesLigne.get(i) : BigDecimal.ZERO);
                    // Utiliser le taux TVA de l'article (dynamique) ou 20% par défaut
                    ligne.setTauxTva(article.getTauxTva() != null ? article.getTauxTva() : new BigDecimal("20"));

                    BigDecimal montantLigne = ligne.getPrixUnitaire()
                            .multiply(ligne.getQuantiteCommandee())
                            .multiply(BigDecimal.ONE.subtract(
                                    ligne.getRemiseLigne().divide(new BigDecimal("100"), 4, RoundingMode.HALF_UP)));

                    montantHt = montantHt.add(montantLigne);
                    ligneCommandeClientService.save(ligne);
                }
            }

            // Appliquer remise globale
            if (commande.getTauxRemise() != null && commande.getTauxRemise().compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal remise = montantHt
                        .multiply(commande.getTauxRemise().divide(new BigDecimal("100"), 4, RoundingMode.HALF_UP));
                montantHt = montantHt.subtract(remise);
            }

            BigDecimal montantTva = montantHt.multiply(new BigDecimal("0.20"));
            savedCommande.setMontantHt(montantHt);
            savedCommande.setMontantTva(montantTva);
            savedCommande.setMontantTtc(montantHt.add(montantTva));
            commandeClientService.save(savedCommande);

            redirectAttributes.addFlashAttribute("success", "Commande enregistrée avec succès");
            return "redirect:/ventes/commandes/" + savedCommande.getIdCommandeClient();

        } catch (Exception e) {
            log.error("Erreur lors de l'enregistrement de la commande", e);
            redirectAttributes.addFlashAttribute("error", "Erreur: " + e.getMessage());
            return "redirect:/ventes/commandes/nouvelle";
        }
    }

    /**
     * Valider une commande et réserver le stock
     * Vérifie: plafond crédit client, stock disponible, remises
     */
    @PostMapping("/{id}/valider")
    @PreAuthorize("hasAnyRole('RESP_COMMERCIAL', 'DIRECTEUR_VENTES', 'ADMIN')")
    public String valider(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            CommandeClient commande = commandeClientService.findById(id)
                    .orElseThrow(() -> new RuntimeException("Commande non trouvée"));

            Client client = commande.getClient();
            if (client == null) {
                throw new RuntimeException("Client non défini pour cette commande");
            }

            // 1. CONTRÔLE PLAFOND CRÉDIT (CDC Section 6.3.2)
            if (client.getPlafondCredit() != null && client.getPlafondCredit().compareTo(BigDecimal.ZERO) > 0) {
                Map<String, Object> statsClient = clientService.getStatistiquesClient(client.getIdClient());
                BigDecimal encours = (BigDecimal) statsClient.getOrDefault("encours", BigDecimal.ZERO);
                BigDecimal montantCommande = commande.getMontantTtc() != null ? commande.getMontantTtc() : BigDecimal.ZERO;
                BigDecimal nouvelEncours = encours.add(montantCommande);

                if (nouvelEncours.compareTo(client.getPlafondCredit()) > 0) {
                    throw new RuntimeException(
                            String.format("Dépassement plafond crédit client! Encours actuel: %s Ar + Commande: %s Ar = %s Ar > Plafond: %s Ar",
                                    encours.setScale(0, RoundingMode.HALF_UP),
                                    montantCommande.setScale(0, RoundingMode.HALF_UP),
                                    nouvelEncours.setScale(0, RoundingMode.HALF_UP),
                                    client.getPlafondCredit().setScale(0, RoundingMode.HALF_UP)));
                }
            }

            // 2. RÉSERVATION STOCK pour chaque ligne
            List<LigneCommandeClient> lignes = ligneCommandeClientService.findByCommandeId(id);
            for (LigneCommandeClient ligne : lignes) {
                // Vérifier disponibilité avant réservation
                BigDecimal stockDispo = reservationStockService.getStockDisponible(ligne.getArticle().getIdArticle());
                if (stockDispo.compareTo(ligne.getQuantiteCommandee()) < 0) {
                    throw new RuntimeException(
                            String.format("Stock insuffisant pour %s. Disponible: %s, Demandé: %s",
                                    ligne.getArticle().getDesignation(),
                                    stockDispo, ligne.getQuantiteCommandee()));
                }
                reservationStockService.reserver(commande, ligne.getArticle(), ligne.getQuantiteCommandee());
            }

            commandeClientService.changerStatut(id, "VALIDEE");
            redirectAttributes.addFlashAttribute("success", 
                    "Commande validée avec succès. Stock réservé pour " + lignes.size() + " article(s).");
        } catch (Exception e) {
            log.error("Erreur lors de la validation de la commande {}", id, e);
            redirectAttributes.addFlashAttribute("error", "Erreur: " + e.getMessage());
        }
        return "redirect:/ventes/commandes/" + id;
    }

    /**
     * Passer en préparation
     */
    @PostMapping("/{id}/preparer")
    public String passerEnPreparation(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            commandeClientService.changerStatut(id, "EN_PREPARATION");
            redirectAttributes.addFlashAttribute("success", "Commande passée en préparation");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur: " + e.getMessage());
        }
        return "redirect:/ventes/commandes/" + id;
    }

    /**
     * Annuler une commande
     */
    @PostMapping("/{id}/annuler")
    @PreAuthorize("hasAnyRole('RESP_COMMERCIAL', 'DIRECTEUR_VENTES', 'ADMIN')")
    public String annuler(@PathVariable Long id,
            @RequestParam(required = false) String motif,
            RedirectAttributes redirectAttributes) {
        try {
            // Libérer les réservations de stock
            reservationStockService.libererReservationsCommande(id);

            commandeClientService.annuler(id, motif);
            redirectAttributes.addFlashAttribute("success", "Commande annulée et stock libéré");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur: " + e.getMessage());
        }
        return "redirect:/ventes/commandes/" + id;
    }

    /**
     * Valider une remise exceptionnelle
     */
    @PostMapping("/{id}/valider-remise")
    @PreAuthorize("hasAnyRole('DIRECTEUR_VENTES', 'ADMIN')")
    public String validerRemise(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            commandeClientService.validerRemise(id);
            redirectAttributes.addFlashAttribute("success", "Remise validée");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur: " + e.getMessage());
        }
        return "redirect:/ventes/commandes/" + id;
    }

    /**
     * Créer une livraison à partir de la commande
     */
    @PostMapping("/{id}/creer-livraison")
    public String creerLivraison(@PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails,
            RedirectAttributes redirectAttributes) {
        try {
            Long livraisonId = commandeClientService.creerLivraison(id);
            redirectAttributes.addFlashAttribute("success", "Livraison créée");
            return "redirect:/ventes/livraisons/" + livraisonId;
        } catch (Exception e) {
            log.error("Erreur lors de la création de livraison", e);
            redirectAttributes.addFlashAttribute("error", "Erreur: " + e.getMessage());
            return "redirect:/ventes/commandes/" + id;
        }
    }

    /**
     * API: Vérifier stock disponible
     */
    @GetMapping("/api/check-stock/{articleId}")
    @ResponseBody
    public Map<String, Object> checkStock(@PathVariable Long articleId, @RequestParam BigDecimal quantite) {
        boolean disponible = reservationStockService.verifierDisponibilite(articleId, quantite);
        BigDecimal stockDisponible = reservationStockService.getStockDisponible(articleId);

        return Map.of(
                "disponible", disponible,
                "stockDisponible", stockDisponible,
                "quantiteDemandee", quantite);
    }

    /**
     * Obtenir le plafond de remise selon le rôle
     */
    private BigDecimal getPlafondRemise(Utilisateur utilisateur) {
        if (utilisateur.getUtilisateurRoles() == null) {
            return BigDecimal.ZERO;
        }
        return utilisateur.getUtilisateurRoles().stream()
                .map(ur -> {
                    String roleNom = ur.getRole() != null ? ur.getRole().getNom() : null;
                    return roleNom != null ? PLAFONDS_REMISE.getOrDefault(roleNom, BigDecimal.ZERO) : BigDecimal.ZERO;
                })
                .max(BigDecimal::compareTo)
                .orElse(BigDecimal.ZERO);
    }
}
