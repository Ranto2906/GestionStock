package itu.org.gestionstock.controller.achat;

import itu.org.gestionstock.dto.DemandeAchatFormDTO;
import itu.org.gestionstock.model.auth.Utilisateur;
import itu.org.gestionstock.model.achat.*;
import itu.org.gestionstock.model.article.Article;
import itu.org.gestionstock.repository.auth.UtilisateurRepository;
import itu.org.gestionstock.repository.achat.*;
import itu.org.gestionstock.repository.organisation.DepartementRepository;
import itu.org.gestionstock.repository.organisation.SiteRepository;
import itu.org.gestionstock.repository.stock.DepotRepository;
import itu.org.gestionstock.repository.article.ArticleRepository;
import itu.org.gestionstock.service.auth.AccessFilterService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Contrôleur MVC pour les Demandes d'Achat
 * Gère les vues Thymeleaf pour le CRUD des DA
 */
@Controller
@RequestMapping("/demandes-achat")
@RequiredArgsConstructor
public class DemandeAchatViewController {

    private final DemandeAchatRepository demandeAchatRepository;
    private final LigneDemandeAchatRepository ligneDARepository;
    private final DepartementRepository departementRepository;
    private final SiteRepository siteRepository;
    private final DepotRepository depotRepository;
    private final ArticleRepository articleRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final AccessFilterService accessFilterService;

    // Constantes pour les statuts
    private static final String STATUT_BROUILLON = "BROUILLON";
    private static final String STATUT_SOUMISE = "SOUMISE";
    private static final String STATUT_EN_APPROBATION = "EN_APPROBATION";
    private static final String STATUT_APPROUVEE = "APPROUVEE";
    private static final String STATUT_REJETEE = "REJETEE";
    private static final String STATUT_ANNULEE = "ANNULEE";

    /**
     * Liste des demandes d'achat avec filtres
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('ACHETEUR', 'RESP_ACHAT', 'DIRECTEUR_ACHATS', 'DIRECTEUR_FINANCIER', 'DIRECTEUR_GENERAL', 'ADMIN')")
    public String list(
            @RequestParam(required = false) String statut,
            @RequestParam(required = false) Long departementId,
            @RequestParam(required = false) LocalDate dateDebut,
            @RequestParam(required = false) LocalDate dateFin,
            @RequestParam(required = false) String priorite,
            Model model) {

        List<DemandeAchat> demandes = demandeAchatRepository.findAll();

        // Filtrer par site de l'utilisateur si pas admin/directeur
        if (!accessFilterService.hasGlobalAccess()) {
            var userSite = accessFilterService.getSiteUtilisateur();
            var userDept = accessFilterService.getDepartementUtilisateur();

            demandes = demandes.stream()
                    .filter(da -> {
                        // Accès au niveau site: voir toutes les DA du site
                        if (accessFilterService.hasSiteAccess() && userSite.isPresent()) {
                            return da.getSite() != null &&
                                    da.getSite().getIdSite().equals(userSite.get().getIdSite());
                        }
                        // Accès au niveau département: voir uniquement les DA de son département
                        if (userDept.isPresent()) {
                            return da.getDepartement() != null &&
                                    da.getDepartement().getIdDepartement().equals(userDept.get().getIdDepartement());
                        }
                        return false;
                    })
                    .collect(Collectors.toList());
        }

        // Appliquer les filtres
        if (statut != null && !statut.isEmpty()) {
            demandes = demandes.stream()
                    .filter(da -> statut.equals(da.getStatut()))
                    .collect(Collectors.toList());
        }
        if (priorite != null && !priorite.isEmpty()) {
            demandes = demandes.stream()
                    .filter(da -> priorite.equals(da.getPriorite()))
                    .collect(Collectors.toList());
        }
        if (departementId != null) {
            demandes = demandes.stream()
                    .filter(da -> da.getDepartement() != null &&
                            da.getDepartement().getIdDepartement().equals(departementId))
                    .collect(Collectors.toList());
        }
        if (dateDebut != null) {
            demandes = demandes.stream()
                    .filter(da -> da.getDateDemande() != null &&
                            !da.getDateDemande().isBefore(dateDebut))
                    .collect(Collectors.toList());
        }
        if (dateFin != null) {
            demandes = demandes.stream()
                    .filter(da -> da.getDateDemande() != null &&
                            !da.getDateDemande().isAfter(dateFin))
                    .collect(Collectors.toList());
        }

        // Calculer les statistiques
        Map<String, Object> stats = new HashMap<>();
        stats.put("enAttente", demandes.stream()
                .filter(da -> STATUT_SOUMISE.equals(da.getStatut()) || STATUT_EN_APPROBATION.equals(da.getStatut()))
                .count());
        stats.put("approuvees", demandes.stream()
                .filter(da -> STATUT_APPROUVEE.equals(da.getStatut())).count());
        stats.put("enCommande", demandes.stream()
                .filter(da -> "EN_COMMANDE".equals(da.getStatut())).count());
        stats.put("rejetees", demandes.stream()
                .filter(da -> STATUT_REJETEE.equals(da.getStatut())).count());

        model.addAttribute("demandes", demandes);
        model.addAttribute("stats", stats);
        model.addAttribute("departements", departementRepository.findAll());

        return "demandes-achat/list";
    }

    /**
     * Formulaire de création d'une DA
     */
    @GetMapping("/new")
    @PreAuthorize("hasAnyRole('ACHETEUR', 'RESP_ACHAT', 'DIRECTEUR_ACHATS', 'ADMIN')")
    public String newDA(Model model, @AuthenticationPrincipal UserDetails userDetails) {
        // Récupérer l'utilisateur connecté
        Utilisateur currentUser = utilisateurRepository.findByUsername(userDetails.getUsername())
                .orElse(null);

        // Créer et pré-remplir le DTO
        DemandeAchatFormDTO formDTO = new DemandeAchatFormDTO();
        if (currentUser != null && currentUser.getDepartement() != null) {
            formDTO.setDepartementId(currentUser.getDepartement().getIdDepartement());
        }
        formDTO.setNiveauUrgence("NORMAL");

        model.addAttribute("formDTO", formDTO);
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("departements", departementRepository.findAll());
        model.addAttribute("sites", siteRepository.findAll());
        model.addAttribute("depots", accessFilterService.getDepotsAccessibles());
        model.addAttribute("articles", articleRepository.findAll());
        return "demandes-achat/form";
    }

    /**
     * Création d'une DA (via /new) - redirection vers save
     */
    @PostMapping("/new")
    @PreAuthorize("hasAnyRole('ACHETEUR', 'RESP_ACHAT', 'DIRECTEUR_ACHATS', 'ADMIN')")
    public String createDA(@ModelAttribute("formDTO") DemandeAchatFormDTO formDTO,
            @AuthenticationPrincipal UserDetails userDetails,
            RedirectAttributes redirectAttributes) {
        return saveDA(formDTO, userDetails, redirectAttributes);
    }

    /**
     * Création/Modification d'une DA (via /save)
     */
    @PostMapping("/save")
    @PreAuthorize("hasAnyRole('ACHETEUR', 'RESP_ACHAT', 'DIRECTEUR_ACHATS', 'ADMIN')")
    public String saveDA(@ModelAttribute("formDTO") DemandeAchatFormDTO formDTO,
            @AuthenticationPrincipal UserDetails userDetails,
            RedirectAttributes redirectAttributes) {

        try {
            Utilisateur currentUser = utilisateurRepository.findByUsername(userDetails.getUsername())
                    .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

            // Créer ou récupérer la DA
            DemandeAchat demande;
            if (formDTO.getId() != null) {
                demande = demandeAchatRepository.findById(formDTO.getId())
                        .orElse(new DemandeAchat());
            } else {
                demande = new DemandeAchat();
                demande.setNumeroDa(generateNumeroDa());
                demande.setStatut(STATUT_BROUILLON);
                demande.setDemandeur(currentUser);
                demande.setDateDemande(LocalDate.now());
            }

            // Mapper les champs du DTO
            demande.setMotif(formDTO.getObjet());
            demande.setPriorite(formDTO.getNiveauUrgence());
            demande.setDateBesoin(formDTO.getDateSouhaitee());

            // Charger les relations
            if (formDTO.getDepartementId() != null) {
                departementRepository.findById(formDTO.getDepartementId())
                        .ifPresent(demande::setDepartement);
            }
            if (formDTO.getSiteId() != null) {
                siteRepository.findById(formDTO.getSiteId())
                        .ifPresent(demande::setSite);
            } else if (!siteRepository.findAll().isEmpty()) {
                demande.setSite(siteRepository.findAll().get(0));
            }
            if (formDTO.getDepotId() != null) {
                depotRepository.findById(formDTO.getDepotId())
                        .ifPresent(demande::setDepot);
            } else if (!depotRepository.findAll().isEmpty()) {
                demande.setDepot(depotRepository.findAll().get(0));
            }

            // Supprimer les anciennes lignes
            demande.getLignes().clear();

            // Créer les nouvelles lignes
            BigDecimal montantTotal = BigDecimal.ZERO;
            if (formDTO.getLignes() != null) {
                for (DemandeAchatFormDTO.LigneDemandeAchatDTO ligneDTO : formDTO.getLignes()) {
                    if (ligneDTO.getArticleId() == null)
                        continue;

                    Article article = articleRepository.findById(ligneDTO.getArticleId())
                            .orElse(null);
                    if (article == null)
                        continue;

                    LigneDemandeAchat ligne = new LigneDemandeAchat();
                    ligne.setDemandeAchat(demande);
                    ligne.setArticle(article);
                    ligne.setQuantiteDemandee(ligneDTO.getQuantite() != null ? ligneDTO.getQuantite() : BigDecimal.ONE);
                    ligne.setPrixEstime(ligneDTO.getPrixEstime() != null ? ligneDTO.getPrixEstime() : BigDecimal.ZERO);
                    ligne.setUnite(article.getUniteAchat() != null ? article.getUniteAchat() : article.getUniteStock());
                    ligne.setCommentaire(ligneDTO.getCommentaire());

                    demande.getLignes().add(ligne);

                    // Calculer le total
                    if (ligne.getQuantiteDemandee() != null && ligne.getPrixEstime() != null) {
                        montantTotal = montantTotal.add(ligne.getQuantiteDemandee().multiply(ligne.getPrixEstime()));
                    }
                }
            }
            demande.setMontantEstime(montantTotal);

            demandeAchatRepository.save(demande);

            redirectAttributes.addFlashAttribute("success",
                    "Demande d'achat " + demande.getNumeroDa() + " enregistrée avec succès");
            return "redirect:/demandes-achat/" + demande.getIdDemandeAchat();

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur lors de l'enregistrement: " + e.getMessage());
            return "redirect:/demandes-achat/new";
        }
    }

    /**
     * Détail d'une DA
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ACHETEUR', 'RESP_ACHAT', 'DIRECTEUR_ACHATS', 'DIRECTEUR_FINANCIER', 'DIRECTEUR_GENERAL', 'ADMIN')")
    public String detail(@PathVariable Long id, Model model) {
        DemandeAchat demande = demandeAchatRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Demande non trouvée"));

        List<LigneDemandeAchat> lignes = ligneDARepository.findByDemandeAchatIdDemandeAchat(id);

        model.addAttribute("demande", demande);
        model.addAttribute("lignes", lignes);

        return "demandes-achat/detail";
    }

    /**
     * Soumettre une DA pour approbation
     */
    @PostMapping("/{id}/soumettre")
    @PreAuthorize("hasAnyRole('ACHETEUR', 'RESP_ACHAT', 'DIRECTEUR_ACHATS', 'ADMIN')")
    public String soumettre(@PathVariable Long id) {
        DemandeAchat demande = demandeAchatRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Demande non trouvée"));

        if (!STATUT_BROUILLON.equals(demande.getStatut())) {
            throw new RuntimeException("Seules les DA en brouillon peuvent être soumises");
        }

        demande.setStatut(STATUT_SOUMISE);
        demandeAchatRepository.save(demande);

        return "redirect:/demandes-achat/" + id + "?success=DA soumise";
    }

    /**
     * Annuler une DA
     */
    @PostMapping("/{id}/annuler")
    @PreAuthorize("hasAnyRole('ACHETEUR', 'RESP_ACHAT', 'DIRECTEUR_ACHATS', 'ADMIN')")
    public String annuler(@PathVariable Long id,
            @RequestParam(required = false) String motif) {
        DemandeAchat demande = demandeAchatRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Demande non trouvée"));

        demande.setStatut(STATUT_ANNULEE);
        demandeAchatRepository.save(demande);

        return "redirect:/demandes-achat?success=DA annulée";
    }

    private String generateNumeroDa() {
        String prefix = "DA-" + java.time.Year.now().getValue() + "-";
        long count = demandeAchatRepository.count() + 1;
        return prefix + String.format("%05d", count);
    }
}
