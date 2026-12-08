package itu.org.gestionstock.service.stock;

import itu.org.gestionstock.model.stock.ControleMouvementRetrodate;
import itu.org.gestionstock.model.stock.MouvementStock;
import itu.org.gestionstock.model.auth.Utilisateur;
import itu.org.gestionstock.repository.stock.ControleMouvementRetrodateRepository;
import itu.org.gestionstock.repository.stock.ValorisationStockRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Service de contrôle des mouvements rétrodatés
 * Gère les autorisations pour les mouvements hors période courante
 * et les mouvements sur périodes clôturées
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class ControleMouvementRetrodateService {

    private final ControleMouvementRetrodateRepository controleRepository;
    private final ValorisationStockRepository valorisationStockRepository;

    @Value("${stock.mouvement.jours-retrodate-autorises:7}")
    private int joursRetrodateAutorises;

    @Value("${stock.mouvement.approbation-periode-cloturee:true}")
    private boolean approbationPeriodeCloturee;

    /**
     * Vérifie si un mouvement à une date donnée nécessite un contrôle
     */
    public boolean necessiteControle(LocalDate dateMouvement) {
        LocalDate aujourdhui = LocalDate.now();

        // Vérifier si la date est dans le passé au-delà de la limite
        if (dateMouvement.isBefore(aujourdhui.minusDays(joursRetrodateAutorises))) {
            return true;
        }

        // Vérifier si la période est clôturée
        if (approbationPeriodeCloturee && isPeriodeCloturee(dateMouvement)) {
            return true;
        }

        return false;
    }

    /**
     * Vérifie si la période contenant la date est clôturée
     */
    public boolean isPeriodeCloturee(LocalDate date) {
        int mois = date.getMonthValue();
        int annee = date.getYear();
        String periode = String.format("%02d/%d", mois, annee);
        return valorisationStockRepository.isPeriodeCloturee(periode);
    }

    /**
     * Crée une demande de mouvement rétrodaté
     */
    public ControleMouvementRetrodate creerDemande(
            LocalDate dateMouvementDemandee,
            Utilisateur demandeur,
            String justification,
            BigDecimal impactValeur) {

        int mois = dateMouvementDemandee.getMonthValue();
        int annee = dateMouvementDemandee.getYear();
        boolean periodeCloturee = isPeriodeCloturee(dateMouvementDemandee);

        ControleMouvementRetrodate controle = ControleMouvementRetrodate.builder()
                .dateMouvementDemandee(dateMouvementDemandee)
                .moisConcerne(mois)
                .anneeConcernee(annee)
                .periodeCloturee(periodeCloturee)
                .demandeur(demandeur)
                .justification(justification)
                .impactValeurStock(impactValeur)
                .statut("EN_ATTENTE")
                .build();

        log.info("Demande de mouvement rétrodaté créée: date={}, demandeur={}, périodeCloturée={}",
                dateMouvementDemandee, demandeur.getUsername(), periodeCloturee);

        return controleRepository.save(controle);
    }

    /**
     * Associe un mouvement de stock à une demande de contrôle
     */
    public void associerMouvement(Long controleId, MouvementStock mouvement) {
        ControleMouvementRetrodate controle = controleRepository.findById(controleId)
                .orElseThrow(() -> new RuntimeException("Contrôle non trouvé: " + controleId));

        controle.setMouvementStock(mouvement);
        controleRepository.save(controle);
    }

    /**
     * Approuve une demande de mouvement rétrodaté
     */
    public ControleMouvementRetrodate approuver(Long controleId, Utilisateur validateur, String commentaire) {
        ControleMouvementRetrodate controle = controleRepository.findById(controleId)
                .orElseThrow(() -> new RuntimeException("Contrôle non trouvé: " + controleId));

        if (!"EN_ATTENTE".equals(controle.getStatut())) {
            throw new RuntimeException("Cette demande a déjà été traitée");
        }

        controle.approuver(validateur, commentaire);

        log.info("Mouvement rétrodaté approuvé: id={}, validateur={}", controleId, validateur.getUsername());

        return controleRepository.save(controle);
    }

    /**
     * Rejette une demande de mouvement rétrodaté
     */
    public ControleMouvementRetrodate rejeter(Long controleId, Utilisateur validateur, String motif) {
        ControleMouvementRetrodate controle = controleRepository.findById(controleId)
                .orElseThrow(() -> new RuntimeException("Contrôle non trouvé: " + controleId));

        if (!"EN_ATTENTE".equals(controle.getStatut())) {
            throw new RuntimeException("Cette demande a déjà été traitée");
        }

        controle.rejeter(validateur, motif);

        log.info("Mouvement rétrodaté rejeté: id={}, validateur={}, motif={}",
                controleId, validateur.getUsername(), motif);

        return controleRepository.save(controle);
    }

    /**
     * Vérifie si un mouvement peut être enregistré
     * Lance une exception si approbation requise
     */
    public void verifierAutorisationMouvement(LocalDate dateMouvement, Utilisateur utilisateur) {
        if (!necessiteControle(dateMouvement)) {
            return; // Mouvement autorisé
        }

        // Vérifier les droits de l'utilisateur
        boolean peutForcer = utilisateur.getUtilisateurRoles() != null &&
                utilisateur.getUtilisateurRoles().stream()
                        .anyMatch(ur -> {
                            String codeRole = ur.getRole() != null ? ur.getRole().getCodeRole() : null;
                            return "ADMIN".equals(codeRole) ||
                                    "DIRECTEUR_FINANCIER".equals(codeRole) ||
                                    "RESP_STOCK".equals(codeRole);
                        });

        if (!peutForcer) {
            if (isPeriodeCloturee(dateMouvement)) {
                throw new RuntimeException(
                        "Mouvement sur période clôturée. Approbation requise par un responsable.");
            } else {
                throw new RuntimeException(String.format(
                        "Mouvement rétrodaté au-delà de %d jours. Approbation requise.",
                        joursRetrodateAutorises));
            }
        }
    }

    /**
     * Enregistre un mouvement avec contrôle de rétrodatage
     * 
     * @return true si mouvement autorisé, false si en attente d'approbation
     */
    public boolean controlerEtEnregistrer(
            LocalDate dateMouvement,
            Utilisateur utilisateur,
            String justification,
            BigDecimal impactValeur) {

        if (!necessiteControle(dateMouvement)) {
            return true; // Mouvement autorisé directement
        }

        // Vérifier si l'utilisateur a les droits de forcer
        boolean peutForcer = utilisateur.getUtilisateurRoles() != null &&
                utilisateur.getUtilisateurRoles().stream()
                        .anyMatch(ur -> {
                            String codeRole = ur.getRole() != null ? ur.getRole().getCodeRole() : null;
                            return "ADMIN".equals(codeRole) ||
                                    "DIRECTEUR_FINANCIER".equals(codeRole) ||
                                    "RESP_STOCK".equals(codeRole);
                        });

        if (peutForcer) {
            log.info("Mouvement rétrodaté forcé par utilisateur autorisé: {}", utilisateur.getUsername());
            return true;
        }

        // Créer une demande d'approbation
        creerDemande(dateMouvement, utilisateur, justification, impactValeur);
        return false;
    }

    // ==================== MÉTHODES DE RECHERCHE ====================

    public List<ControleMouvementRetrodate> getDemandesEnAttente() {
        return controleRepository.findByStatutOrderByCreatedAtDesc("EN_ATTENTE");
    }

    public List<ControleMouvementRetrodate> getDemandesPeriodeCloturee() {
        return controleRepository.findDemandesPeriodeCloturee();
    }

    public List<ControleMouvementRetrodate> getDemandesUtilisateur(Long utilisateurId) {
        return controleRepository.findByDemandeurIdUtilisateurOrderByCreatedAtDesc(utilisateurId);
    }

    public Optional<ControleMouvementRetrodate> findById(Long id) {
        return controleRepository.findById(id);
    }

    public Long countDemandesEnAttente() {
        return controleRepository.countByStatut("EN_ATTENTE");
    }

    public List<ControleMouvementRetrodate> getDemandesByPeriode(Integer mois, Integer annee) {
        return controleRepository.findByMoisConcerneAndAnneeConcernee(mois, annee);
    }
}
