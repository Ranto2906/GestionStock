package itu.org.gestionstock.service.achat;

import itu.org.gestionstock.model.achat.BlocageFacture;
import itu.org.gestionstock.model.finance.FactureFournisseur;
import itu.org.gestionstock.model.auth.Utilisateur;
import itu.org.gestionstock.repository.achat.BlocageFactureRepository;
import itu.org.gestionstock.repository.finance.FactureFournisseurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Service de gestion des blocages de factures fournisseur
 */
@Service
@RequiredArgsConstructor
public class BlocageFactureService {

    private final BlocageFactureRepository blocageRepository;
    private final FactureFournisseurRepository factureRepository;

    // Types de blocage
    public static final String TYPE_ECART_RAPPROCHEMENT = "ECART_RAPPROCHEMENT";
    public static final String TYPE_LITIGE_QUALITE = "LITIGE_QUALITE";
    public static final String TYPE_DOCUMENT_MANQUANT = "DOCUMENT_MANQUANT";
    public static final String TYPE_VERIFICATION_COMPTABLE = "VERIFICATION_COMPTABLE";
    public static final String TYPE_BLOCAGE_MANUEL = "BLOCAGE_MANUEL";

    /**
     * Bloque une facture
     */
    @Transactional
    public BlocageFacture bloquerFacture(
            Long factureId,
            String typeBlocage,
            String motif,
            Utilisateur bloqueur) {
        
        FactureFournisseur facture = factureRepository.findById(factureId)
            .orElseThrow(() -> new IllegalArgumentException("Facture non trouvée"));
        
        // Vérifier que la facture n'est pas déjà bloquée pour le même motif
        if (blocageRepository.existsBlocageActif(factureId, typeBlocage)) {
            throw new IllegalStateException(
                "Un blocage de type " + typeBlocage + " existe déjà pour cette facture");
        }
        
        BlocageFacture blocage = BlocageFacture.builder()
            .factureFournisseur(facture)
            .typeBlocage(typeBlocage)
            .motif(motif)
            .dateBlocage(LocalDateTime.now())
            .statut("ACTIF")
            .bloqueParSysteme(bloqueur == null)
            .build();
        
        blocage = blocageRepository.save(blocage);
        
        // Mettre à jour le statut de la facture
        facture.setStatut("BLOQUEE");
        factureRepository.save(facture);
        
        return blocage;
    }

    /**
     * Lève un blocage spécifique
     */
    @Transactional
    public BlocageFacture leverBlocage(
            Long blocageId,
            Utilisateur debloqueur,
            String commentaire) {
        
        BlocageFacture blocage = blocageRepository.findById(blocageId)
            .orElseThrow(() -> new IllegalArgumentException("Blocage non trouvé"));
        
        if (!"ACTIF".equals(blocage.getStatut())) {
            throw new IllegalStateException("Le blocage n'est plus actif");
        }
        
        blocage.setStatut("LEVE");
        blocage.setDateLevee(LocalDateTime.now());
        blocage.setLevePar(debloqueur);
        blocage.setCommentaireLevee(commentaire);
        
        blocage = blocageRepository.save(blocage);
        
        // Vérifier s'il reste d'autres blocages actifs
        FactureFournisseur facture = blocage.getFactureFournisseur();
        if (!blocageRepository.existsBlocageActifPourFacture(facture.getIdFactureFournisseur())) {
            facture.setStatut("DEBLOQUEE");
            factureRepository.save(facture);
        }
        
        return blocage;
    }

    /**
     * Lève tous les blocages d'une facture
     */
    @Transactional
    public void leverTousBlocages(
            Long factureId,
            Utilisateur debloqueur,
            String commentaire) {
        
        List<BlocageFacture> blocagesActifs = blocageRepository.findBlocagesActifsByFacture(factureId);
        
        for (BlocageFacture blocage : blocagesActifs) {
            blocage.setStatut("LEVE");
            blocage.setDateLevee(LocalDateTime.now());
            blocage.setLevePar(debloqueur);
            blocage.setCommentaireLevee(commentaire);
            blocageRepository.save(blocage);
        }
        
        FactureFournisseur facture = factureRepository.findById(factureId)
            .orElseThrow(() -> new IllegalArgumentException("Facture non trouvée"));
        facture.setStatut("DEBLOQUEE");
        factureRepository.save(facture);
    }

    /**
     * Récupère tous les blocages actifs
     */
    public List<BlocageFacture> getBlocagesActifs() {
        return blocageRepository.findByStatut("ACTIF");
    }

    /**
     * Récupère les blocages actifs d'une facture
     */
    public List<BlocageFacture> getBlocagesActifsFacture(Long factureId) {
        return blocageRepository.findBlocagesActifsByFacture(factureId);
    }

    /**
     * Récupère l'historique des blocages d'une facture
     */
    public List<BlocageFacture> getHistoriqueBlocagesFacture(Long factureId) {
        return blocageRepository.findByFactureId(factureId);
    }

    /**
     * Récupère les blocages par type
     */
    public List<BlocageFacture> getBlocagesParType(String typeBlocage) {
        return blocageRepository.findByTypeBlocageAndStatut(typeBlocage, "ACTIF");
    }

    /**
     * Calcule le montant total bloqué
     */
    public BigDecimal getMontantTotalBloque() {
        return blocageRepository.sumMontantBlocagesActifs();
    }

    /**
     * Vérifie si une facture est bloquée
     */
    public boolean estBloquee(Long factureId) {
        return blocageRepository.existsBlocageActifPourFacture(factureId);
    }
}
