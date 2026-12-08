package itu.org.gestionstock.model.stock.enums;

/**
 * Statuts possibles d'un lot d'article
 * Permet le blocage automatique si lot expiré / non conforme selon le cahier
 * des charges
 */
public enum StatutLot {
    ACTIF("Actif", true),
    BLOQUE("Bloqué", false),
    QUARANTAINE("En quarantaine", false),
    EXPIRE("Expiré", false),
    NON_CONFORME("Non conforme", false),
    RESERVE("Réservé", true),
    EPUISE("Épuisé", false);

    private final String libelle;
    private final boolean disponible;

    StatutLot(String libelle, boolean disponible) {
        this.libelle = libelle;
        this.disponible = disponible;
    }

    public String getLibelle() {
        return libelle;
    }

    public boolean isDisponible() {
        return disponible;
    }
}
