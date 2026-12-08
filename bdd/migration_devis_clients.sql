-- Active: 1769891186750@@127.0.0.1@1521@ORCL@SOCOBISPROD
-- ============================================
-- Migration: Mise à jour table devis_clients
-- Module: Vente - Devis
-- Date: 2026-02-02
-- Description: Ajout des champs de traçabilité et contrôle remise
-- Conforme au CDC Module Vente - Section 4.2
-- ============================================

-- 1. Ajout des champs de traçabilité
ALTER TABLE devis_clients 
ADD COLUMN IF NOT EXISTS updated_at TIMESTAMP;

ALTER TABLE devis_clients 
ADD COLUMN IF NOT EXISTS created_by BIGINT;

ALTER TABLE devis_clients 
ADD COLUMN IF NOT EXISTS updated_by BIGINT;

-- 2. Ajout des champs pour le contrôle des remises
ALTER TABLE devis_clients 
ADD COLUMN IF NOT EXISTS remise_exceptionnelle BOOLEAN DEFAULT FALSE;

ALTER TABLE devis_clients 
ADD COLUMN IF NOT EXISTS motif_remise VARCHAR(500);

ALTER TABLE devis_clients 
ADD COLUMN IF NOT EXISTS validateur_remise_id BIGINT;

-- 3. Ajout des contraintes de clé étrangère
ALTER TABLE devis_clients 
ADD CONSTRAINT IF NOT EXISTS fk_devis_created_by 
FOREIGN KEY (created_by) REFERENCES utilisateur(id_utilisateur);

ALTER TABLE devis_clients 
ADD CONSTRAINT IF NOT EXISTS fk_devis_updated_by 
FOREIGN KEY (updated_by) REFERENCES utilisateur(id_utilisateur);

ALTER TABLE devis_clients 
ADD CONSTRAINT IF NOT EXISTS fk_devis_validateur_remise 
FOREIGN KEY (validateur_remise_id) REFERENCES utilisateur(id_utilisateur);

-- 4. Création des index pour les performances
CREATE INDEX IF NOT EXISTS idx_devis_client_numero ON devis_clients(numero_devis);
CREATE INDEX IF NOT EXISTS idx_devis_client_statut ON devis_clients(statut);
CREATE INDEX IF NOT EXISTS idx_devis_client_date ON devis_clients(date_devis);
CREATE INDEX IF NOT EXISTS idx_devis_client_client_id ON devis_clients(client_id);
CREATE INDEX IF NOT EXISTS idx_devis_client_created_by ON devis_clients(created_by);

-- 5. Mise à jour des enregistrements existants (updated_at = created_at si null)
UPDATE devis_clients 
SET updated_at = created_at 
WHERE updated_at IS NULL AND created_at IS NOT NULL;

-- 6. Rendre le champ client_id NOT NULL
-- Attention: Vérifier d'abord qu'il n'y a pas de valeurs nulles
-- ALTER TABLE devis_clients ALTER COLUMN client_id SET NOT NULL;

-- 7. Rendre le champ statut NOT NULL avec valeur par défaut
ALTER TABLE devis_clients 
ALTER COLUMN statut SET NOT NULL;

ALTER TABLE devis_clients 
ALTER COLUMN statut SET DEFAULT 'BROUILLON';

-- 8. Commentaires sur les colonnes pour documentation
COMMENT ON COLUMN devis_clients.created_by IS 'Commercial ayant créé le devis';
COMMENT ON COLUMN devis_clients.updated_by IS 'Dernier utilisateur ayant modifié le devis';
COMMENT ON COLUMN devis_clients.validateur_remise_id IS 'Responsable ayant validé une remise exceptionnelle';
COMMENT ON COLUMN devis_clients.remise_exceptionnelle IS 'Indique si une remise hors plafond a été accordée';
COMMENT ON COLUMN devis_clients.motif_remise IS 'Justification de la remise exceptionnelle';
