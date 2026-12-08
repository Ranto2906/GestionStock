-- =====================================================
-- Migration complémentaire - Écarts et Contrôle Mouvements
-- Gestion des écarts de valorisation et mouvements rétrodatés
-- =====================================================

-- =====================================================
-- Table: ecart_valorisation
-- Suivi des écarts entre méthodes de valorisation
-- =====================================================
CREATE TABLE IF NOT EXISTS ecart_valorisation (
    id_ecart_valorisation BIGSERIAL PRIMARY KEY,
    id_article BIGINT NOT NULL,
    id_depot BIGINT,

-- Période de calcul
date_calcul DATE NOT NULL DEFAULT CURRENT_DATE,
mois INTEGER NOT NULL,
annee INTEGER NOT NULL,

-- Quantité en stock
quantite_stock DECIMAL(15, 4) NOT NULL,

-- Valorisations
valeur_fifo DECIMAL(18, 2),
valeur_lifo DECIMAL(18, 2),
valeur_cmup DECIMAL(18, 2),

-- Écarts calculés
ecart_fifo_cmup DECIMAL(18, 2),
ecart_lifo_cmup DECIMAL(18, 2),
ecart_fifo_lifo DECIMAL(18, 2),

-- Pourcentages d'écart
pct_ecart_fifo_cmup DECIMAL(8, 4),
pct_ecart_lifo_cmup DECIMAL(8, 4),

-- Coûts unitaires
cout_fifo DECIMAL(15, 4),
cout_lifo DECIMAL(15, 4),
cout_cmup DECIMAL(15, 4),

-- Variation par rapport à la période précédente
variation_cout_cmup DECIMAL(15, 4),
pct_variation_cout DECIMAL(8, 4),

-- Indicateurs de marge
prix_vente_moyen DECIMAL(15, 4),
marge_brute_cmup DECIMAL(18, 2),
marge_brute_fifo DECIMAL(18, 2),
ecart_marge DECIMAL(18, 2),

-- Type de calcul
type_calcul VARCHAR(30) DEFAULT 'MENSUEL',

-- Référence clôture
id_valorisation_stock BIGINT,
id_utilisateur BIGINT,
created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

-- Contraintes
CONSTRAINT fk_ecart_article FOREIGN KEY (id_article) REFERENCES article(id_article),
    CONSTRAINT fk_ecart_depot FOREIGN KEY (id_depot) REFERENCES depot(id_depot),
    CONSTRAINT fk_ecart_valorisation FOREIGN KEY (id_valorisation_stock) REFERENCES valorisation_stock(id_valorisation),
    CONSTRAINT fk_ecart_utilisateur FOREIGN KEY (id_utilisateur) REFERENCES utilisateur(id_utilisateur)
);

-- Index pour performances
CREATE INDEX IF NOT EXISTS idx_ecart_article ON ecart_valorisation (id_article);

CREATE INDEX IF NOT EXISTS idx_ecart_periode ON ecart_valorisation (mois, annee);

CREATE INDEX IF NOT EXISTS idx_ecart_significatif ON ecart_valorisation (
    mois,
    annee,
    pct_ecart_fifo_cmup
);

COMMENT ON
TABLE ecart_valorisation IS 'Historique des écarts de valorisation entre méthodes FIFO/LIFO/CMUP';

-- =====================================================
-- Table: controle_mouvement_retrodate
-- Gestion des mouvements sur périodes passées/clôturées
-- =====================================================
CREATE TABLE IF NOT EXISTS controle_mouvement_retrodate (
    id_controle BIGSERIAL PRIMARY KEY,
    id_mouvement_stock BIGINT,

-- Dates
date_mouvement_demandee DATE NOT NULL,
date_saisie TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

-- Période concernée
mois_concerne INTEGER NOT NULL,
annee_concernee INTEGER NOT NULL,
periode_cloturee BOOLEAN DEFAULT FALSE,

-- Statut
statut VARCHAR(30) NOT NULL DEFAULT 'EN_ATTENTE',

-- Justification
justification TEXT, motif_rejet TEXT,

-- Impact valorisation
impact_valeur_stock DECIMAL(18, 2),
cmup_avant_ajustement DECIMAL(15, 4),
cmup_apres_ajustement DECIMAL(15, 4),

-- Utilisateurs
id_demandeur BIGINT NOT NULL,
id_validateur BIGINT,
date_validation TIMESTAMP,
created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

-- Contraintes
CONSTRAINT fk_ctrl_mouvement FOREIGN KEY (id_mouvement_stock) REFERENCES mouvement_stock(id_mouvement_stock),
    CONSTRAINT fk_ctrl_demandeur FOREIGN KEY (id_demandeur) REFERENCES utilisateur(id_utilisateur),
    CONSTRAINT fk_ctrl_validateur FOREIGN KEY (id_validateur) REFERENCES utilisateur(id_utilisateur),
    CONSTRAINT chk_ctrl_statut CHECK (statut IN ('EN_ATTENTE', 'APPROUVE', 'REJETE', 'ANNULE'))
);

-- Index pour performances
CREATE INDEX IF NOT EXISTS idx_ctrl_statut ON controle_mouvement_retrodate (statut);

CREATE INDEX IF NOT EXISTS idx_ctrl_periode ON controle_mouvement_retrodate (
    mois_concerne,
    annee_concernee
);

CREATE INDEX IF NOT EXISTS idx_ctrl_demandeur ON controle_mouvement_retrodate (id_demandeur);

COMMENT ON
TABLE controle_mouvement_retrodate IS 'Contrôle et approbation des mouvements rétrodatés ou sur périodes clôturées';

-- =====================================================
-- Mise à jour table reservation_stock
-- Ajout de colonnes pour allocation FIFO/FEFO
-- =====================================================
DO $$
BEGIN
    -- Ajouter colonne priorité si n'existe pas
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.columns 
        WHERE table_name = 'reservation_stock' AND column_name = 'priorite'
    ) THEN
        ALTER TABLE reservation_stock ADD COLUMN priorite INTEGER DEFAULT 2;
    END IF;
    
    -- Ajouter colonne méthode allocation
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.columns 
        WHERE table_name = 'reservation_stock' AND column_name = 'methode_allocation'
    ) THEN
        ALTER TABLE reservation_stock ADD COLUMN methode_allocation VARCHAR(10) DEFAULT 'FIFO';
    END IF;
    
    -- Ajouter colonne lot forcé
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.columns 
        WHERE table_name = 'reservation_stock' AND column_name = 'numero_lot_force'
    ) THEN
        ALTER TABLE reservation_stock ADD COLUMN numero_lot_force VARCHAR(100);
    END IF;
END $$;

-- =====================================================
-- Vue: v_ecarts_significatifs
-- Vue des écarts de valorisation significatifs (> 5%)
-- =====================================================
CREATE OR REPLACE VIEW v_ecarts_significatifs AS
SELECT
    e.id_ecart_valorisation,
    e.mois,
    e.annee,
    a.id_article,
    a.code_article,
    a.designation,
    d.nom AS nom_depot,
    e.quantite_stock,
    e.valeur_fifo,
    e.valeur_lifo,
    e.valeur_cmup,
    e.ecart_fifo_cmup,
    e.ecart_lifo_cmup,
    e.pct_ecart_fifo_cmup,
    e.pct_ecart_lifo_cmup,
    e.variation_cout_cmup,
    e.pct_variation_cout,
    CASE
        WHEN ABS(e.pct_ecart_fifo_cmup) < 2 THEN 'FAIBLE'
        WHEN ABS(e.pct_ecart_fifo_cmup) < 5 THEN 'MOYEN'
        ELSE 'ELEVE'
    END AS niveau_ecart
FROM
    ecart_valorisation e
    JOIN article a ON e.id_article = a.id_article
    LEFT JOIN depot d ON e.id_depot = d.id_depot
WHERE
    ABS(e.pct_ecart_fifo_cmup) > 2
ORDER BY ABS(e.pct_ecart_fifo_cmup) DESC;

COMMENT ON VIEW v_ecarts_significatifs IS 'Vue des écarts de valorisation significatifs (> 2%)';

-- =====================================================
-- Vue: v_variations_cout
-- Vue des variations de coût significatives
-- =====================================================
CREATE OR REPLACE VIEW v_variations_cout AS
SELECT
    e.id_ecart_valorisation,
    e.mois,
    e.annee,
    a.id_article,
    a.code_article,
    a.designation,
    e.cout_cmup AS cout_actuel,
    e.variation_cout_cmup AS variation,
    e.pct_variation_cout,
    CASE
        WHEN e.variation_cout_cmup > 0 THEN 'HAUSSE'
        WHEN e.variation_cout_cmup < 0 THEN 'BAISSE'
        ELSE 'STABLE'
    END AS sens
FROM
    ecart_valorisation e
    JOIN article a ON e.id_article = a.id_article
WHERE
    ABS(e.pct_variation_cout) > 10
ORDER BY ABS(e.pct_variation_cout) DESC;

COMMENT ON VIEW v_variations_cout IS 'Vue des variations de coût significatives (> 10%)';

-- =====================================================
-- Vue: v_demandes_retrodates_en_attente
-- Vue des demandes de mouvements rétrodatés en attente
-- =====================================================
CREATE OR REPLACE VIEW v_demandes_retrodates_en_attente AS
SELECT
    c.id_controle,
    c.date_mouvement_demandee,
    c.date_saisie,
    c.mois_concerne,
    c.annee_concernee,
    c.periode_cloturee,
    c.justification,
    c.impact_valeur_stock,
    u.nom AS demandeur_nom,
    u.email AS demandeur_email,
    CURRENT_DATE - c.date_mouvement_demandee AS jours_retard
FROM
    controle_mouvement_retrodate c
    JOIN utilisateur u ON c.id_demandeur = u.id_utilisateur
WHERE
    c.statut = 'EN_ATTENTE'
ORDER BY c.created_at DESC;

COMMENT ON VIEW v_demandes_retrodates_en_attente IS 'Vue des demandes de mouvements rétrodatés en attente d''approbation';

-- =====================================================
-- Fonction: verifier_periode_cloturee
-- Vérifie si une période est clôturée avant d'autoriser un mouvement
-- =====================================================
CREATE OR REPLACE FUNCTION verifier_periode_cloturee(p_date DATE)
RETURNS BOOLEAN AS $$
DECLARE
    v_mois INTEGER;
    v_annee INTEGER;
    v_cloturee BOOLEAN;
BEGIN
    v_mois := EXTRACT(MONTH FROM p_date);
    v_annee := EXTRACT(YEAR FROM p_date);
    
    SELECT EXISTS(
        SELECT 1 FROM valorisation_stock 
        WHERE mois = v_mois AND annee = v_annee AND est_cloture = TRUE
    ) INTO v_cloturee;
    
    RETURN v_cloturee;
END;
$$ LANGUAGE plpgsql;

COMMENT ON FUNCTION verifier_periode_cloturee IS 'Vérifie si la période contenant la date est clôturée';

-- =====================================================
-- Paramètres de configuration
-- =====================================================
CREATE TABLE IF NOT EXISTS parametrage_stock (
    id_parametrage SERIAL PRIMARY KEY,
    code VARCHAR(50) NOT NULL UNIQUE,
    valeur VARCHAR(200) NOT NULL,
    description TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Insérer les paramètres par défaut
INSERT INTO
    parametrage_stock (code, valeur, description)
VALUES (
        'JOURS_RETRODATE_AUTORISES',
        '7',
        'Nombre de jours de rétrodatage autorisés sans approbation'
    ),
    (
        'SEUIL_ECART_SIGNIFICATIF',
        '5.00',
        'Seuil (%) pour considérer un écart comme significatif'
    ),
    (
        'SEUIL_VARIATION_COUT',
        '10.00',
        'Seuil (%) pour alerter sur une variation de coût'
    ),
    (
        'DUREE_RESERVATION_DEFAUT',
        '7',
        'Durée par défaut des réservations (jours)'
    ),
    (
        'JOURS_ALERTE_PEREMPTION',
        '30',
        'Nombre de jours avant péremption pour alerte'
    ),
    (
        'AUTO_BLOQUER_LOTS_EXPIRES',
        'true',
        'Bloquer automatiquement les lots expirés'
    ),
    (
        'RESERVATION_COMMANDE_AUTO',
        'true',
        'Réserver automatiquement le stock à la validation commande'
    ) ON CONFLICT (code) DO NOTHING;

COMMENT ON
TABLE parametrage_stock IS 'Paramètres de configuration pour la gestion des stocks';

-- Log de la migration
DO $$
BEGIN
    RAISE NOTICE 'Migration écarts et contrôle mouvements terminée avec succès';
    RAISE NOTICE 'Tables créées: ecart_valorisation, controle_mouvement_retrodate, parametrage_stock';
    RAISE NOTICE 'Vues créées: v_ecarts_significatifs, v_variations_cout, v_demandes_retrodates_en_attente';
END $$;