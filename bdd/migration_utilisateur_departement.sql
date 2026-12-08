-- Migration: Ajouter la relation département à l'utilisateur
-- Cette relation permet de pré-sélectionner automatiquement le département 
-- de l'utilisateur lors de la création d'une demande d'achat

-- Ajouter la colonne id_departement à la table utilisateur
ALTER TABLE utilisateur 
ADD COLUMN IF NOT EXISTS id_departement INTEGER REFERENCES departements(id_departement);

-- Optionnel: Créer un index pour améliorer les performances
CREATE INDEX IF NOT EXISTS idx_utilisateur_departement ON utilisateur(id_departement);

-- Exemple: Assigner un département à un utilisateur existant
-- UPDATE utilisateur SET id_departement = 1 WHERE username = 'admin';
