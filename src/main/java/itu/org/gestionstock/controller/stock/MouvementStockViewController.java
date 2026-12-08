package itu.org.gestionstock.controller.stock;

import itu.org.gestionstock.dto.stock.EntreeStockDTO;
import itu.org.gestionstock.dto.stock.SortieStockDTO;
import itu.org.gestionstock.model.article.Article;
import itu.org.gestionstock.model.auth.Utilisateur;
import itu.org.gestionstock.model.stock.*;
import itu.org.gestionstock.model.stock.enums.TypeMouvement;
import itu.org.gestionstock.repository.article.ArticleRepository;
import itu.org.gestionstock.repository.stock.*;
import itu.org.gestionstock.service.auth.AccessFilterService;
import itu.org.gestionstock.service.auth.UtilisateurService;
import itu.org.gestionstock.service.stock.GestionStockService;
import itu.org.gestionstock.service.stock.MouvementStockService;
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
import java.util.List;

/**
 * Contrôleur pour la gestion des mouvements de stock
 * Permet les entrées et sorties de stock avec valorisation correcte
 * (FIFO/LIFO/CMUP)
 */
@Controller
@RequestMapping("/mouvements-stock")
@RequiredArgsConstructor
@Slf4j
public class MouvementStockViewController {

    private final MouvementStockService mouvementStockService;
    private final GestionStockService gestionStockService;
    private final UtilisateurService utilisateurService;
    private final AccessFilterService accessFilterService;
    private final ArticleRepository articleRepository;
    private final EmplacementRepository emplacementRepository;

    /**
     * Liste des mouvements de stock
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('MAGASINIER', 'RESP_STOCK', 'ADMIN')")
    public String list(
            @RequestParam(required = false) Long articleId,
            @RequestParam(required = false) Long depotId,
            @RequestParam(required = false) String typeMouvement,
            @RequestParam(required = false) String sens,
            Model model) {

        List<MouvementStock> mouvements;

        if (articleId != null) {
            mouvements = mouvementStockService.findByArticleId(articleId);
        } else if (depotId != null) {
            mouvements = mouvementStockService.findByDepotId(depotId);
        } else if (typeMouvement != null && !typeMouvement.isEmpty()) {
            mouvements = mouvementStockService.findByTypeMouvement(typeMouvement);
        } else if (sens != null && !sens.isEmpty()) {
            mouvements = mouvementStockService.findBySens(sens);
        } else {
            mouvements = mouvementStockService.findAll();
        }

        model.addAttribute("mouvements", mouvements);
        model.addAttribute("articles", articleRepository.findAll());
        model.addAttribute("depots", accessFilterService.getDepotsAccessibles());

        return "mouvements-stock/list";
    }

    /**
     * Formulaire d'entrée de stock
     */
    @GetMapping("/entree")
    @PreAuthorize("hasAnyRole('MAGASINIER', 'RESP_STOCK', 'ADMIN')")
    public String entreeForm(Model model) {
        model.addAttribute("articles", articleRepository.findAll());
        model.addAttribute("depots", accessFilterService.getDepotsAccessibles());
        model.addAttribute("emplacements", emplacementRepository.findByActifTrue());
        model.addAttribute("typeOperation", "ENTREE");
        return "mouvements-stock/form";
    }

    /**
     * Formulaire de sortie de stock
     */
    @GetMapping("/sortie")
    @PreAuthorize("hasAnyRole('MAGASINIER', 'RESP_STOCK', 'ADMIN')")
    public String sortieForm(Model model) {
        model.addAttribute("articles", articleRepository.findAll());
        model.addAttribute("depots", accessFilterService.getDepotsAccessibles());
        model.addAttribute("emplacements", emplacementRepository.findByActifTrue());
        model.addAttribute("typeOperation", "SORTIE");
        return "mouvements-stock/form";
    }

    /**
     * Traitement de l'entrée de stock avec valorisation (FIFO/CMUP)
     */
    @PostMapping("/entree")
    @PreAuthorize("hasAnyRole('MAGASINIER', 'RESP_STOCK', 'ADMIN')")
    public String processEntree(
            @RequestParam Long articleId,
            @RequestParam Long depotId,
            @RequestParam Long emplacementId,
            @RequestParam BigDecimal quantite,
            @RequestParam(required = false) BigDecimal coutUnitaire,
            @RequestParam(required = false) String numeroLot,
            @RequestParam(required = false) String referenceDocument,
            @RequestParam(required = false) String typeMouvement,
            @RequestParam(required = false) String commentaire,
            @AuthenticationPrincipal UserDetails userDetails,
            RedirectAttributes redirectAttributes) {

        try {
            // Récupérer l'utilisateur connecté
            Utilisateur utilisateur = utilisateurService.findByUsername(userDetails.getUsername())
                    .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

            // Déterminer le type de mouvement
            TypeMouvement type;
            try {
                type = typeMouvement != null && !typeMouvement.isEmpty()
                        ? TypeMouvement.valueOf(typeMouvement)
                        : TypeMouvement.RECEPTION_FOURNISSEUR;
            } catch (IllegalArgumentException e) {
                type = TypeMouvement.RECEPTION_FOURNISSEUR;
            }

            // Créer le DTO d'entrée
            EntreeStockDTO dto = EntreeStockDTO.builder()
                    .articleId(articleId)
                    .depotId(depotId)
                    .emplacementId(emplacementId)
                    .quantite(quantite)
                    .coutUnitaire(coutUnitaire != null ? coutUnitaire : BigDecimal.ZERO)
                    .numeroLot(numeroLot)
                    .referenceDocument(referenceDocument)
                    .typeMouvement(type)
                    .commentaire(commentaire)
                    .build();

            // Utiliser le service de gestion de stock avec valorisation
            MouvementStockValorise mouvement = gestionStockService.enregistrerEntree(dto, utilisateur);

            Article article = articleRepository.findById(articleId).orElse(null);
            String designation = article != null ? article.getDesignation() : "Article";
            String unite = article != null ? article.getUniteStock() : "";

            redirectAttributes.addFlashAttribute("success",
                    "Entrée de stock enregistrée avec valorisation: " + quantite + " " + unite + " de "
                            + designation + " - CMUP mis à jour");

            log.info("Entrée stock via formulaire: {} - Mouvement: {}", designation, mouvement.getNumeroMouvement());
            return "redirect:/mouvements-stock";

        } catch (Exception e) {
            log.error("Erreur lors de l'entrée de stock", e);
            redirectAttributes.addFlashAttribute("error", "Erreur: " + e.getMessage());
            return "redirect:/mouvements-stock/entree";
        }
    }

    /**
     * Traitement de la sortie de stock avec valorisation (FIFO/LIFO/CMUP selon
     * configuration)
     */
    @PostMapping("/sortie")
    @PreAuthorize("hasAnyRole('MAGASINIER', 'RESP_STOCK', 'ADMIN')")
    public String processSortie(
            @RequestParam Long articleId,
            @RequestParam Long depotId,
            @RequestParam Long emplacementId,
            @RequestParam BigDecimal quantite,
            @RequestParam(required = false) String referenceDocument,
            @RequestParam(required = false) String typeMouvement,
            @RequestParam(required = false) String commentaire,
            @AuthenticationPrincipal UserDetails userDetails,
            RedirectAttributes redirectAttributes) {

        try {
            // Récupérer l'utilisateur connecté
            Utilisateur utilisateur = utilisateurService.findByUsername(userDetails.getUsername())
                    .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

            // Déterminer le type de mouvement
            TypeMouvement type;
            try {
                type = typeMouvement != null && !typeMouvement.isEmpty()
                        ? TypeMouvement.valueOf(typeMouvement)
                        : TypeMouvement.CONSOMMATION_INTERNE;
            } catch (IllegalArgumentException e) {
                type = TypeMouvement.CONSOMMATION_INTERNE;
            }

            // Créer le DTO de sortie
            SortieStockDTO dto = SortieStockDTO.builder()
                    .articleId(articleId)
                    .depotId(depotId)
                    .emplacementId(emplacementId)
                    .quantite(quantite)
                    .referenceDocument(referenceDocument)
                    .typeMouvement(type)
                    .commentaire(commentaire)
                    .build();

            // Utiliser le service de gestion de stock avec valorisation
            // Cela utilise automatiquement FIFO/LIFO/CMUP selon la configuration de
            // l'article
            MouvementStockValorise mouvement = gestionStockService.enregistrerSortie(dto, utilisateur);

            Article article = articleRepository.findById(articleId).orElse(null);
            String designation = article != null ? article.getDesignation() : "Article";
            String unite = article != null ? article.getUniteStock() : "";

            // Récupérer la méthode de valorisation utilisée
            String methode = mouvement.getMethodeValorisation() != null
                    ? mouvement.getMethodeValorisation().getCode()
                    : "FIFO";

            redirectAttributes.addFlashAttribute("success",
                    "Sortie de stock enregistrée: " + quantite + " " + unite + " de "
                            + designation + " - Méthode: " + methode
                            + " - Coût moyen: " + mouvement.getCoutUnitaireMouvement() + " MGA");

            log.info("Sortie stock via formulaire: {} - Mouvement: {} - Méthode: {} - Coût: {}",
                    designation, mouvement.getNumeroMouvement(), methode, mouvement.getCoutUnitaireMouvement());
            return "redirect:/mouvements-stock";

        } catch (Exception e) {
            log.error("Erreur lors de la sortie de stock", e);
            redirectAttributes.addFlashAttribute("error", "Erreur: " + e.getMessage());
            return "redirect:/mouvements-stock/sortie";
        }
    }
}
