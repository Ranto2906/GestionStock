package itu.org.gestionstock.controller.vente;

import itu.org.gestionstock.dto.vente.ArticleVenteDTO;
import itu.org.gestionstock.dto.vente.DevisValidationDTO;
import itu.org.gestionstock.model.article.Article;
import itu.org.gestionstock.model.auth.Utilisateur;
import itu.org.gestionstock.model.client.Client;
import itu.org.gestionstock.model.vente.DevisClient;
import itu.org.gestionstock.model.vente.LigneDevisClient;
import itu.org.gestionstock.service.article.ArticleService;
import itu.org.gestionstock.service.auth.UtilisateurService;
import itu.org.gestionstock.service.client.ClientService;
import itu.org.gestionstock.service.vente.ArticleVenteService;
import itu.org.gestionstock.service.vente.DevisClientService;
import itu.org.gestionstock.service.vente.LigneDevisClientService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Contrôleur pour la gestion des devis clients.
 * Conforme au CDC Module Vente - Section 4.2
 * 
 * Fonctionnalités :
 * - CRUD des devis
 * - Workflow de statuts (BROUILLON → ENVOYE → ACCEPTE/REFUSE → CONVERTI)
 * - Contrôle des remises selon le rôle
 * - Vérification du stock avec alertes
 * - Conversion en commande
 */
@Controller
@RequestMapping("/ventes/devis")
@RequiredArgsConstructor
@Slf4j
@PreAuthorize("hasAnyRole('COMMERCIAL', 'RESP_COMMERCIAL', 'DIRECTEUR_VENTES', 'ADMIN')")
public class DevisClientController {

    private final DevisClientService devisClientService;
    private final LigneDevisClientService ligneDevisClientService;
    private final ClientService clientService;
    private final ArticleService articleService;
    private final ArticleVenteService articleVenteService;
    private final UtilisateurService utilisateurService;

    /**
     * Liste des devis avec filtres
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

        Page<DevisClient> devis;
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by("dateDevis").descending());

        if (statut != null && !statut.isEmpty()) {
            devis = devisClientService.findByStatut(statut, pageRequest);
        } else if (clientId != null) {
            devis = devisClientService.findByClientId(clientId, pageRequest);
        } else {
            devis = devisClientService.findAll(pageRequest);
        }

        model.addAttribute("devisList", devis);
        model.addAttribute("clients", clientService.findAllActifs());
        model.addAttribute("statuts", List.of("BROUILLON", "ENVOYE", "ACCEPTE", "REFUSE", "EXPIRE", "CONVERTI"));
        model.addAttribute("statut", statut);
        model.addAttribute("clientId", clientId);
        model.addAttribute("pageTitle", "Devis Clients");
        model.addAttribute("currentPage", "devis-clients");

        return "ventes/devis/list";
    }

    /**
     * Formulaire de création d'un devis
     */
    @GetMapping("/nouveau")
    public String showCreateForm(@RequestParam(required = false) Long clientId, Model model) {
        DevisClient devis = new DevisClient();
        devis.setDateDevis(LocalDate.now());
        devis.setDateValidite(LocalDate.now().plusDays(30));
        devis.setTauxRemise(BigDecimal.ZERO);

        if (clientId != null) {
            clientService.findById(clientId).ifPresent(devis::setClient);
        }

        // Utiliser le service ArticleVente pour avoir les prix valorisés
        List<ArticleVenteDTO> articlesVente = articleVenteService.findAllArticlesDisponibles();

        model.addAttribute("devis", devis);
        model.addAttribute("clients", clientService.findAllActifs());
        model.addAttribute("articles", articlesVente);
        model.addAttribute("pageTitle", "Nouveau Devis");
        model.addAttribute("currentPage", "devis-clients");
        model.addAttribute("isEdit", false);

        return "ventes/devis/form";
    }

    /**
     * Modifier un devis existant
     */
    @GetMapping("/{id}/modifier")
    public String showEditForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        return devisClientService.findById(id)
                .map(devis -> {
                    if (!"BROUILLON".equals(devis.getStatut())) {
                        redirectAttributes.addFlashAttribute("error",
                                "Seuls les devis en brouillon peuvent être modifiés");
                        return "redirect:/ventes/devis/" + id;
                    }
                    // Utiliser le service ArticleVente pour avoir les prix valorisés
                    List<ArticleVenteDTO> articlesVente = articleVenteService.findAllArticlesDisponibles();

                    model.addAttribute("devis", devis);
                    model.addAttribute("lignes", ligneDevisClientService.findByDevisId(id));
                    model.addAttribute("clients", clientService.findAllActifs());
                    model.addAttribute("articles", articlesVente);
                    model.addAttribute("pageTitle", "Modifier Devis - " + devis.getNumeroDevis());
                    model.addAttribute("currentPage", "devis-clients");
                    model.addAttribute("isEdit", true);
                    return "ventes/devis/form";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("error", "Devis non trouvé");
                    return "redirect:/ventes/devis";
                });
    }

    /**
     * Détails d'un devis
     */
    @GetMapping("/{id}")
    public String details(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        return devisClientService.findById(id)
                .map(devis -> {
                    model.addAttribute("devis", devis);
                    model.addAttribute("lignes", ligneDevisClientService.findByDevisId(id));
                    model.addAttribute("pageTitle", "Devis - " + devis.getNumeroDevis());
                    model.addAttribute("currentPage", "devis-clients");
                    return "ventes/devis/details";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("error", "Devis non trouvé");
                    return "redirect:/ventes/devis";
                });
    }

    /**
     * Enregistrer un devis avec validation des règles métier
     * 
     * Contrôles effectués :
     * - Validation du client
     * - Contrôle des remises selon le rôle (CDC Section 5.1)
     * - Alertes stock (non bloquantes)
     * - Calcul automatique des montants
     */
    @PostMapping("/enregistrer")
    public String save(@ModelAttribute DevisClient devis,
            @RequestParam Long clientId,
            @RequestParam(required = false) List<Long> articleIds,
            @RequestParam(required = false) List<BigDecimal> quantites,
            @RequestParam(required = false) List<BigDecimal> prixUnitaires,
            @RequestParam(required = false) List<BigDecimal> remisesLigne,
            @AuthenticationPrincipal UserDetails userDetails,
            RedirectAttributes redirectAttributes) {

        try {
            // 1. Récupérer l'utilisateur connecté
            Utilisateur utilisateur = utilisateurService.findByUsername(userDetails.getUsername())
                    .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

            // 2. Associer le client
            Client client = clientService.findById(clientId)
                    .orElseThrow(() -> new RuntimeException("Client non trouvé"));
            devis.setClient(client);

            // 3. Vérification: si modification, s'assurer que le devis est modifiable
            boolean isNouveau = devis.getIdDevisClient() == null;
            if (!isNouveau) {
                DevisClient existant = devisClientService.findById(devis.getIdDevisClient())
                        .orElseThrow(() -> new RuntimeException("Devis non trouvé"));
                if (!existant.isModifiable()) {
                    redirectAttributes.addFlashAttribute("error", 
                            "Seuls les devis en brouillon peuvent être modifiés");
                    return "redirect:/ventes/devis/" + devis.getIdDevisClient();
                }
            }

            // 4. Générer le numéro si nouveau devis
            if (isNouveau) {
                devis.setNumeroDevis(devisClientService.generateNumero());
                devis.setStatut("BROUILLON");
                devis.setCreatedBy(utilisateur);
            }
            devis.setUpdatedBy(utilisateur);

            // 5. Construire les lignes
            List<LigneDevisClient> lignes = new ArrayList<>();
            BigDecimal montantHt = BigDecimal.ZERO;
            BigDecimal montantTva = BigDecimal.ZERO;
            BigDecimal remiseLigneMax = BigDecimal.ZERO;

            if (articleIds != null && !articleIds.isEmpty()) {
                for (int i = 0; i < articleIds.size(); i++) {
                    if (articleIds.get(i) == null) continue;
                    
                    Article article = articleService.findById(articleIds.get(i))
                            .orElseThrow(() -> new RuntimeException("Article non trouvé"));

                    LigneDevisClient ligne = new LigneDevisClient();
                    ligne.setArticle(article);
                    ligne.setQuantite(quantites.get(i) != null ? quantites.get(i) : BigDecimal.ONE);
                    ligne.setPrixUnitaire(prixUnitaires.get(i) != null ? prixUnitaires.get(i) : BigDecimal.ZERO);
                    ligne.setRemiseLigne(
                            remisesLigne != null && i < remisesLigne.size() && remisesLigne.get(i) != null 
                                    ? remisesLigne.get(i) : BigDecimal.ZERO);
                    // Utiliser le taux TVA de l'article (dynamique) ou 20% par défaut
                    ligne.setTauxTva(article.getTauxTva() != null ? article.getTauxTva() : new BigDecimal("20"));

                    // Tracker la remise ligne max
                    if (ligne.getRemiseLigne().compareTo(remiseLigneMax) > 0) {
                        remiseLigneMax = ligne.getRemiseLigne();
                    }

                    // Calculer montant ligne
                    BigDecimal montantLigne = ligne.getPrixUnitaire()
                            .multiply(ligne.getQuantite())
                            .multiply(BigDecimal.ONE.subtract(
                                    ligne.getRemiseLigne().divide(new BigDecimal("100"), 4, RoundingMode.HALF_UP)));

                    montantHt = montantHt.add(montantLigne);
                    montantTva = montantTva.add(montantLigne
                            .multiply(ligne.getTauxTva().divide(new BigDecimal("100"), 4, RoundingMode.HALF_UP)));

                    lignes.add(ligne);
                }
            }

            // 6. Contrôle des remises selon le rôle (CDC Section 5.1)
            String roleUtilisateur = getRoleUtilisateur(userDetails);
            boolean remiseExceptionnelle = false;
            
            // Plafonds par rôle
            BigDecimal plafondRemiseLigne = isResponsableOuPlus(roleUtilisateur) 
                    ? new BigDecimal("20") : new BigDecimal("10");
            BigDecimal plafondRemiseGlobale = isResponsableOuPlus(roleUtilisateur) 
                    ? new BigDecimal("15") : new BigDecimal("5");

            // Vérification dépassement
            if (remiseLigneMax.compareTo(plafondRemiseLigne) > 0) {
                remiseExceptionnelle = true;
                log.warn("Devis {}: Remise ligne {}% dépasse le plafond {}% pour le rôle {}", 
                        devis.getNumeroDevis(), remiseLigneMax, plafondRemiseLigne, roleUtilisateur);
            }
            if (devis.getTauxRemise() != null && devis.getTauxRemise().compareTo(plafondRemiseGlobale) > 0) {
                remiseExceptionnelle = true;
                log.warn("Devis {}: Remise globale {}% dépasse le plafond {}% pour le rôle {}", 
                        devis.getNumeroDevis(), devis.getTauxRemise(), plafondRemiseGlobale, roleUtilisateur);
            }

            devis.setRemiseExceptionnelle(remiseExceptionnelle);

            // 7. Appliquer la remise globale
            if (devis.getTauxRemise() != null && devis.getTauxRemise().compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal remise = montantHt
                        .multiply(devis.getTauxRemise().divide(new BigDecimal("100"), 4, RoundingMode.HALF_UP));
                montantHt = montantHt.subtract(remise);
                montantTva = montantHt.multiply(new BigDecimal("0.20"));
            }

            devis.setMontantHt(montantHt.setScale(2, RoundingMode.HALF_UP));
            devis.setMontantTva(montantTva.setScale(2, RoundingMode.HALF_UP));
            devis.setMontantTtc(montantHt.add(montantTva).setScale(2, RoundingMode.HALF_UP));

            // 8. Sauvegarder le devis
            DevisClient savedDevis = devisClientService.save(devis);

            // 9. Supprimer les anciennes lignes et sauvegarder les nouvelles
            if (!isNouveau) {
                ligneDevisClientService.deleteByDevisId(devis.getIdDevisClient());
            }
            for (LigneDevisClient ligne : lignes) {
                ligne.setDevisClient(savedDevis);
                ligneDevisClientService.save(ligne);
            }

            // 10. Valider et récupérer les alertes
            DevisValidationDTO validation = devisClientService.validerDevis(savedDevis, lignes, roleUtilisateur);
            
            // Construire le message de succès avec les alertes
            StringBuilder message = new StringBuilder("Devis enregistré avec succès");
            if (validation.hasAlertesStock()) {
                message.append(" - ⚠️ Attention: stock insuffisant pour certains articles");
                redirectAttributes.addFlashAttribute("warning", 
                        "Stock insuffisant pour " + validation.getAlertes().size() + " article(s)");
            }
            if (validation.isValidationRemiseRequise()) {
                message.append(" - ⚠️ Remise exceptionnelle nécessitant validation");
                redirectAttributes.addFlashAttribute("warning", 
                        "Remise exceptionnelle: validation par un responsable requise");
            }

            log.info("Devis {} {} par {} (montant TTC: {})", 
                    savedDevis.getNumeroDevis(), 
                    isNouveau ? "créé" : "modifié",
                    utilisateur.getUsername(),
                    savedDevis.getMontantTtc());

            redirectAttributes.addFlashAttribute("success", message.toString());
            return "redirect:/ventes/devis/" + savedDevis.getIdDevisClient();

        } catch (Exception e) {
            log.error("Erreur lors de l'enregistrement du devis", e);
            redirectAttributes.addFlashAttribute("error", "Erreur: " + e.getMessage());
            return "redirect:/ventes/devis/nouveau";
        }
    }

    /**
     * Extrait le rôle principal de l'utilisateur
     */
    private String getRoleUtilisateur(UserDetails userDetails) {
        return userDetails.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(a -> a.startsWith("ROLE_"))
                .map(a -> a.replace("ROLE_", ""))
                .findFirst()
                .orElse("COMMERCIAL");
    }

    /**
     * Vérifie si l'utilisateur a un rôle de responsable ou supérieur
     */
    private boolean isResponsableOuPlus(String role) {
        return role != null && (
                role.contains("RESP") || 
                role.contains("RESPONSABLE") || 
                role.contains("DIRECTEUR") || 
                role.contains("DAF") || 
                role.contains("ADMIN")
        );
    }

    /**
     * Envoyer un devis au client
     */
    @PostMapping("/{id}/envoyer")
    public String envoyer(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            devisClientService.changerStatut(id, "ENVOYE");
            redirectAttributes.addFlashAttribute("success", "Devis envoyé au client");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur: " + e.getMessage());
        }
        return "redirect:/ventes/devis/" + id;
    }

    /**
     * Marquer un devis comme accepté
     */
    @PostMapping("/{id}/accepter")
    public String accepter(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            devisClientService.changerStatut(id, "ACCEPTE");
            redirectAttributes.addFlashAttribute("success", "Devis marqué comme accepté");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur: " + e.getMessage());
        }
        return "redirect:/ventes/devis/" + id;
    }

    /**
     * Marquer un devis comme refusé
     */
    @PostMapping("/{id}/refuser")
    public String refuser(@PathVariable Long id, @RequestParam(required = false) String motif,
            RedirectAttributes redirectAttributes) {
        try {
            devisClientService.changerStatut(id, "REFUSE");
            redirectAttributes.addFlashAttribute("success", "Devis marqué comme refusé");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur: " + e.getMessage());
        }
        return "redirect:/ventes/devis/" + id;
    }

    /**
     * Convertir un devis en commande
     */
    @PostMapping("/{id}/convertir-commande")
    public String convertirEnCommande(@PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails,
            RedirectAttributes redirectAttributes) {
        try {
            Utilisateur commercial = utilisateurService.findByUsername(userDetails.getUsername())
                    .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

            Long commandeId = devisClientService.convertirEnCommande(id, commercial);
            redirectAttributes.addFlashAttribute("success", "Devis converti en commande avec succès");
            return "redirect:/ventes/commandes/" + commandeId;
        } catch (Exception e) {
            log.error("Erreur lors de la conversion du devis", e);
            redirectAttributes.addFlashAttribute("error", "Erreur: " + e.getMessage());
            return "redirect:/ventes/devis/" + id;
        }
    }

    /**
     * Dupliquer un devis
     */
    @PostMapping("/{id}/dupliquer")
    public String dupliquer(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            Long nouveauDevisId = devisClientService.dupliquer(id);
            redirectAttributes.addFlashAttribute("success", "Devis dupliqué avec succès");
            return "redirect:/ventes/devis/" + nouveauDevisId;
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur: " + e.getMessage());
            return "redirect:/ventes/devis/" + id;
        }
    }

    /**
     * Supprimer un devis
     */
    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            devisClientService.deleteById(id);
            redirectAttributes.addFlashAttribute("success", "Devis supprimé avec succès");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Impossible de supprimer: " + e.getMessage());
        }
        return "redirect:/ventes/devis";
    }

    /**
     * Impression PDF du devis
     */
    @GetMapping("/{id}/pdf")
    public String genererPdf(@PathVariable Long id, Model model) {
        return devisClientService.findById(id)
                .map(devis -> {
                    model.addAttribute("devis", devis);
                    model.addAttribute("lignes", ligneDevisClientService.findByDevisId(id));
                    return "ventes/devis/pdf";
                })
                .orElse("redirect:/ventes/devis");
    }
}
