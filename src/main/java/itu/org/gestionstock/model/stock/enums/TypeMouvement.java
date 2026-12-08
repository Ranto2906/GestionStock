package itu.org.gestionstock.model.stock.enums;

/**
 * Types de mouvements de stock possibles
 * Selon le cahier des charges :
 * - Entrée : réception fournisseur, retour client, ajustement positif,
 * transfert entrant
 * - Sortie : livraison client, consommation interne, rebut, ajustement négatif,
 * transfert sortant
 */
public enum TypeMouvement {
    // Mouvements d'entrée
    RECEPTION_FOURNISSEUR("Réception fournisseur", "E"),
    RETOUR_CLIENT("Retour client", "E"),
    AJUSTEMENT_POSITIF("Ajustement positif", "E"),
    TRANSFERT_ENTRANT("Transfert entrant", "E"),
    STOCK_INITIAL("Stock initial", "E"),
    PRODUCTION_ENTREE("Entrée production", "E"),

    // Mouvements de sortie
    LIVRAISON_CLIENT("Livraison client", "S"),
    CONSOMMATION_INTERNE("Consommation interne", "S"),
    REBUT("Rebut/Destruction", "S"),
    AJUSTEMENT_NEGATIF("Ajustement négatif", "S"),
    TRANSFERT_SORTANT("Transfert sortant", "S"),
    PERTE("Perte", "S"),
    ECART_INVENTAIRE("Écart inventaire", "S");

    private final String libelle;
    private final String sens; // E = Entrée, S = Sortie

    TypeMouvement(String libelle, String sens) {
        this.libelle = libelle;
        this.sens = sens;
    }

    public String getLibelle() {
        return libelle;
    }

    public String getSens() {
        return sens;
    }

    public boolean isEntree() {
        return "E".equals(sens);
    }

    public boolean isSortie() {
        return "S".equals(sens);
    }
}
