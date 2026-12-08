-- Migration : Ajout du taux TVA par article
-- CDC Module Vente Section 5.3.1 - TVA dynamique par article
-- Date : 2024

-- Ajouter la colonne taux_tva à la table article
ALTER TABLE article ADD COLUMN IF NOT EXISTS taux_tva DECIMAL(5,2) DEFAULT 20.00;

-- Mettre à jour les articles existants avec le taux par défaut
UPDATE article SET taux_tva = 20.00 WHERE taux_tva IS NULL;

-- Commentaire sur la colonne
COMMENT ON COLUMN article.taux_tva IS 'Taux de TVA applicable à l''article (par défaut 20%)';

-- Index pour optimiser les requêtes par taux TVA si nécessaire
-- CREATE INDEX IF NOT EXISTS idx_article_taux_tva ON article(taux_tva);
