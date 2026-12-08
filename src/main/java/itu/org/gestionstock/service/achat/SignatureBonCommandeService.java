package itu.org.gestionstock.service.achat;

import itu.org.gestionstock.model.achat.BonCommande;
import itu.org.gestionstock.model.achat.SignatureBonCommande;
import itu.org.gestionstock.model.auth.Utilisateur;
import itu.org.gestionstock.repository.achat.SignatureBonCommandeRepository;
import itu.org.gestionstock.repository.achat.BonCommandeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Service de gestion des signatures des Bons de Commande
 * Implémente la double signature obligatoire (DG, DAF)
 */
@Service
@RequiredArgsConstructor
public class SignatureBonCommandeService {

    private final SignatureBonCommandeRepository signatureRepository;
    private final BonCommandeRepository bonCommandeRepository;

    // Types de signature
    public static final String TYPE_SIGNATURE_DG = "DIRECTEUR_GENERAL";
    public static final String TYPE_SIGNATURE_DAF = "DIRECTEUR_FINANCIER";

    // Seuil pour signature DG obligatoire (en MGA)
    public static final BigDecimal SEUIL_SIGNATURE_DG = new BigDecimal("5000000");

    /**
     * Récupère les signatures requises pour un BC
     */
    public List<String> getSignaturesRequises(BonCommande bonCommande) {
        if (bonCommande.getMontantTotal() != null && 
            bonCommande.getMontantTotal().compareTo(SEUIL_SIGNATURE_DG) >= 0) {
            return List.of(TYPE_SIGNATURE_DAF, TYPE_SIGNATURE_DG);
        }
        return List.of(TYPE_SIGNATURE_DAF);
    }

    /**
     * Signe un Bon de Commande
     */
    @Transactional
    public SignatureBonCommande signerBonCommande(
            Long bonCommandeId,
            Utilisateur signataire,
            String typeSignature,
            String commentaire,
            String adresseIp) {
        
        BonCommande bonCommande = bonCommandeRepository.findById(bonCommandeId)
            .orElseThrow(() -> new IllegalArgumentException("Bon de commande non trouvé"));
        
        // Compter les signatures existantes
        List<SignatureBonCommande> signaturesExistantes = 
            signatureRepository.findByBonCommandeIdBonCommande(bonCommandeId);
        
        // Vérifier que cette signature n'existe pas déjà
        boolean dejaSigneParType = signaturesExistantes.stream()
            .anyMatch(s -> typeSignature.equals(s.getTypeSignature()));
        
        if (dejaSigneParType) {
            throw new IllegalStateException(
                "La signature " + typeSignature + " existe déjà pour ce BC");
        }
        
        // Créer la signature
        int ordreSignature = signaturesExistantes.size() + 1;
        
        SignatureBonCommande signature = SignatureBonCommande.builder()
            .bonCommande(bonCommande)
            .signataire(signataire)
            .typeSignature(typeSignature)
            .dateSignature(LocalDateTime.now())
            .commentaire(commentaire)
            .ipAddress(adresseIp)
            .ordreSignature(ordreSignature)
            .build();
        
        signature = signatureRepository.save(signature);
        
        // Vérifier si toutes les signatures requises sont obtenues
        if (toutesSignaturesObtenues(bonCommande)) {
            bonCommande.setStatut("SIGNE");
            bonCommandeRepository.save(bonCommande);
        }
        
        return signature;
    }

    /**
     * Vérifie si toutes les signatures requises sont obtenues
     */
    public boolean toutesSignaturesObtenues(BonCommande bonCommande) {
        List<String> signaturesRequises = getSignaturesRequises(bonCommande);
        List<SignatureBonCommande> signatures = 
            signatureRepository.findByBonCommandeIdBonCommande(bonCommande.getIdBonCommande());
        
        for (String typeSignature : signaturesRequises) {
            boolean found = signatures.stream()
                .anyMatch(s -> typeSignature.equals(s.getTypeSignature()));
            if (!found) {
                return false;
            }
        }
        
        return true;
    }

    /**
     * Récupère les signatures d'un BC
     */
    public List<SignatureBonCommande> getSignaturesBonCommande(Long bonCommandeId) {
        return signatureRepository.findByBonCommandeIdBonCommande(bonCommandeId);
    }
}
