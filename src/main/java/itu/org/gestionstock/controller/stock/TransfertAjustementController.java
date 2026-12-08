package itu.org.gestionstock.controller.stock;

import itu.org.gestionstock.dto.stock.TransfertStockDTO;
import itu.org.gestionstock.dto.stock.AjustementStockDTO;
import itu.org.gestionstock.model.auth.Utilisateur;
import itu.org.gestionstock.model.stock.*;
import itu.org.gestionstock.model.stock.enums.TypeMouvement;
import itu.org.gestionstock.repository.article.ArticleRepository;
import itu.org.gestionstock.repository.auth.UtilisateurRepository;
import itu.org.gestionstock.repository.stock.*;
import itu.org.gestionstock.service.auth.AccessFilterService;
import itu.org.gestionstock.service.stock.GestionStockService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Contrôleur pour les transferts de stock et les ajustements d'inventaire
 */
@Controller
@RequestMapping("/stocks")
@RequiredArgsConstructor
@Slf4j
public class TransfertAjustementController {

    private final GestionStockService gestionStockService;
    private final AccessFilterService accessFilterService;
    private final ArticleRepository articleRepository;
    private final MouvementStockValoriseRepository mouvementRepository;
    private final UtilisateurRepository utilisateurRepository;

    // ==================== TRANSFERTS DE STOCK ====================

    /**
     * Liste des transferts de stock
     */
    @GetMapping("/transferts")
    @PreAuthorize("hasAnyRole('MAGASINIER', 'RESP_STOCK', 'RESP_DEPOT', 'ADMIN')")
    public String listeTransferts(
            @RequestParam(required = false) Long depotOrigineId,
            @RequestParam(required = false) Long depotDestinationId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            Model model) {

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "dateMouvement"));

        // Récupérer les mouvements de type TRANSFERT (entrant et sortant)
        Page<MouvementStockValorise> transferts = mouvementRepository.findByTypeMouvementIn(
                List.of(TypeMouvement.TRANSFERT_ENTRANT, TypeMouvement.TRANSFERT_SORTANT), pageable);

        model.addAttribute("transferts", transferts);
        model.addAttribute("depots", accessFilterService.getDepotsAccessibles());
        model.addAttribute("depotOrigineId", depotOrigineId);
        model.addAttribute("depotDestinationId", depotDestinationId);
        model.addAttribute("dateDebut", dateDebut);
        model.addAttribute("dateFin", dateFin);
        model.addAttribute("pageTitle", "Transferts de Stock");
        model.addAttribute("currentPage", "stocks-transferts");

        return "stocks/transferts/list";
    }

    /**
     * Formulaire de nouveau transfert
     */
    @GetMapping("/transferts/nouveau")
    @PreAuthorize("hasAnyRole('MAGASINIER', 'RESP_STOCK', 'ADMIN')")
    public String formulaireTransfert(Model model) {
        model.addAttribute("transfertDTO", new TransfertStockDTO());
        model.addAttribute("articles", articleRepository.findByActifTrue());
        model.addAttribute("depots", accessFilterService.getDepotsAccessibles());
        model.addAttribute("pageTitle", "Nouveau Transfert");
        model.addAttribute("currentPage", "stocks-transferts");

        return "stocks/transferts/form";
    }

    /**
     * Traitement du transfert
     */
    @PostMapping("/transferts")
    @PreAuthorize("hasAnyRole('MAGASINIER', 'RESP_STOCK', 'ADMIN')")
    public String enregistrerTransfert(
            @Valid @ModelAttribute("transfertDTO") TransfertStockDTO dto,
            BindingResult result,
            @AuthenticationPrincipal UserDetails userDetails,
            RedirectAttributes redirectAttributes,
            Model model) {

        if (result.hasErrors()) {
            model.addAttribute("articles", articleRepository.findByActifTrue());
            model.addAttribute("depots", accessFilterService.getDepotsAccessibles());
            return "stocks/transferts/form";
        }

        try {
            Utilisateur utilisateur = utilisateurRepository.findByUsername(userDetails.getUsername())
                    .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

            // Générer une référence unique pour le transfert
            String referenceTransfert = "TRF-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

            // Exécuter le transfert via le service
            gestionStockService.executerTransfert(
                    dto.getArticleId(),
                    dto.getDepotOrigineId(),
                    dto.getDepotDestinationId(),
                    dto.getQuantite(),
                    dto.getMotif(),
                    referenceTransfert,
                    utilisateur);

            redirectAttributes.addFlashAttribute("success",
                    "Transfert effectué avec succès. Référence: " + referenceTransfert);

            return "redirect:/stocks/transferts";

        } catch (Exception e) {
            log.error("Erreur lors du transfert", e);
            redirectAttributes.addFlashAttribute("error", "Erreur: " + e.getMessage());
            return "redirect:/stocks/transferts/nouveau";
        }
    }

    // ==================== AJUSTEMENTS D'INVENTAIRE ====================

    /**
     * Liste des ajustements d'inventaire
     */
    @GetMapping("/ajustements")
    @PreAuthorize("hasAnyRole('RESP_STOCK', 'RESP_DEPOT', 'DIRECTEUR_FINANCIER', 'ADMIN')")
    public String listeAjustements(
            @RequestParam(required = false) Long depotId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            Model model) {

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "dateMouvement"));

        // Récupérer les mouvements de type AJUSTEMENT
        Page<MouvementStockValorise> ajustements = mouvementRepository.findByTypeMouvementIn(
                List.of(TypeMouvement.AJUSTEMENT_POSITIF, TypeMouvement.AJUSTEMENT_NEGATIF), pageable);

        model.addAttribute("ajustements", ajustements);
        model.addAttribute("depots", accessFilterService.getDepotsAccessibles());
        model.addAttribute("depotId", depotId);
        model.addAttribute("dateDebut", dateDebut);
        model.addAttribute("dateFin", dateFin);
        model.addAttribute("pageTitle", "Ajustements d'Inventaire");
        model.addAttribute("currentPage", "stocks-ajustements");

        return "stocks/ajustements/list";
    }

    /**
     * Formulaire de nouvel ajustement
     */
    @GetMapping("/ajustements/nouveau")
    @PreAuthorize("hasAnyRole('RESP_STOCK', 'RESP_DEPOT', 'ADMIN')")
    public String formulaireAjustement(Model model) {
        model.addAttribute("ajustementDTO", new AjustementStockDTO());
        model.addAttribute("articles", articleRepository.findByActifTrue());
        model.addAttribute("depots", accessFilterService.getDepotsAccessibles());
        model.addAttribute("pageTitle", "Nouvel Ajustement");
        model.addAttribute("currentPage", "stocks-ajustements");

        return "stocks/ajustements/form";
    }

    /**
     * Traitement de l'ajustement
     */
    @PostMapping("/ajustements")
    @PreAuthorize("hasAnyRole('RESP_STOCK', 'RESP_DEPOT', 'ADMIN')")
    public String enregistrerAjustement(
            @Valid @ModelAttribute("ajustementDTO") AjustementStockDTO dto,
            BindingResult result,
            @AuthenticationPrincipal UserDetails userDetails,
            RedirectAttributes redirectAttributes,
            Model model) {

        if (result.hasErrors()) {
            model.addAttribute("articles", articleRepository.findByActifTrue());
            model.addAttribute("depots", accessFilterService.getDepotsAccessibles());
            return "stocks/ajustements/form";
        }

        try {
            Utilisateur utilisateur = utilisateurRepository.findByUsername(userDetails.getUsername())
                    .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

            // Générer une référence unique pour l'ajustement
            String referenceAjustement = "AJT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

            MouvementStockValorise mouvement = gestionStockService.enregistrerAjustement(
                    dto.getArticleId(),
                    dto.getDepotId(),
                    dto.getQuantitePhysique(),
                    dto.getMotif(),
                    referenceAjustement,
                    utilisateur);

            redirectAttributes.addFlashAttribute("success",
                    "Ajustement enregistré avec succès. N° " + mouvement.getNumeroMouvement());

            return "redirect:/stocks/ajustements";

        } catch (Exception e) {
            log.error("Erreur lors de l'ajustement", e);
            redirectAttributes.addFlashAttribute("error", "Erreur: " + e.getMessage());
            return "redirect:/stocks/ajustements/nouveau";
        }
    }
}
