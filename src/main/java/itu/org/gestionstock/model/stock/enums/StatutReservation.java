package itu.org.gestionstock.model.stock.enums;

/**
 * Statuts possibles pour une réservation de stock
 */
public enum StatutReservation {
    ACTIVE("Réservation active"),
    CONFIRMEE("Réservation confirmée"),
    LIBEREE("Stock libéré"),
    CONSOMMEE("Réservation consommée par sortie"),
    EXPIREE("Réservation expirée"),
    ANNULEE("Réservation annulée");

    private final String libelle;

    StatutReservation(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}
