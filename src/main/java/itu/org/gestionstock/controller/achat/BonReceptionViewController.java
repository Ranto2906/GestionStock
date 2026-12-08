package itu.org.gestionstock.controller.achat;

import itu.org.gestionstock.dto.stock.EntreeStockDTO;
import itu.org.gestionstock.model.achat.BonCommande;
import itu.org.gestionstock.model.achat.LigneBonCommande;
import itu.org.gestionstock.model.achat.Reception;
import itu.org.gestionstock.model.article.Article;
import itu.org.gestionstock.model.auth.Utilisateur;
import itu.org.gestionstock.model.finance.FactureFournisseur;
import itu.org.gestionstock.model.stock.Depot;
import itu.org.gestionstock.model.stock.Emplacement;
import itu.org.gestionstock.model.stock.enums.TypeMouvement;
import itu.org.gestionstock.repository.achat.ReceptionRepository;
import itu.org.gestionstock.repository.achat.BonCommandeRepository;
import itu.org.gestionstock.repository.achat.LigneBonCommandeRepository;
import itu.org.gestionstock.repository.auth.UtilisateurRepository;
import itu.org.gestionstock.repository.finance.FactureFournisseurRepository;
import itu.org.gestionstock.repository.stock.DepotRepository;
import itu.org.gestionstock.repository.stock.EmplacementRepository;
import itu.org.gestionstock.service.auth.AccessFilterService;
import itu.org.gestionstock.service.stock.GestionStockService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.access.prepost.PreAuthorize;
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
 * Contrôleur MVC pour les Bons de Réception
 * Gère les vues Thymeleaf
 */
@Controller
@RequestMapping("/bons-reception")
@RequiredArgsConstructor
public class BonReceptionViewController {

    private final ReceptionRepository receptionRepository;
    private final BonCommandeRepository bonCommandeRepository;
    private final LigneBonCommandeRepository ligneBonCommandeRepository;
    private final DepotRepository depotRepository;
    private final EmplacementRepository emplacementRepository;
    private final FactureFournisseurRepository factureFournisseurRepository;
    private final GestionStockService gestionStockService;
    private final UtilisateurRepository utilisateurRepository;
    private final AccessFilterService accessFilterService;

    /**
     * Liste des bons de réception avec filtres
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('MAGASINIER', 'RESP_ACHAT', 'DIRECTEUR_FINANCIER', 'DIRECTEUR_GENERAL', 'ADMIN')")
    public String list(
            @RequestParam(required = false) String statut,
            @RequestParam(required = false) Long bonCommandeId,
            @RequestParam(required = false) LocalDate dateDebut,
            @RequestParam(required = false) LocalDate dateFin,
            Model model) {

        List<Reception> receptions = receptionRepository.findAll();

        // Filtrer par dépôt accessible si pas admin
        if (!accessFilterService.hasGlobalAccess()) {
            List<Long> depotIdsAccessibles = accessFilterService.getDepotIdsAccessibles();
            receptions = receptions.stream()
                    .filter(r -> r.getDepot() != null && depotIdsAccessibles.contains(r.getDepot().getIdDepot()))
                    .collect(Collectors.toList());
        }

        // Appliquer les filtres
        if (statut != null && !statut.isEmpty()) {
            receptions = receptions.stream()
                    .filter(r -> statut.equals(r.getStatut()))
                    .collect(Collectors.toList());
        }
        if (bonCommandeId != null) {
            receptions = receptions.stream()
                    .filter(r -> r.getBonCommande() != null &&
                            r.getBonCommande().getIdBonCommande().equals(bonCommandeId))
                    .collect(Collectors.toList());
        }
        if (dateDebut != null) {
            receptions = receptions.stream()
                    .filter(r -> r.getDateReception() != null &&
                            !r.getDateReception().isBefore(dateDebut))
                    .collect(Collectors.toList());
        }
        if (dateFin != null) {
            receptions = receptions.stream()
                    .filter(r -> r.getDateReception() != null &&
                            !r.getDateReception().isAfter(dateFin))
                    .collect(Collectors.toList());
        }

        // Statistiques
        Map<String, Object> stats = new HashMap<>();
        List<Reception> allReceptions = receptionRepository.findAll();
        stats.put("total", allReceptions.size());
        stats.put("enAttente", allReceptions.stream()
                .filter(r -> "EN_ATTENTE".equals(r.getStatut())).count());
        stats.put("valides", allReceptions.stream()
                .filter(r -> "VALIDEE".equals(r.getStatut())).count());
        stats.put("avecEcarts", allReceptions.stream()
                .filter(r -> "PARTIELLE".equals(r.getStatut()) || "ECART".equals(r.getStatut())).count());
        stats.put("aujourdhui", allReceptions.stream()
                .filter(r -> r.getDateReception() != null && r.getDateReception().equals(LocalDate.now())).count());

        model.addAttribute("receptions", receptions);
        model.addAttribute("stats", stats);
        model.addAttribute("bonsCommande", bonCommandeRepository.findAll());

        return "bons-reception/list";
    }

    /**
     * Formulaire de création d'un bon de réception
     */
    @GetMapping("/nouveau")
    @PreAuthorize("hasAnyRole('MAGASINIER', 'RESP_ACHAT', 'ADMIN')")
    public String nouveau(@RequestParam(required = false) Long bcId, Model model) {

        // Charger les BC signés ou en livraison
        List<BonCommande> bcsDisponibles = bonCommandeRepository.findAll().stream()
                .filter(bc -> "SIGNE".equals(bc.getStatut()) ||
                        "ENVOYE".equals(bc.getStatut()) ||
                        "EN_LIVRAISON".equals(bc.getStatut()))
                .collect(Collectors.toList());

        model.addAttribute("bonsCommandeDisponibles", bcsDisponibles);
        model.addAttribute("depots", accessFilterService.getDepotsAccessibles());
        model.addAttribute("selectedBcId", bcId);

        // Si un BC est sélectionné, le charger
        if (bcId != null) {
            bonCommandeRepository.findById(bcId).ifPresent(bc -> {
                model.addAttribute("bonCommande", bc);
            });
        }

        return "bons-reception/nouveau";
    }

    /**
     * Enregistrer un bon de réception
     */
    @PostMapping("/save")
    @PreAuthorize("hasAnyRole('MAGASINIER', 'RESP_ACHAT', 'ADMIN')")
    public String save(@RequestParam Long bonCommandeId,
            @RequestParam Long depotId,
            @RequestParam(required = false) String transporteur,
            @RequestParam(required = false) String numeroColis,
            @RequestParam(required = false) String commentaire,
            RedirectAttributes redirectAttributes) {

        try {
            BonCommande bc = bonCommandeRepository.findById(bonCommandeId)
                    .orElseThrow(() -> new RuntimeException("BC non trouvé"));

            Depot depot = depotRepository.findById(depotId)
                    .orElseThrow(() -> new RuntimeException("Dépôt non trouvé"));

            // Générer numéro de réception
            String numeroReception = genererNumeroReception();

            Reception reception = Reception.builder()
                    .numeroReception(numeroReception)
                    .bonCommande(bc)
                    .fournisseur(bc.getFournisseur())
                    .depot(depot)
                    .dateReception(LocalDate.now())
                    .transporteur(transporteur)
                    .numeroColis(numeroColis)
                    .commentaire(commentaire)
                    .statut("EN_ATTENTE")
                    .createdAt(LocalDateTime.now())
                    .build();

            Reception saved = receptionRepository.save(reception);

            // Mettre à jour le statut du BC
            bc.setStatut("EN_LIVRAISON");
            bonCommandeRepository.save(bc);

            redirectAttributes.addFlashAttribute("success",
                    "Bon de réception " + numeroReception + " créé avec succès");
            return "redirect:/bons-reception/" + saved.getIdReception();

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur: " + e.getMessage());
            return "redirect:/bons-reception/nouveau?bcId=" + bonCommandeId;
        }
    }

    /**
     * Détail d'un bon de réception
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('MAGASINIER', 'RESP_ACHAT', 'DIRECTEUR_FINANCIER', 'DIRECTEUR_GENERAL', 'ADMIN')")
    public String detail(@PathVariable Long id, Model model) {
        Reception reception = receptionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Bon de réception non trouvé"));

        // Vérifier si une facture existe déjà pour cette réception
        List<FactureFournisseur> factures = factureFournisseurRepository.findByReception(reception);
        FactureFournisseur factureExistante = factures.isEmpty() ? null : factures.get(0);

        model.addAttribute("reception", reception);
        model.addAttribute("factureExistante", factureExistante);
        return "bons-reception/detail";
    }

    /**
     * Valider un bon de réception
     */
    @PostMapping("/{id}/valider")
    @PreAuthorize("hasAnyRole('MAGASINIER', 'RESP_ACHAT', 'ADMIN')")
    public String valider(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            Reception reception = receptionRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Bon de réception non trouvé"));

            reception.setStatut("VALIDEE");
            reception = receptionRepository.save(reception);

            // Créer les mouvements de stock et mettre à jour le stock
            creerMouvementsStockReception(reception);

            // Mettre à jour le BC si toutes les réceptions sont validées
            BonCommande bc = reception.getBonCommande();
            if (bc != null) {
                bc.setStatut("LIVRE");
                bonCommandeRepository.save(bc);
            }

            redirectAttributes.addFlashAttribute("success",
                    "Bon de réception validé avec succès. Stock mis à jour.");
            return "redirect:/bons-reception/" + id;
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error",
                    "Erreur lors de la validation: " + e.getMessage());
            return "redirect:/bons-reception/" + id;
        }
    }

    /**
     * Crée les mouvements de stock VALORISÉS lors de la validation d'une réception
     * Utilise GestionStockService pour intégrer la valorisation CMUP/FIFO
     */
    private void creerMouvementsStockReception(Reception reception) {
        BonCommande bc = reception.getBonCommande();
        if (bc == null) {
            throw new RuntimeException("Impossible de créer les mouvements de stock sans BC associé");
        }

        // Récupérer les lignes du BC
        List<LigneBonCommande> lignesBC = ligneBonCommandeRepository
                .findByBonCommandeIdBonCommande(bc.getIdBonCommande());

        if (lignesBC.isEmpty()) {
            throw new RuntimeException("Le bon de commande n'a pas de lignes d'articles");
        }

        // Trouver un emplacement par défaut dans le dépôt de réception
        List<Emplacement> emplacements = emplacementRepository.findByDepotIdDepot(reception.getDepot().getIdDepot());
        Emplacement emplacementDefaut = emplacements.isEmpty() ? null : emplacements.get(0);

        if (emplacementDefaut == null) {
            throw new RuntimeException("Aucun emplacement disponible dans le dépôt de réception");
        }

        // Récupérer l'utilisateur connecté
        Utilisateur utilisateur = getUtilisateurConnecte();

        // Pour chaque ligne du BC, créer un mouvement de stock valorisé
        for (LigneBonCommande ligneBC : lignesBC) {
            // Récupérer l'article via la ligne DA
            Article article = ligneBC.getLigneDa().getArticle();
            BigDecimal quantiteRecue = ligneBC.getQuantiteCommandee(); // On suppose réception totale
            BigDecimal prixUnitaire = ligneBC.getPrixUnitaire();

            // Créer le DTO d'entrée pour GestionStockService
            EntreeStockDTO entreeDTO = EntreeStockDTO.builder()
                    .articleId(article.getIdArticle())
                    .depotId(reception.getDepot().getIdDepot())
                    .emplacementId(emplacementDefaut.getIdEmplacement())
                    .quantite(quantiteRecue)
                    .coutUnitaire(prixUnitaire)
                    .numeroLot("LOT-" + reception.getNumeroReception())
                    .datePeremption(null) // À récupérer de la ligne si disponible
                    .typeMouvement(TypeMouvement.RECEPTION_FOURNISSEUR)
                    .referenceDocument(reception.getNumeroReception())
                    .origineId(reception.getIdReception())
                    .origine("RECEPTION")
                    .commentaire("Réception " + reception.getNumeroReception() +
                            " - BC: " + bc.getNumeroBc() +
                            " - Fournisseur: "
                            + (bc.getFournisseur() != null ? bc.getFournisseur().getRaisonSociale() : "-"))
                    .build();

            // Enregistrer l'entrée avec valorisation (CMUP/FIFO)
            gestionStockService.enregistrerEntree(entreeDTO, utilisateur);

            // Mettre à jour la quantité reçue sur la ligne BC
            BigDecimal qteRecueActuelle = ligneBC.getQuantiteRecue() != null ? ligneBC.getQuantiteRecue()
                    : BigDecimal.ZERO;
            ligneBC.setQuantiteRecue(qteRecueActuelle.add(quantiteRecue));
            ligneBonCommandeRepository.save(ligneBC);
        }
    }

    /**
     * Récupère l'utilisateur connecté
     */
    private Utilisateur getUtilisateurConnecte() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return utilisateurRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé: " + username));
    }

    private String genererNumeroReception() {
        String prefix = "BR-" + LocalDate.now().getYear() + "-";
        long count = receptionRepository.count() + 1;
        return prefix + String.format("%05d", count);
    }
}
