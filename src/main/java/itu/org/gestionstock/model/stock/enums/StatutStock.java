package itu.org.gestionstock.model.stock.enums;

/**
 * Statuts possibles d'une ligne de stock
 */
public enum StatutStock {
    DISPONIBLE("Disponible"),
    RESERVE("Réservé"),
    BLOQUE("Bloqué"),
    EN_TRANSIT("En transit"),
    QUARANTAINE("En quarantaine");

    private final String libelle;

    StatutStock(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}
