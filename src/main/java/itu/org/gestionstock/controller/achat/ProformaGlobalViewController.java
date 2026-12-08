package itu.org.gestionstock.controller.achat;

import itu.org.gestionstock.model.achat.ProformaFournisseur;
import itu.org.gestionstock.repository.achat.ProformaFournisseurRepository;
import itu.org.gestionstock.repository.fournisseur.FournisseurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Contrôleur MVC pour la liste globale des Proformas
 */
@Controller
@RequestMapping("/proformas")
@RequiredArgsConstructor
public class ProformaGlobalViewController {

    private final ProformaFournisseurRepository proformaRepository;
    private final FournisseurRepository fournisseurRepository;

    /**
     * Liste globale de tous les proformas
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('ACHETEUR', 'RESP_ACHAT', 'DIRECTEUR_ACHATS', 'DIRECTEUR_FINANCIER', 'DIRECTEUR_GENERAL', 'ADMIN')")
    public String list(
            @RequestParam(required = false) Long fournisseurId,
            @RequestParam(required = false) String statut,
            Model model) {
        
        List<ProformaFournisseur> proformas = proformaRepository.findAll();
        
        // Filtrer par fournisseur
        if (fournisseurId != null) {
            proformas = proformas.stream()
                    .filter(p -> p.getFournisseur().getIdFournisseur().equals(fournisseurId))
                    .collect(Collectors.toList());
        }
        
        // Filtrer par statut
        if (statut != null && !statut.isEmpty()) {
            proformas = proformas.stream()
                    .filter(p -> statut.equals(p.getStatut()))
                    .collect(Collectors.toList());
        }
        
        // Trier par date de création décroissante
        proformas.sort((p1, p2) -> {
            if (p1.getCreatedAt() == null && p2.getCreatedAt() == null) return 0;
            if (p1.getCreatedAt() == null) return 1;
            if (p2.getCreatedAt() == null) return -1;
            return p2.getCreatedAt().compareTo(p1.getCreatedAt());
        });
        
        // Statistiques
        Map<String, Object> stats = new HashMap<>();
        List<ProformaFournisseur> allProformas = proformaRepository.findAll();
        stats.put("total", allProformas.size());
        stats.put("moinsDisant", allProformas.stream().filter(p -> Boolean.TRUE.equals(p.getEstMoinsDisant())).count());
        stats.put("selectionnes", allProformas.stream().filter(p -> Boolean.TRUE.equals(p.getEstSelectionne())).count());
        
        model.addAttribute("proformas", proformas);
        model.addAttribute("stats", stats);
        model.addAttribute("fournisseurs", fournisseurRepository.findAll());
        model.addAttribute("currentPage", "achats-proformas");
        
        return "proformas/list-global";
    }

    /**
     * Détails d'un proforma (redirection vers le contexte consultation)
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ACHETEUR', 'RESP_ACHAT', 'DIRECTEUR_ACHATS', 'DIRECTEUR_FINANCIER', 'DIRECTEUR_GENERAL', 'ADMIN')")
    public String details(@PathVariable Long id) {
        ProformaFournisseur proforma = proformaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Proforma non trouvé"));
        
        return "redirect:/consultations-proforma/" + proforma.getConsultation().getIdConsultation() 
                + "/proformas/" + proforma.getIdProforma();
    }
}
