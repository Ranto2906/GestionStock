package itu.org.gestionstock.service.achat;

import itu.org.gestionstock.model.achat.*;
import itu.org.gestionstock.model.auth.Utilisateur;
import itu.org.gestionstock.model.fournisseur.Fournisseur;
import itu.org.gestionstock.repository.achat.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Service de gestion des consultations et pro-forma fournisseurs
 * Gère la comparaison multi-fournisseurs et la sélection du moins-disant
 */
@Service
@RequiredArgsConstructor
public class ConsultationProformaService {

    private final ConsultationProformaRepository consultationRepository;
    private final ProformaFournisseurRepository proformaRepository;

    /**
     * Crée une nouvelle consultation pour une DA
     */
    @Transactional
    public ConsultationProforma creerConsultation(
            DemandeAchat demandeAchat,
            String objet,
            LocalDate dateLimiteReponse,
            Utilisateur createur) {

        String numeroConsultation = generateNumeroConsultation();

        ConsultationProforma consultation = ConsultationProforma.builder()
                .numeroConsultation(numeroConsultation)
                .objet(objet)
                .dateConsultation(LocalDate.now())
                .dateLimiteReponse(dateLimiteReponse)
                .statut("EN_COURS")
                .critereSelection("MOINS_DISANT")
                .demandeAchat(demandeAchat)
                .createur(createur)
                .build();

        return consultationRepository.save(consultation);
    }

    /**
     * Enregistre un pro-forma fournisseur
     */
    @Transactional
    public ProformaFournisseur enregistrerProforma(
            ConsultationProforma consultation,
            Fournisseur fournisseur,
            String numeroProforma,
            LocalDate dateValidite,
            Integer delaiLivraison,
            String conditionsPaiement,
            BigDecimal montantHt,
            BigDecimal montantTva,
            BigDecimal montantTtc,
            String devise,
            Utilisateur saisiPar) {

        String referenceInterne = generateReferenceInterne();

        ProformaFournisseur proforma = ProformaFournisseur.builder()
                .numeroProforma(numeroProforma)
                .referenceInterne(referenceInterne)
                .dateProforma(LocalDate.now())
                .dateValidite(dateValidite)
                .delaiLivraisonJours(delaiLivraison)
                .conditionsPaiement(conditionsPaiement)
                .montantHt(montantHt)
                .montantTva(montantTva)
                .montantTtc(montantTtc)
                .devise(devise)
                .statut("RECU")
                .consultation(consultation)
                .fournisseur(fournisseur)
                .saisiPar(saisiPar)
                .build();

        proforma = proformaRepository.save(proforma);

        // Mise à jour du compteur de réponses
        consultation.setNbReponsesRecues(consultation.getNbReponsesRecues() + 1);
        consultationRepository.save(consultation);

        // Recalculer les rangs
        recalculerRangs(consultation.getIdConsultation());

        return proforma;
    }

    /**
     * Recalcule les rangs des pro-forma selon le prix
     */
    @Transactional
    public void recalculerRangs(Long consultationId) {
        List<ProformaFournisseur> proformas = proformaRepository
                .findByConsultationOrderByMontant(consultationId);

        int rang = 1;

        for (ProformaFournisseur p : proformas) {
            p.setRangPrix(rang);
            p.setEstMoinsDisant(rang == 1);
            proformaRepository.save(p);
            rang++;
        }
    }

    /**
     * Sélectionne un pro-forma (avec validation si non moins-disant)
     */
    @Transactional
    public ProformaFournisseur selectionnerProforma(
            Long proformaId,
            String motifSelection,
            Utilisateur validateur) throws IllegalStateException {

        ProformaFournisseur proforma = proformaRepository.findById(proformaId)
                .orElseThrow(() -> new IllegalArgumentException("Pro-forma non trouvé"));

        // Vérifier si justification requise
        if (!Boolean.TRUE.equals(proforma.getEstMoinsDisant())) {
            if (motifSelection == null || motifSelection.trim().isEmpty()) {
                throw new IllegalStateException(
                        "Justification obligatoire pour sélectionner un fournisseur non moins-disant");
            }
            // Nécessite validation du responsable achats
            proforma.getConsultation().setValidateurSelection(validateur);
        }

        // Désélectionner les autres pro-forma
        List<ProformaFournisseur> autres = proformaRepository
                .findByConsultationIdConsultation(proforma.getConsultation().getIdConsultation());
        for (ProformaFournisseur autre : autres) {
            if (!autre.getIdProforma().equals(proformaId)) {
                autre.setEstSelectionne(false);
                autre.setStatut("REJETE");
                proformaRepository.save(autre);
            }
        }

        // Sélectionner ce pro-forma
        proforma.setEstSelectionne(true);
        proforma.setMotifSelection(motifSelection);
        proforma.setStatut("SELECTIONNE");

        // Clôturer la consultation
        ConsultationProforma consultation = proforma.getConsultation();
        consultation.setStatut("CLOTUREE");
        consultation.setClosedAt(LocalDateTime.now());
        if (!Boolean.TRUE.equals(proforma.getEstMoinsDisant())) {
            consultation.setCritereSelection("AUTRE");
            consultation.setSelectionJustification(motifSelection);
        }
        consultationRepository.save(consultation);

        return proformaRepository.save(proforma);
    }

    /**
     * Calcule l'écart de prix par rapport au moins-disant
     */
    public BigDecimal calculerEcartPrix(Long proformaId) {
        ProformaFournisseur proforma = proformaRepository.findById(proformaId)
                .orElseThrow(() -> new IllegalArgumentException("Pro-forma non trouvé"));

        Optional<ProformaFournisseur> moinsDisant = proformaRepository
                .findMoinsDisant(proforma.getConsultation().getIdConsultation());

        if (moinsDisant.isEmpty() || proforma.getMontantTtc() == null) {
            return BigDecimal.ZERO;
        }

        BigDecimal montantMin = moinsDisant.get().getMontantTtc();
        if (montantMin.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }

        return proforma.getMontantTtc()
                .subtract(montantMin)
                .multiply(BigDecimal.valueOf(100))
                .divide(montantMin, 2, RoundingMode.HALF_UP);
    }

    /**
     * Récupère les pro-forma d'une consultation triés par prix
     */
    public List<ProformaFournisseur> getProformasParPrix(Long consultationId) {
        return proformaRepository.findByConsultationOrderByMontant(consultationId);
    }

    /**
     * Génère un numéro de consultation unique
     */
    private String generateNumeroConsultation() {
        return "CONS-" + System.currentTimeMillis();
    }

    /**
     * Génère une référence interne unique
     */
    private String generateReferenceInterne() {
        return "PF-" + System.currentTimeMillis();
    }

    public Optional<ConsultationProforma> findById(Long id) {
        return consultationRepository.findById(id);
    }

    public List<ConsultationProforma> findByStatut(String statut) {
        return consultationRepository.findByStatut(statut);
    }

    public List<ConsultationProforma> findByDemandeAchat(Long demandeAchatId) {
        return consultationRepository.findByDemandeAchatIdDemandeAchat(demandeAchatId);
    }
}
