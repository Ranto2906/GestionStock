package itu.org.gestionstock.controller.achat;

import itu.org.gestionstock.model.auth.Utilisateur;
import itu.org.gestionstock.model.achat.*;
import itu.org.gestionstock.model.finance.EngagementBudgetaire;
import itu.org.gestionstock.repository.auth.UtilisateurRepository;
import itu.org.gestionstock.repository.achat.*;
import itu.org.gestionstock.repository.fournisseur.FournisseurRepository;
import itu.org.gestionstock.repository.finance.EngagementBudgetaireRepository;
import itu.org.gestionstock.service.achat.*;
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
 * Contrôleur MVC pour les Bons de Commande
 * Gère les vues Thymeleaf pour le CRUD des BC
 */
@Controller
@RequestMapping("/bons-commande")
@RequiredArgsConstructor
public class BonCommandeViewController {

    private final BonCommandeRepository bonCommandeRepository;
    private final LigneBonCommandeRepository ligneBonCommandeRepository;
    private final LigneProformaRepository ligneProformaRepository;
    private final LigneDemandeAchatRepository ligneDemandeAchatRepository;
    private final ReceptionRepository receptionRepository;
    private final FournisseurRepository fournisseurRepository;
    private final SignatureBonCommandeRepository signatureBCRepository;
    private final EngagementBudgetaireRepository engagementBudgetaireRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final ConsultationProformaRepository consultationRepository;
    private final ProformaFournisseurRepository proformaRepository;
    private final DemandeAchatRepository demandeAchatRepository;
    private final AccessFilterService accessFilterService;

    // Constantes pour les statuts
    private static final String STATUT_BROUILLON = "BROUILLON";
    private static final String STATUT_EN_SIGNATURE = "EN_SIGNATURE";
    private static final String STATUT_SIGNE = "SIGNE";
    private static final String STATUT_ENVOYE = "ENVOYE";
    private static final String STATUT_EN_LIVRAISON = "EN_LIVRAISON";
    private static final String STATUT_ANNULE = "ANNULE";

    private static final BigDecimal SEUIL_SIGNATURE_DG = new BigDecimal("5000000");

    /**
     * Liste des bons de commande avec filtres
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('ACHETEUR', 'RESP_ACHAT', 'DIRECTEUR_FINANCIER', 'DIRECTEUR_GENERAL', 'ADMIN')")
    public String list(
            @RequestParam(required = false) String statut,
            @RequestParam(required = false) Long fournisseurId,
            @RequestParam(required = false) LocalDate dateDebut,
            @RequestParam(required = false) LocalDate dateFin,
            @RequestParam(required = false) BigDecimal montantMin,
            Model model) {

        List<BonCommande> bonsCommande = bonCommandeRepository.findAll();

        // Filtrer par site de l'utilisateur si pas admin/directeur
        if (!accessFilterService.hasGlobalAccess()) {
            var userSite = accessFilterService.getSiteUtilisateur();
            if (userSite.isPresent()) {
                Long siteId = userSite.get().getIdSite();
                bonsCommande = bonsCommande.stream()
                        .filter(bc -> bc.getDemandeAchat() != null &&
                                bc.getDemandeAchat().getSite() != null &&
                                bc.getDemandeAchat().getSite().getIdSite().equals(siteId))
                        .collect(Collectors.toList());
            }
        }

        // Appliquer les filtres
        if (statut != null && !statut.isEmpty()) {
            bonsCommande = bonsCommande.stream()
                    .filter(bc -> statut.equals(bc.getStatut()))
                    .collect(Collectors.toList());
        }
        if (fournisseurId != null) {
            bonsCommande = bonsCommande.stream()
                    .filter(bc -> bc.getFournisseur() != null &&
                            bc.getFournisseur().getIdFournisseur().equals(fournisseurId))
                    .collect(Collectors.toList());
        }
        if (dateDebut != null) {
            bonsCommande = bonsCommande.stream()
                    .filter(bc -> bc.getDateCommande() != null &&
                            !bc.getDateCommande().isBefore(dateDebut))
                    .collect(Collectors.toList());
        }
        if (dateFin != null) {
            bonsCommande = bonsCommande.stream()
                    .filter(bc -> bc.getDateCommande() != null &&
                            !bc.getDateCommande().isAfter(dateFin))
                    .collect(Collectors.toList());
        }
        if (montantMin != null) {
            bonsCommande = bonsCommande.stream()
                    .filter(bc -> bc.getMontantTotal() != null &&
                            bc.getMontantTotal().compareTo(montantMin) >= 0)
                    .collect(Collectors.toList());
        }

        // Calculer les statistiques
        Map<String, Object> stats = new HashMap<>();
        stats.put("enSignature", bonsCommande.stream()
                .filter(bc -> STATUT_EN_SIGNATURE.equals(bc.getStatut()))
                .count());
        stats.put("signes", bonsCommande.stream()
                .filter(bc -> STATUT_SIGNE.equals(bc.getStatut()))
                .count());
        stats.put("enLivraison", bonsCommande.stream()
                .filter(bc -> STATUT_EN_LIVRAISON.equals(bc.getStatut()))
                .count());
        stats.put("montantTotal", bonsCommande.stream()
                .filter(bc -> !STATUT_ANNULE.equals(bc.getStatut()))
                .filter(bc -> bc.getMontantTotal() != null)
                .map(BonCommande::getMontantTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add));

        model.addAttribute("bonsCommande", bonsCommande);
        model.addAttribute("stats", stats);
        model.addAttribute("fournisseurs", fournisseurRepository.findAll());

        return "bons-commande/list";
    }

    /**
     * Formulaire de création d'un bon de commande
     * Peut être pré-rempli à partir d'une consultation proforma validée
     */
    @GetMapping("/nouveau")
    @PreAuthorize("hasAnyRole('ACHETEUR', 'RESP_ACHAT', 'ADMIN')")
    public String nouveauForm(
            @RequestParam(required = false) Long consultationId,
            @RequestParam(required = false) Long demandeId,
            Model model,
            RedirectAttributes redirectAttributes) {

        BonCommande bc = new BonCommande();
        bc.setDateCommande(LocalDate.now());
        bc.setStatut(STATUT_BROUILLON);

        // Si on vient d'une consultation proforma
        if (consultationId != null) {
            ConsultationProforma consultation = consultationRepository.findById(consultationId)
                    .orElse(null);

            if (consultation == null) {
                redirectAttributes.addFlashAttribute("error", "Consultation non trouvée");
                return "redirect:/consultations-proforma";
            }

            // Vérifier que la consultation est validée
            if (!"VALIDEE".equals(consultation.getStatut())) {
                redirectAttributes.addFlashAttribute("error", "La consultation doit être validée avant de créer un BC");
                return "redirect:/consultations-proforma/" + consultationId;
            }

            // Récupérer le proforma sélectionné
            ProformaFournisseur proformaSelectionne = proformaRepository.findSelectionne(consultationId)
                    .orElse(null);

            if (proformaSelectionne == null) {
                redirectAttributes.addFlashAttribute("error", "Aucun proforma sélectionné pour cette consultation");
                return "redirect:/consultations-proforma/" + consultationId + "/comparatif";
            }

            // Pré-remplir le BC à partir du proforma
            bc.setFournisseur(proformaSelectionne.getFournisseur());
            bc.setProforma(proformaSelectionne); // Lier le BC au proforma sélectionné
            bc.setMontantTva(proformaSelectionne.getMontantTva());
            bc.setMontantTotal(proformaSelectionne.getMontantTtc());
            bc.setConditionsPaiement(proformaSelectionne.getConditionsPaiement());
            bc.setDevise(proformaSelectionne.getDevise());

            // Calculer date de livraison prévue
            if (proformaSelectionne.getDelaiLivraisonJours() != null) {
                bc.setDateLivraisonPrevue(LocalDate.now().plusDays(proformaSelectionne.getDelaiLivraisonJours()));
            }

            // Lier à la demande d'achat si existe
            if (consultation.getDemandeAchat() != null) {
                bc.setDemandeAchat(consultation.getDemandeAchat());
            }

            model.addAttribute("consultation", consultation);
            model.addAttribute("proformaSelectionne", proformaSelectionne);
            model.addAttribute("proformaId", proformaSelectionne.getIdProforma());
        }

        // Si on vient d'une demande d'achat directement
        if (demandeId != null) {
            DemandeAchat demande = demandeAchatRepository.findById(demandeId).orElse(null);
            if (demande != null) {
                bc.setDemandeAchat(demande);
                model.addAttribute("demande", demande);
            }
        }

        model.addAttribute("bc", bc);
        model.addAttribute("fournisseurs", fournisseurRepository.findAll());
        model.addAttribute("demandesAchat", demandeAchatRepository.findByStatut("APPROUVEE"));

        // Charger tous les proformas validés disponibles (non encore liés à un BC)
        List<ProformaFournisseur> proformasDisponibles = proformaRepository.findProformasValidesDisponibles();
        model.addAttribute("proformasDisponibles", proformasDisponibles);

        return "bons-commande/form";
    }

    /**
     * Création d'un nouveau bon de commande
     */
    @PostMapping("/nouveau")
    @PreAuthorize("hasAnyRole('ACHETEUR', 'RESP_ACHAT', 'ADMIN')")
    public String creerBC(
            @ModelAttribute BonCommande bc,
            @RequestParam(required = false) Long fournisseurId,
            @RequestParam(required = false) Long demandeAchatId,
            @RequestParam(required = false) Long consultationId,
            @RequestParam(required = false) Long proformaId,
            @AuthenticationPrincipal UserDetails userDetails,
            RedirectAttributes redirectAttributes) {

        try {
            // Générer le numéro de BC
            String numeroBc = genererNumeroBc();
            bc.setNumeroBc(numeroBc);
            bc.setDateCommande(LocalDate.now());
            bc.setStatut(STATUT_BROUILLON);

            // Lier au proforma sélectionné (source principale)
            if (proformaId != null) {
                ProformaFournisseur proforma = proformaRepository.findById(proformaId)
                        .orElseThrow(() -> new RuntimeException("Proforma non trouvé"));
                bc.setProforma(proforma);
                bc.setFournisseur(proforma.getFournisseur());

                // Mettre à jour le statut du proforma
                proforma.setStatut("BC_CREE");
                proformaRepository.save(proforma);
            } else if (fournisseurId != null) {
                // Lier au fournisseur directement si pas de proforma
                bc.setFournisseur(fournisseurRepository.findById(fournisseurId)
                        .orElseThrow(() -> new RuntimeException("Fournisseur non trouvé")));
            }

            // Lier à la demande d'achat
            if (demandeAchatId != null) {
                bc.setDemandeAchat(demandeAchatRepository.findById(demandeAchatId)
                        .orElse(null));
            }

            BonCommande savedBc = bonCommandeRepository.save(bc);

            // Créer les lignes du BC à partir des lignes de proforma ou de la demande
            // d'achat
            creerLignesBonCommande(savedBc, proformaId, demandeAchatId);

            // Mettre à jour le statut de la consultation si nécessaire
            if (consultationId != null) {
                consultationRepository.findById(consultationId).ifPresent(consultation -> {
                    consultation.setStatut("BC_CREE");
                    consultationRepository.save(consultation);
                });
            }

            redirectAttributes.addFlashAttribute("success", "Bon de commande " + numeroBc + " créé avec succès");
            return "redirect:/bons-commande/" + savedBc.getIdBonCommande();

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur lors de la création du BC: " + e.getMessage());
            return "redirect:/bons-commande/nouveau" +
                    (consultationId != null ? "?consultationId=" + consultationId : "");
        }
    }

    /**
     * Génère un numéro de BC unique
     */
    private String genererNumeroBc() {
        String prefix = "BC-" + LocalDate.now().getYear() + "-";
        long count = bonCommandeRepository.count() + 1;
        return prefix + String.format("%05d", count);
    }

    /**
     * Crée les lignes du bon de commande à partir des lignes de proforma ou de la
     * demande d'achat
     */
    private void creerLignesBonCommande(BonCommande bc, Long proformaId, Long demandeAchatId) {
        boolean lignesCreees = false;

        if (proformaId != null) {
            // Essayer d'abord de créer les lignes à partir des lignes de proforma
            List<LigneProforma> lignesProforma = ligneProformaRepository.findByProformaIdProforma(proformaId);

            if (!lignesProforma.isEmpty()) {
                for (LigneProforma ligneProforma : lignesProforma) {
                    LigneBonCommande ligneBc = LigneBonCommande.builder()
                            .bonCommande(bc)
                            .ligneDa(ligneProforma.getLigneDa())
                            .quantiteCommandee(ligneProforma.getQuantite())
                            .quantiteRecue(BigDecimal.ZERO)
                            .prixUnitaire(ligneProforma.getPrixUnitaire())
                            .remise(ligneProforma.getRemiseLigne())
                            .tauxTva(ligneProforma.getTauxTva())
                            .build();
                    ligneBonCommandeRepository.save(ligneBc);
                }
                lignesCreees = true;
            } else {
                // Si pas de lignes proforma, chercher via la consultation liée au proforma
                ProformaFournisseur proforma = proformaRepository.findById(proformaId).orElse(null);
                if (proforma != null && proforma.getConsultation() != null
                        && proforma.getConsultation().getDemandeAchat() != null) {
                    demandeAchatId = proforma.getConsultation().getDemandeAchat().getIdDemandeAchat();
                }
            }
        }

        // Si pas de lignes créées et qu'on a une demande d'achat
        if (!lignesCreees && demandeAchatId != null) {
            // Créer les lignes à partir des lignes de demande d'achat
            List<LigneDemandeAchat> lignesDa = ligneDemandeAchatRepository
                    .findByDemandeAchatIdDemandeAchat(demandeAchatId);

            // Récupérer les prix du proforma si disponible
            BigDecimal prixProforma = null;
            if (proformaId != null) {
                ProformaFournisseur proforma = proformaRepository.findById(proformaId).orElse(null);
                if (proforma != null && proforma.getMontantTtc() != null && !lignesDa.isEmpty()) {
                    // Prix unitaire moyen basé sur le montant total du proforma
                    prixProforma = proforma.getMontantTtc();
                }
            }

            for (LigneDemandeAchat ligneDa : lignesDa) {
                BigDecimal prixUnitaire = ligneDa.getPrixEstime();
                if (prixUnitaire == null || prixUnitaire.compareTo(BigDecimal.ZERO) == 0) {
                    // Utiliser le montant du proforma divisé par la quantité comme estimation
                    if (prixProforma != null && lignesDa.size() == 1) {
                        prixUnitaire = prixProforma.divide(ligneDa.getQuantiteDemandee(), 4,
                                java.math.RoundingMode.HALF_UP);
                    } else {
                        prixUnitaire = BigDecimal.ZERO;
                    }
                }

                LigneBonCommande ligneBc = LigneBonCommande.builder()
                        .bonCommande(bc)
                        .ligneDa(ligneDa)
                        .quantiteCommandee(ligneDa.getQuantiteDemandee())
                        .quantiteRecue(BigDecimal.ZERO)
                        .prixUnitaire(prixUnitaire)
                        .remise(BigDecimal.ZERO)
                        .build();
                ligneBonCommandeRepository.save(ligneBc);
            }
        }
    }

    /**
     * Détail d'un bon de commande
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ACHETEUR', 'RESP_ACHAT', 'DIRECTEUR_FINANCIER', 'DIRECTEUR_GENERAL', 'ADMIN', 'COMPTABLE')")
    public String detail(@PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails,
            Model model) {

        BonCommande bc = bonCommandeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Bon de commande non trouvé"));

        // Charger les signatures
        List<SignatureBonCommande> signatures = signatureBCRepository.findByBonCommandeIdBonCommande(id);

        // Vérifier si l'utilisateur peut signer
        boolean canSign = STATUT_EN_SIGNATURE.equals(bc.getStatut());

        // Charger les réceptions
        List<Reception> receptions = receptionRepository.findByBonCommandeIdBonCommande(id);

        // Charger l'engagement budgétaire
        List<EngagementBudgetaire> engagements = engagementBudgetaireRepository.findByDemandeAchatIdDemandeAchat(
                bc.getDemandeAchat() != null ? bc.getDemandeAchat().getIdDemandeAchat() : null);

        model.addAttribute("bc", bc);
        model.addAttribute("signatures", signatures);
        model.addAttribute("canSign", canSign);
        model.addAttribute("receptions", receptions);
        model.addAttribute("engagements", engagements);
        model.addAttribute("seuilDG", SEUIL_SIGNATURE_DG);

        // Charger les lignes du BC
        List<LigneBonCommande> lignesBc = ligneBonCommandeRepository.findByBonCommandeIdBonCommande(id);
        model.addAttribute("lignesBc", lignesBc);

        return "bons-commande/detail";
    }

    /**
     * Régénérer les lignes d'un BC existant à partir de la proforma
     */
    @PostMapping("/{id}/regenerer-lignes")
    @PreAuthorize("hasAnyRole('ACHETEUR', 'RESP_ACHAT', 'ADMIN')")
    public String regenererLignes(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            BonCommande bc = bonCommandeRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Bon de commande non trouvé"));

            // Vérifier qu'il n'a pas déjà de lignes
            List<LigneBonCommande> lignesExistantes = ligneBonCommandeRepository.findByBonCommandeIdBonCommande(id);
            if (!lignesExistantes.isEmpty()) {
                redirectAttributes.addFlashAttribute("warning",
                        "Le BC a déjà des lignes (" + lignesExistantes.size() + " lignes)");
                return "redirect:/bons-commande/" + id;
            }

            // Créer les lignes
            Long proformaId = bc.getProforma() != null ? bc.getProforma().getIdProforma() : null;
            Long demandeAchatId = bc.getDemandeAchat() != null ? bc.getDemandeAchat().getIdDemandeAchat() : null;

            creerLignesBonCommande(bc, proformaId, demandeAchatId);

            List<LigneBonCommande> nouvellesLignes = ligneBonCommandeRepository.findByBonCommandeIdBonCommande(id);
            redirectAttributes.addFlashAttribute("success",
                    "Lignes régénérées avec succès (" + nouvellesLignes.size() + " lignes créées)");

            return "redirect:/bons-commande/" + id;
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur: " + e.getMessage());
            return "redirect:/bons-commande/" + id;
        }
    }

    /**
     * Soumettre le BC pour signature
     */
    @PostMapping("/{id}/soumettre")
    @PreAuthorize("hasAnyRole('ACHETEUR', 'RESP_ACHAT', 'ADMIN')")
    public String soumettreBC(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        BonCommande bc = bonCommandeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Bon de commande non trouvé"));

        if (!STATUT_BROUILLON.equals(bc.getStatut())) {
            redirectAttributes.addFlashAttribute("error",
                    "Ce BC ne peut pas être soumis (statut actuel: " + bc.getStatut() + ")");
            return "redirect:/bons-commande/" + id;
        }

        bc.setStatut(STATUT_EN_SIGNATURE);
        bonCommandeRepository.save(bc);

        redirectAttributes.addFlashAttribute("success", "BC soumis pour signature avec succès");
        return "redirect:/bons-commande/" + id;
    }

    /**
     * Signer un bon de commande
     */
    @PostMapping("/{id}/signer")
    @PreAuthorize("hasAnyRole('DIRECTEUR_FINANCIER', 'DIRECTEUR_GENERAL', 'ADMIN')")
    public String signerBC(@PathVariable Long id,
            @RequestParam String typeSignature,
            @RequestParam(required = false) String commentaire,
            @AuthenticationPrincipal UserDetails userDetails) {

        Utilisateur currentUser = utilisateurRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        BonCommande bc = bonCommandeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Bon de commande non trouvé"));

        // Compter les signatures existantes pour déterminer l'ordre
        List<SignatureBonCommande> signaturesExistantes = signatureBCRepository.findByBonCommandeIdBonCommande(id);
        int ordreSignature = signaturesExistantes.size() + 1;

        // Créer la signature
        SignatureBonCommande signature = SignatureBonCommande.builder()
                .bonCommande(bc)
                .signataire(currentUser)
                .typeSignature(typeSignature)
                .commentaire(commentaire)
                .ordreSignature(ordreSignature)
                .build();
        signatureBCRepository.save(signature);

        // Vérifier si toutes les signatures sont obtenues
        List<SignatureBonCommande> signatures = signatureBCRepository.findByBonCommandeIdBonCommande(id);
        boolean hasDAF = signatures.stream().anyMatch(s -> "DIRECTEUR_FINANCIER".equals(s.getTypeSignature()));
        boolean hasDG = signatures.stream().anyMatch(s -> "DIRECTEUR_GENERAL".equals(s.getTypeSignature()));

        // Si montant > seuil DG, les deux signatures sont requises
        if (bc.getMontantTotal() != null && bc.getMontantTotal().compareTo(SEUIL_SIGNATURE_DG) > 0) {
            if (hasDAF && hasDG) {
                bc.setStatut(STATUT_SIGNE);
            }
        } else {
            // Sinon, juste DAF suffit
            if (hasDAF) {
                bc.setStatut(STATUT_SIGNE);
            }
        }
        bonCommandeRepository.save(bc);

        return "redirect:/bons-commande/" + id + "?success=Signature ajoutée";
    }

    /**
     * Impression du bon de commande
     */
    @GetMapping("/{id}/print")
    @PreAuthorize("hasAnyRole('ACHETEUR', 'RESP_ACHAT', 'DIRECTEUR_FINANCIER', 'DIRECTEUR_GENERAL', 'ADMIN')")
    public String print(@PathVariable Long id, Model model) {
        BonCommande bc = bonCommandeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Bon de commande non trouvé"));

        if (!STATUT_SIGNE.equals(bc.getStatut()) && !STATUT_ENVOYE.equals(bc.getStatut())) {
            throw new RuntimeException("Le BC doit être signé pour être imprimé");
        }

        List<SignatureBonCommande> signatures = signatureBCRepository.findByBonCommandeIdBonCommande(id);
        model.addAttribute("bc", bc);
        model.addAttribute("signatures", signatures);
        return "bons-commande/print";
    }
}
