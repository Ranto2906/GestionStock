package itu.org.gestionstock.model.stock.enums;

/**
 * Méthodes de valorisation du stock
 * Selon le cahier des charges : FIFO / CUMP (CMUP) / LIFO
 * La méthode est définie au niveau de la famille d'article
 */
public enum MethodeValorisation {
    /**
     * First In First Out (Premier Entré Premier Sorti)
     * Les articles les plus anciens sont sortis en premier
     * Utilisé par défaut pour les articles périssables
     */
    FIFO("FIFO", "Premier Entré Premier Sorti"),

    /**
     * Last In First Out (Dernier Entré Premier Sorti)
     * Les articles les plus récents sont sortis en premier
     */
    LIFO("LIFO", "Dernier Entré Premier Sorti"),

    /**
     * Coût Moyen Unitaire Pondéré (ou CUMP)
     * Le coût est calculé comme la moyenne pondérée des coûts d'entrée
     */
    CMUP("CMUP", "Coût Moyen Unitaire Pondéré"),

    /**
     * First Expired First Out
     * Les articles avec la date de péremption la plus proche sont sortis en premier
     * Recommandé pour les produits périssables selon le cahier des charges
     */
    FEFO("FEFO", "First Expired First Out");

    private final String code;
    private final String libelle;

    MethodeValorisation(String code, String libelle) {
        this.code = code;
        this.libelle = libelle;
    }

    public String getCode() {
        return code;
    }

    public String getLibelle() {
        return libelle;
    }

    public static MethodeValorisation fromCode(String code) {
        if (code == null) {
            return FIFO; // Par défaut
        }
        // Alias: CUMP et CMUP sont équivalents
        if (code.equalsIgnoreCase("CUMP") || code.equalsIgnoreCase("CMUP")) {
            return CMUP;
        }
        for (MethodeValorisation m : values()) {
            if (m.code.equalsIgnoreCase(code)) {
                return m;
            }
        }
        return FIFO;
    }
}
