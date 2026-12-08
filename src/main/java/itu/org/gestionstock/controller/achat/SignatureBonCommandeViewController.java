package itu.org.gestionstock.controller.achat;

import itu.org.gestionstock.model.achat.SignatureBonCommande;
import itu.org.gestionstock.repository.achat.SignatureBonCommandeRepository;
import itu.org.gestionstock.repository.achat.BonCommandeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Contrôleur MVC pour les Signatures de Bons de Commande
 * Gère les vues Thymeleaf
 */
@Controller
@RequestMapping("/signatures-bc")
@RequiredArgsConstructor
public class SignatureBonCommandeViewController {

        private final SignatureBonCommandeRepository signatureRepository;
        private final BonCommandeRepository bonCommandeRepository;

        /**
         * Liste des signatures BC avec filtres
         */
        @GetMapping
        @PreAuthorize("hasAnyRole('RESP_ACHAT', 'DIRECTEUR_FINANCIER', 'DIRECTEUR_GENERAL', 'ADMIN')")
        public String list(
                        @RequestParam(required = false) String typeSignature,
                        @RequestParam(required = false) Long bonCommandeId,
                        Model model) {

                List<SignatureBonCommande> signatures = signatureRepository.findAll();

                // Appliquer les filtres
                if (typeSignature != null && !typeSignature.isEmpty()) {
                        signatures = signatures.stream()
                                        .filter(s -> typeSignature.equals(s.getTypeSignature()))
                                        .collect(Collectors.toList());
                }
                if (bonCommandeId != null) {
                        signatures = signatures.stream()
                                        .filter(s -> s.getBonCommande() != null &&
                                                        s.getBonCommande().getIdBonCommande().equals(bonCommandeId))
                                        .collect(Collectors.toList());
                }

                // Statistiques
                Map<String, Object> stats = new HashMap<>();
                List<SignatureBonCommande> allSignatures = signatureRepository.findAll();
                stats.put("total", allSignatures.size());
                stats.put("approbations", allSignatures.stream()
                                .filter(s -> "APPROBATION".equals(s.getTypeSignature())).count());
                stats.put("coSignatures", allSignatures.stream()
                                .filter(s -> "CO_SIGNATURE".equals(s.getTypeSignature())).count());
                stats.put("validations", allSignatures.stream()
                                .filter(s -> "VALIDATION_FINALE".equals(s.getTypeSignature())).count());

                model.addAttribute("signatures", signatures);
                model.addAttribute("stats", stats);
                model.addAttribute("bonsCommande", bonCommandeRepository.findAll());

                return "signatures-bc/list";
        }
}
