-- Active: 1759233284837@@127.0.0.1@5432@gestion_stock@public
-- ============================================
-- MIGRATION: Ajout des colonnes d'authentification
-- GestionStock - Janvier 2026
-- ============================================

-- Ajouter les colonnes manquantes à la table utilisateur
ALTER TABLE utilisateur
ADD COLUMN IF NOT EXISTS password VARCHAR(255);

ALTER TABLE utilisateur ADD COLUMN IF NOT EXISTS email VARCHAR(100);

ALTER TABLE utilisateur
ADD COLUMN IF NOT EXISTS last_login TIMESTAMP;

-- ============================================
-- Mise à jour des mots de passe utilisateurs
-- Mot de passe par défaut: "password" encodé avec BCrypt
-- Pour l'admin: "admin123"
-- ============================================

-- Mot de passe BCrypt pour "admin123"
UPDATE utilisateur
SET
    password = '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi',
    email = 'admin@stockmaster.com'
WHERE
    username = 'admin';

-- Mot de passe BCrypt pour "password" (mot de passe par défaut pour tous les autres)
-- Hash: $2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi

-- Direction
UPDATE utilisateur
SET
    password = '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi',
    email = 'j.dupont@stockmaster.com'
WHERE
    username = 'j.dupont';

-- Directeurs
UPDATE utilisateur
SET
    password = '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi',
    email = 'm.martin@stockmaster.com'
WHERE
    username = 'm.martin';

UPDATE utilisateur
SET
    password = '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi',
    email = 's.bernard@stockmaster.com'
WHERE
    username = 's.bernard';

UPDATE utilisateur
SET
    password = '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi',
    email = 'p.robert@stockmaster.com'
WHERE
    username = 'p.robert';

UPDATE utilisateur
SET
    password = '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi',
    email = 'c.richard@stockmaster.com'
WHERE
    username = 'c.richard';

-- Responsables
UPDATE utilisateur
SET
    password = '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi',
    email = 'l.moreau@stockmaster.com'
WHERE
    username = 'l.moreau';

UPDATE utilisateur
SET
    password = '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi',
    email = 'a.simon@stockmaster.com'
WHERE
    username = 'a.simon';

UPDATE utilisateur
SET
    password = '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi',
    email = 'n.laurent@stockmaster.com'
WHERE
    username = 'n.laurent';

UPDATE utilisateur
SET
    password = '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi',
    email = 'f.lefevre@stockmaster.com'
WHERE
    username = 'f.lefevre';

UPDATE utilisateur
SET
    password = '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi',
    email = 'd.garcia@stockmaster.com'
WHERE
    username = 'd.garcia';

UPDATE utilisateur
SET
    password = '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi',
    email = 'e.martinez@stockmaster.com'
WHERE
    username = 'e.martinez';

-- Acheteurs
UPDATE utilisateur
SET
    password = '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi',
    email = 'k.anderson@stockmaster.com'
WHERE
    username = 'k.anderson';

UPDATE utilisateur
SET
    password = '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi',
    email = 'r.thomas@stockmaster.com'
WHERE
    username = 'r.thomas';

UPDATE utilisateur
SET
    password = '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi',
    email = 'h.jackson@stockmaster.com'
WHERE
    username = 'h.jackson';

-- Commerciaux
UPDATE utilisateur
SET
    password = '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi',
    email = 'v.wilson@stockmaster.com'
WHERE
    username = 'v.wilson';

UPDATE utilisateur
SET
    password = '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi',
    email = 'g.moore@stockmaster.com'
WHERE
    username = 'g.moore';

UPDATE utilisateur
SET
    password = '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi',
    email = 'b.taylor@stockmaster.com'
WHERE
    username = 'b.taylor';

UPDATE utilisateur
SET
    password = '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi',
    email = 'w.white@stockmaster.com'
WHERE
    username = 'w.white';

-- Magasiniers
UPDATE utilisateur
SET
    password = '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi',
    email = 'y.harris@stockmaster.com'
WHERE
    username = 'y.harris';

UPDATE utilisateur
SET
    password = '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi',
    email = 'z.clark@stockmaster.com'
WHERE
    username = 'z.clark';

UPDATE utilisateur
SET
    password = '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi',
    email = 'q.lewis@stockmaster.com'
WHERE
    username = 'q.lewis';

UPDATE utilisateur
SET
    password = '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi',
    email = 'u.walker@stockmaster.com'
WHERE
    username = 'u.walker';

-- Préparateurs
UPDATE utilisateur
SET
    password = '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi',
    email = 'i.hall@stockmaster.com'
WHERE
    username = 'i.hall';

UPDATE utilisateur
SET
    password = '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi',
    email = 'o.allen@stockmaster.com'
WHERE
    username = 'o.allen';

-- Comptables
UPDATE utilisateur
SET
    password = '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi',
    email = 't.young@stockmaster.com'
WHERE
    username = 't.young';

UPDATE utilisateur
SET
    password = '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi',
    email = 'j.king@stockmaster.com'
WHERE
    username = 'j.king';

-- Auditeur et Consultant
UPDATE utilisateur
SET
    password = '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi',
    email = 'audit@externe.com'
WHERE
    username = 'audit.externe';

UPDATE utilisateur
SET
    password = '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi',
    email = 'consultant@erp.com'
WHERE
    username = 'consultant.erp';

-- ============================================
-- Vérification des mises à jour
-- ============================================
-- SELECT username, email, password IS NOT NULL as has_password FROM utilisateur;