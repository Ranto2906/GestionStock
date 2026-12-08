-- =====================================================
-- Migration Stock Valorisation
-- Module de gestion des stocks avec valorisation FIFO/LIFO/CMUP/FEFO
-- =====================================================

-- Table: stock_fifo
-- Gestion des lots pour valorisation FIFO/LIFO/FEFO
-- =====================================================
CREATE TABLE IF NOT EXISTS stock_fifo (
    id_stock_fifo BIGSERIAL PRIMARY KEY,
    id_article BIGINT NOT NULL,
    id_depot BIGINT NOT NULL,
    id_emplacement BIGINT,
    id_lot_article BIGINT,

-- Informations de quantité
quantite_initiale DECIMAL(15, 4) NOT NULL,
quantite_restante DECIMAL(15, 4) NOT NULL,

-- Informations de coût
cout_unitaire DECIMAL(15, 4) NOT NULL,

-- Dates pour FIFO/LIFO/FEFO
date_entree TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
date_peremption DATE,
ordre_fifo INTEGER NOT NULL,

-- Statut du lot
statut VARCHAR(20) NOT NULL DEFAULT 'ACTIF',

-- Traçabilité
id_mouvement_origine BIGINT,
date_creation TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
date_modification TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

-- Contraintes
CONSTRAINT fk_stock_fifo_article FOREIGN KEY (id_article) REFERENCES article(id_article),
    CONSTRAINT fk_stock_fifo_depot FOREIGN KEY (id_depot) REFERENCES depot(id_depot),
    CONSTRAINT fk_stock_fifo_emplacement FOREIGN KEY (id_emplacement) REFERENCES emplacement(id_emplacement),
    CONSTRAINT fk_stock_fifo_lot FOREIGN KEY (id_lot_article) REFERENCES lot_article(id_lot_article),
    CONSTRAINT chk_stock_fifo_quantite CHECK (quantite_restante >= 0),
    CONSTRAINT chk_stock_fifo_cout CHECK (cout_unitaire >= 0),
    CONSTRAINT chk_stock_fifo_statut CHECK (statut IN ('ACTIF', 'BLOQUE', 'QUARANTAINE', 'EXPIRE', 'NON_CONFORME', 'RESERVE', 'EPUISE'))
);

-- Index pour performances FIFO/LIFO/FEFO
CREATE INDEX IF NOT EXISTS idx_stock_fifo_article_depot ON stock_fifo (id_article, id_depot);

CREATE INDEX IF NOT EXISTS idx_stock_fifo_ordre ON stock_fifo (
    id_article,
    id_depot,
    ordre_fifo
);

CREATE INDEX IF NOT EXISTS idx_stock_fifo_peremption ON stock_fifo (date_peremption)
WHERE
    date_peremption IS NOT NULL;

CREATE INDEX IF NOT EXISTS idx_stock_fifo_statut ON stock_fifo (statut);

CREATE INDEX IF NOT EXISTS idx_stock_fifo_disponible ON stock_fifo (
    id_article,
    id_depot,
    statut,
    quantite_restante
)
WHERE
    quantite_restante > 0;

COMMENT ON
TABLE stock_fifo IS 'Table de gestion des lots pour valorisation FIFO/LIFO/FEFO';

COMMENT ON COLUMN stock_fifo.ordre_fifo IS 'Numéro d''ordre pour trier les entrées en FIFO (croissant) ou LIFO (décroissant)';

COMMENT ON COLUMN stock_fifo.statut IS 'Statut du lot: ACTIF, BLOQUE, QUARANTAINE, EXPIRE, NON_CONFORME, RESERVE, EPUISE';

-- =====================================================
-- Table: stock_cmup
-- Gestion du Coût Moyen Unitaire Pondéré par article/dépôt
-- =====================================================
CREATE TABLE IF NOT EXISTS stock_cmup (
    id_stock_cmup BIGSERIAL PRIMARY KEY,
    id_article BIGINT NOT NULL,
    id_depot BIGINT NOT NULL,

-- Stock et valorisation
quantite_stock DECIMAL(15, 4) NOT NULL DEFAULT 0,
cmup DECIMAL(15, 4) NOT NULL DEFAULT 0,
valeur_stock DECIMAL(18, 2) NOT NULL DEFAULT 0,

-- Métadonnées
date_dernier_calcul TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
date_creation TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
date_modification TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

-- Contraintes
CONSTRAINT fk_stock_cmup_article FOREIGN KEY (id_article) REFERENCES article(id_article),
    CONSTRAINT fk_stock_cmup_depot FOREIGN KEY (id_depot) REFERENCES depot(id_depot),
    CONSTRAINT uk_stock_cmup_article_depot UNIQUE (id_article, id_depot),
    CONSTRAINT chk_stock_cmup_quantite CHECK (quantite_stock >= 0),
    CONSTRAINT chk_stock_cmup_cmup CHECK (cmup >= 0)
);

CREATE INDEX IF NOT EXISTS idx_stock_cmup_article ON stock_cmup (id_article);

CREATE INDEX IF NOT EXISTS idx_stock_cmup_depot ON stock_cmup (id_depot);

COMMENT ON
TABLE stock_cmup IS 'Coût Moyen Unitaire Pondéré par article et dépôt';

COMMENT ON COLUMN stock_cmup.cmup IS 'Coût Moyen Unitaire Pondéré calculé après chaque entrée';

COMMENT ON COLUMN stock_cmup.valeur_stock IS 'Valeur totale du stock = quantite_stock * cmup';

-- =====================================================
-- Table: mouvement_stock_valorise
-- Enrichissement des mouvements avec données de valorisation
-- =====================================================
CREATE TABLE IF NOT EXISTS mouvement_stock_valorise (
    id_mouvement_valorise BIGSERIAL PRIMARY KEY,
    id_mouvement_stock BIGINT NOT NULL UNIQUE,
    id_article BIGINT NOT NULL,
    id_depot BIGINT NOT NULL,

-- Valorisation appliquée
methode_appliquee VARCHAR(10) NOT NULL,
cout_unitaire_applique DECIMAL(15, 4) NOT NULL,
valeur_mouvement DECIMAL(18, 2) NOT NULL,

-- État avant mouvement
quantite_avant DECIMAL(15, 4) NOT NULL,
cmup_avant DECIMAL(15, 4) NOT NULL,
valeur_stock_avant DECIMAL(18, 2) NOT NULL,

-- État après mouvement
quantite_apres DECIMAL(15, 4) NOT NULL,
cmup_apres DECIMAL(15, 4) NOT NULL,
valeur_stock_apres DECIMAL(18, 2) NOT NULL,

-- Détail des lots utilisés (JSON pour FIFO/LIFO)
detail_lots_json TEXT,

-- Traçabilité
date_creation TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

-- Contraintes
CONSTRAINT fk_mvt_valorise_mouvement FOREIGN KEY (id_mouvement_stock) REFERENCES mouvement_stock(id_mouvement_stock),
    CONSTRAINT fk_mvt_valorise_article FOREIGN KEY (id_article) REFERENCES article(id_article),
    CONSTRAINT fk_mvt_valorise_depot FOREIGN KEY (id_depot) REFERENCES depot(id_depot),
    CONSTRAINT chk_mvt_valorise_methode CHECK (methode_appliquee IN ('FIFO', 'LIFO', 'CMUP', 'FEFO'))
);

CREATE INDEX IF NOT EXISTS idx_mvt_valorise_mouvement ON mouvement_stock_valorise (id_mouvement_stock);

CREATE INDEX IF NOT EXISTS idx_mvt_valorise_article_depot ON mouvement_stock_valorise (id_article, id_depot);

CREATE INDEX IF NOT EXISTS idx_mvt_valorise_date ON mouvement_stock_valorise (date_creation);

COMMENT ON
TABLE mouvement_stock_valorise IS 'Données de valorisation associées à chaque mouvement de stock';

COMMENT ON COLUMN mouvement_stock_valorise.detail_lots_json IS 'Détail JSON des lots consommés (pour FIFO/LIFO/FEFO)';

-- =====================================================
-- Table: valorisation_stock
-- Historique des valorisations (clôtures mensuelles)
-- =====================================================
CREATE TABLE IF NOT EXISTS valorisation_stock (
    id_valorisation BIGSERIAL PRIMARY KEY,
    id_article BIGINT NOT NULL,
    id_depot BIGINT,

-- Période de clôture
date_cloture DATE NOT NULL,
mois INTEGER NOT NULL,
annee INTEGER NOT NULL,

-- Quantités
quantite_stock DECIMAL(15, 4) NOT NULL,

-- Valorisations selon différentes méthodes
cout_fifo DECIMAL(15, 4),
cout_lifo DECIMAL(15, 4),
cout_moyen_pondere DECIMAL(15, 4),
valeur_fifo DECIMAL(18, 2),
valeur_lifo DECIMAL(18, 2),
valeur_cmup DECIMAL(18, 2),

-- Métadonnées
est_cloture BOOLEAN DEFAULT FALSE,
date_creation TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
id_utilisateur BIGINT,

-- Contraintes
CONSTRAINT fk_valorisation_article FOREIGN KEY (id_article) REFERENCES article(id_article),
    CONSTRAINT fk_valorisation_depot FOREIGN KEY (id_depot) REFERENCES depot(id_depot),
    CONSTRAINT fk_valorisation_utilisateur FOREIGN KEY (id_utilisateur) REFERENCES utilisateur(id_utilisateur),
    CONSTRAINT uk_valorisation_periode UNIQUE (id_article, id_depot, mois, annee)
);

CREATE INDEX IF NOT EXISTS idx_valorisation_article ON valorisation_stock (id_article);

CREATE INDEX IF NOT EXISTS idx_valorisation_depot ON valorisation_stock (id_depot);

CREATE INDEX IF NOT EXISTS idx_valorisation_periode ON valorisation_stock (annee, mois);

CREATE INDEX IF NOT EXISTS idx_valorisation_cloture ON valorisation_stock (est_cloture, date_cloture);

COMMENT ON
TABLE valorisation_stock IS 'Historique des valorisations de stock (clôtures mensuelles)';

COMMENT ON COLUMN valorisation_stock.est_cloture IS 'Indique si cette valorisation est une clôture définitive';

-- =====================================================
-- Mise à jour table famille_article
-- Ajout colonne méthode valorisation si n'existe pas
-- =====================================================
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.columns 
        WHERE table_name = 'famille_article' AND column_name = 'methode_valorisation'
    ) THEN
        ALTER TABLE famille_article ADD COLUMN methode_valorisation VARCHAR(10) DEFAULT 'CMUP';
    END IF;
    
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.columns 
        WHERE table_name = 'famille_article' AND column_name = 'tracabilite_lot'
    ) THEN
        ALTER TABLE famille_article ADD COLUMN tracabilite_lot BOOLEAN DEFAULT FALSE;
    END IF;
    
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.columns 
        WHERE table_name = 'famille_article' AND column_name = 'gestion_dlc_dluo'
    ) THEN
        ALTER TABLE famille_article ADD COLUMN gestion_dlc_dluo BOOLEAN DEFAULT FALSE;
    END IF;
END $$;

COMMENT ON COLUMN famille_article.methode_valorisation IS 'Méthode de valorisation: FIFO, LIFO, CMUP, FEFO';

COMMENT ON COLUMN famille_article.tracabilite_lot IS 'Si true, numéro de lot obligatoire pour les mouvements';

COMMENT ON COLUMN famille_article.gestion_dlc_dluo IS 'Si true, date de péremption obligatoire';

-- =====================================================
-- Mise à jour table article
-- Ajout seuil réapprovisionnement si n'existe pas
-- =====================================================
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.columns 
        WHERE table_name = 'article' AND column_name = 'seuil_reapprovisionnement'
    ) THEN
        ALTER TABLE article ADD COLUMN seuil_reapprovisionnement DECIMAL(15, 4) DEFAULT 0;
    END IF;
    
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.columns 
        WHERE table_name = 'article' AND column_name = 'stock_minimum'
    ) THEN
        ALTER TABLE article ADD COLUMN stock_minimum DECIMAL(15, 4) DEFAULT 0;
    END IF;
    
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.columns 
        WHERE table_name = 'article' AND column_name = 'stock_maximum'
    ) THEN
        ALTER TABLE article ADD COLUMN stock_maximum DECIMAL(15, 4);
    END IF;
END $$;

-- =====================================================
-- Mise à jour table mouvement_stock
-- Ajout colonnes pour type de mouvement enrichi
-- =====================================================
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.columns 
        WHERE table_name = 'mouvement_stock' AND column_name = 'numero_mouvement'
    ) THEN
        ALTER TABLE mouvement_stock ADD COLUMN numero_mouvement VARCHAR(50);
    END IF;
    
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.columns 
        WHERE table_name = 'mouvement_stock' AND column_name = 'origine'
    ) THEN
        ALTER TABLE mouvement_stock ADD COLUMN origine VARCHAR(50);
    END IF;
END $$;

-- Créer une séquence pour les numéros de mouvement si n'existe pas
CREATE SEQUENCE IF NOT EXISTS seq_numero_mouvement START
WITH
    1 INCREMENT BY 1;

-- =====================================================
-- Vue: v_stock_actuel
-- Vue consolidée du stock actuel avec valorisation
-- =====================================================
CREATE OR REPLACE VIEW v_stock_actuel AS
SELECT
    a.id_article,
    a.code_article,
    a.designation,
    d.id_depot,
    d.nom AS nom_depot,
    fa.nom AS famille,
    fa.methode_valorisation,
    COALESCE(sc.quantite_stock, 0) AS quantite_stock,
    COALESCE(sc.cmup, 0) AS cmup,
    COALESCE(sc.valeur_stock, 0) AS valeur_cmup,
    COALESCE(
        (
            SELECT SUM(
                    sf.quantite_restante * sf.cout_unitaire
                )
            FROM stock_fifo sf
            WHERE
                sf.id_article = a.id_article
                AND sf.id_depot = d.id_depot
                AND sf.statut = 'ACTIF'
                AND sf.quantite_restante > 0
        ),
        0
    ) AS valeur_fifo,
    a.seuil_reapprovisionnement,
    CASE
        WHEN COALESCE(sc.quantite_stock, 0) <= 0 THEN 'RUPTURE'
        WHEN COALESCE(sc.quantite_stock, 0) <= COALESCE(
            a.seuil_reapprovisionnement,
            0
        ) THEN 'SOUS_SEUIL'
        ELSE 'DISPONIBLE'
    END AS etat_stock
FROM
    article a
    CROSS JOIN depot d
    LEFT JOIN famille_article fa ON a.id_famille_article = fa.id_famille_article
    LEFT JOIN stock_cmup sc ON a.id_article = sc.id_article
    AND d.id_depot = sc.id_depot
WHERE
    a.actif = TRUE;

COMMENT ON VIEW v_stock_actuel IS 'Vue consolidée du stock actuel avec valorisation CMUP et FIFO';

-- =====================================================
-- Vue: v_lots_disponibles
-- Vue des lots disponibles ordonnés FIFO
-- =====================================================
CREATE OR REPLACE VIEW v_lots_disponibles AS
SELECT
    sf.id_stock_fifo,
    sf.id_article,
    a.code_article,
    a.designation,
    sf.id_depot,
    d.nom AS nom_depot,
    sf.id_lot_article,
    la.numero_lot,
    la.numero_serie,
    sf.quantite_initiale,
    sf.quantite_restante,
    sf.cout_unitaire,
    sf.quantite_restante * sf.cout_unitaire AS valeur_lot,
    sf.date_entree,
    sf.date_peremption,
    sf.statut,
    sf.ordre_fifo,
    CASE
        WHEN sf.date_peremption IS NULL THEN NULL
        ELSE sf.date_peremption - CURRENT_DATE
    END AS jours_restants
FROM
    stock_fifo sf
    JOIN article a ON sf.id_article = a.id_article
    JOIN depot d ON sf.id_depot = d.id_depot
    LEFT JOIN lot_article la ON sf.id_lot_article = la.id_lot_article
WHERE
    sf.quantite_restante > 0
ORDER BY sf.id_article, sf.id_depot, sf.ordre_fifo;

COMMENT ON VIEW v_lots_disponibles IS 'Vue des lots disponibles ordonnés en FIFO avec jours restants avant péremption';

-- =====================================================
-- Vue: v_alertes_stock
-- Vue des alertes stock (ruptures, seuils, péremptions)
-- =====================================================

CREATE OR REPLACE VIEW v_alertes_stock AS
-- Ruptures de stock
SELECT 
    'RUPTURE' AS type_alerte,
    a.id_article,
    a.code_article,
    a.designation,
    d.id_depot,
    d.nom AS nom_depot,
    COALESCE(sc.quantite_stock, 0) AS quantite,
    NULL::DATE AS date_peremption,
    NULL::INTEGER AS jours_restants
FROM article a
CROSS JOIN depot d
LEFT JOIN stock_cmup sc ON a.id_article = sc.id_article AND d.id_depot = sc.id_depot
WHERE a.actif = TRUE 
  AND COALESCE(sc.quantite_stock, 0) <= 0

UNION ALL

-- Sous seuil de réappro

SELECT 
    'SOUS_SEUIL' AS type_alerte,
    a.id_article,
    a.code_article,
    a.designation,
    d.id_depot,
    d.nom AS nom_depot,
    sc.quantite_stock AS quantite,
    NULL::DATE AS date_peremption,
    NULL::INTEGER AS jours_restants
FROM stock_cmup sc
JOIN article a ON sc.id_article = a.id_article
JOIN depot d ON sc.id_depot = d.id_depot
WHERE a.actif = TRUE 
  AND sc.quantite_stock > 0
  AND sc.quantite_stock <= COALESCE(a.seuil_reapprovisionnement, 0)
  AND a.seuil_reapprovisionnement > 0

UNION ALL

-- Lots proches péremption (< 30 jours)

SELECT 
    'PEREMPTION_PROCHE' AS type_alerte,
    sf.id_article,
    a.code_article,
    a.designation,
    sf.id_depot,
    d.nom AS nom_depot,
    sf.quantite_restante AS quantite,
    sf.date_peremption,
    (sf.date_peremption - CURRENT_DATE)::INTEGER AS jours_restants
FROM stock_fifo sf
JOIN article a ON sf.id_article = a.id_article
JOIN depot d ON sf.id_depot = d.id_depot
WHERE sf.quantite_restante > 0
  AND sf.statut = 'ACTIF'
  AND sf.date_peremption IS NOT NULL
  AND sf.date_peremption BETWEEN CURRENT_DATE AND CURRENT_DATE + INTERVAL '30 days'

UNION ALL

-- Lots expirés
SELECT 
    'EXPIRE' AS type_alerte,
    sf.id_article,
    a.code_article,
    a.designation,
    sf.id_depot,
    d.nom AS nom_depot,
    sf.quantite_restante AS quantite,
    sf.date_peremption,
    (sf.date_peremption - CURRENT_DATE)::INTEGER AS jours_restants
FROM stock_fifo sf
JOIN article a ON sf.id_article = a.id_article
JOIN depot d ON sf.id_depot = d.id_depot
WHERE sf.quantite_restante > 0
  AND sf.date_peremption IS NOT NULL
  AND sf.date_peremption < CURRENT_DATE;

COMMENT ON VIEW v_alertes_stock IS 'Vue consolidée des alertes stock: ruptures, seuils, péremptions';

-- =====================================================
-- Fonction: calculer_cmup
-- Recalcule le CMUP après une entrée
-- =====================================================
CREATE OR REPLACE FUNCTION calculer_cmup(
    p_id_article BIGINT,
    p_id_depot BIGINT,
    p_quantite_entree DECIMAL,
    p_cout_unitaire DECIMAL
) RETURNS DECIMAL AS $$
DECLARE
    v_quantite_actuelle DECIMAL;
    v_cmup_actuel DECIMAL;
    v_nouveau_cmup DECIMAL;
BEGIN
    -- Récupérer le stock actuel
    SELECT quantite_stock, cmup INTO v_quantite_actuelle, v_cmup_actuel
    FROM stock_cmup
    WHERE id_article = p_id_article AND id_depot = p_id_depot;
    
    IF v_quantite_actuelle IS NULL THEN
        v_quantite_actuelle := 0;
        v_cmup_actuel := 0;
    END IF;
    
    -- Calculer le nouveau CMUP
    IF (v_quantite_actuelle + p_quantite_entree) > 0 THEN
        v_nouveau_cmup := (
            (v_quantite_actuelle * v_cmup_actuel) + (p_quantite_entree * p_cout_unitaire)
        ) / (v_quantite_actuelle + p_quantite_entree);
    ELSE
        v_nouveau_cmup := p_cout_unitaire;
    END IF;
    
    RETURN ROUND(v_nouveau_cmup, 4);
END;
$$ LANGUAGE plpgsql;

COMMENT ON FUNCTION calculer_cmup IS 'Calcule le nouveau CMUP après une entrée de stock';

-- =====================================================
-- Données initiales pour les tests
-- =====================================================

-- Mettre à jour les familles existantes avec la méthode par défaut
UPDATE famille_article
SET
    methode_valorisation = 'CMUP',
    tracabilite_lot = FALSE,
    gestion_dlc_dluo = FALSE
WHERE
    methode_valorisation IS NULL;

-- Log de la migration
DO $$
BEGIN
    RAISE NOTICE 'Migration stock valorisation terminée avec succès';
    RAISE NOTICE 'Tables créées: stock_fifo, stock_cmup, mouvement_stock_valorise, valorisation_stock';
    RAISE NOTICE 'Vues créées: v_stock_actuel, v_lots_disponibles, v_alertes_stock';
END $$;