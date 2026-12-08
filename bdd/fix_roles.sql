-- Active: 1767941341411@@127.0.0.1@5432@gestion_stock@public
-- ==============================================
-- Script de correction des rôles manquants
-- Exécuter ce script pour ajouter les rôles manquants
-- ==============================================

-- Ajouter le rôle TRESORIER s'il n'existe pas
INSERT INTO
    role (
        code_role,
        nom,
        description,
        niveau_hierarchique
    )
SELECT 'TRESORIER', 'Trésorier', 'Gestion de la trésorerie et des paiements', 2
WHERE
    NOT EXISTS (
        SELECT 1
        FROM role
        WHERE
            code_role = 'TRESORIER'
    );

-- Ajouter le rôle FOURNISSEUR s'il n'existe pas
INSERT INTO
    role (
        code_role,
        nom,
        description,
        niveau_hierarchique
    )
SELECT 'FOURNISSEUR', 'Fournisseur', 'Accès portail fournisseur pour consultation et réponse proformas', 1
WHERE
    NOT EXISTS (
        SELECT 1
        FROM role
        WHERE
            code_role = 'FOURNISSEUR'
    );

-- Vérifier les rôles
SELECT
    code_role,
    nom,
    niveau_hierarchique
FROM role
ORDER BY niveau_hierarchique DESC, code_role;