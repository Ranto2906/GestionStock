-- Migration: Ajouter la relation entre bon_commande et proforma_fournisseur
-- Date: 2026-02-01
-- Description: Le BC doit être créé à partir d'un proforma validé/sélectionné

-- 1. Ajouter la colonne id_proforma dans bon_commande
ALTER TABLE bon_commande 
ADD COLUMN IF NOT EXISTS id_proforma BIGINT;

-- 2. Ajouter la contrainte de clé étrangère
ALTER TABLE bon_commande 
ADD CONSTRAINT fk_bon_commande_proforma 
FOREIGN KEY (id_proforma) REFERENCES proforma_fournisseur(id_proforma);

-- 3. Rendre id_demande_achat nullable (car le BC peut être créé depuis proforma)
ALTER TABLE bon_commande 
ALTER COLUMN id_demande_achat DROP NOT NULL;

-- 4. Créer un index pour les performances
CREATE INDEX IF NOT EXISTS idx_bon_commande_proforma ON bon_commande(id_proforma);

-- 5. Commentaire sur la colonne
COMMENT ON COLUMN bon_commande.id_proforma IS 'Référence vers le proforma sélectionné à partir duquel le BC a été créé';
