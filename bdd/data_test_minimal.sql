-- ============================================
-- Script de données minimales pour test
-- Module: Vente - Devis
-- Date: 2026-02-02
-- ============================================

-- Nettoyage (optionnel - à décommenter si besoin)
TRUNCATE TABLE devis_clients CASCADE;
TRUNCATE TABLE client CASCADE;
TRUNCATE TABLE type_client CASCADE;
TRUNCATE TABLE article CASCADE;
TRUNCATE TABLE famille_article CASCADE;
TRUNCATE TABLE stock CASCADE;
TRUNCATE TABLE depot CASCADE;
TRUNCATE TABLE site CASCADE;
-- TRUNCATE TABLE utilisateur_role CASCADE;
-- TRUNCATE TABLE utilisateur CASCADE;
-- TRUNCATE TABLE role CASCADE;

-- ============================================
-- 1. ROLES
-- ============================================
INSERT INTO role (code_role, nom, description, niveau_hierarchique) VALUES
('ADMIN', 'Administrateur', 'Administrateur système', 1),
('COMMERCIAL', 'Commercial', 'Commercial ventes', 5)
ON CONFLICT (code_role) DO NOTHING;

-- ============================================
-- 2. UTILISATEURS
-- ============================================
-- Mot de passe: "password" (BCrypt hash)
INSERT INTO utilisateur (username, password, email, actif, created_at) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8w6M5m6r4zJ3C4z5F6', 'admin@gestionstock.com', true, NOW()),
('commercial', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8w6M5m6r4zJ3C4z5F6', 'commercial@gestionstock.com', true, NOW())
ON CONFLICT (username) DO NOTHING;

-- Attribution des rôles
INSERT INTO utilisateur_role (id_utilisateur, id_role, date_debut) 
SELECT u.id_utilisateur, r.id_role, NOW()
FROM utilisateur u, role r
WHERE u.username = 'admin' AND r.code_role = 'ADMIN'
ON CONFLICT DO NOTHING;

INSERT INTO utilisateur_role (id_utilisateur, id_role, date_debut) 
SELECT u.id_utilisateur, r.id_role, NOW()
FROM utilisateur u, role r
WHERE u.username = 'commercial' AND r.code_role = 'COMMERCIAL'
ON CONFLICT DO NOTHING;

-- ============================================
-- 3. ORGANISATION
-- ============================================
INSERT INTO site (code_site, nom_site, ville, adresse) VALUES
('ANT', 'Site Antananarivo', 'Antananarivo', '123 Avenue de l''Indépendance')
ON CONFLICT (code_site) DO NOTHING;

INSERT INTO depot (code_depot, nom_depot, id_site, actif) 
SELECT 'DEP-ANT-01', 'Dépôt Principal Antananarivo', s.id_site, true
FROM site s WHERE s.code_site = 'ANT'
ON CONFLICT (code_depot) DO NOTHING;

-- ============================================
-- 4. TYPES DE CLIENT
-- ============================================
INSERT INTO type_client (code, libelle) VALUES
('GROSSISTE', 'Grossiste'),
('DETAILLANT', 'Détaillant'),
('PARTICULIER', 'Particulier')
ON CONFLICT (code) DO NOTHING;

-- ============================================
-- 5. CLIENTS
-- ============================================
INSERT INTO client (code_client, raison_sociale, adresse_facturation, ville, contact_nom, contact_telephone, contact_email, conditions_paiement, plafond_credit, actif, id_type_client)
SELECT 
    'CLI-001',
    'Société ABC SARL',
    '45 Avenue de la République, Antananarivo',
    'Antananarivo',
    'Jean RAKOTO',
    '034 12 345 67',
    'contact@abc.mg',
    '30 jours fin de mois',
    5000000.00,
    true,
    tc.id_type_client
FROM type_client tc WHERE tc.code = 'GROSSISTE'
ON CONFLICT (code_client) DO NOTHING;

INSERT INTO client (code_client, raison_sociale, adresse_facturation, ville, contact_nom, contact_telephone, contact_email, conditions_paiement, plafond_credit, actif, id_type_client)
SELECT 
    'CLI-002',
    'Boutique XYZ',
    '12 Rue Rainibetsimisaraka, Antananarivo',
    'Antananarivo',
    'Marie RASOAMANANA',
    '034 98 765 43',
    'contact@xyz.mg',
    '15 jours net',
    2000000.00,
    true,
    tc.id_type_client
FROM type_client tc WHERE tc.code = 'DETAILLANT'
ON CONFLICT (code_client) DO NOTHING;

-- ============================================
-- 6. FAMILLES D'ARTICLES
-- ============================================
INSERT INTO famille_article (nom, code_famille, description, actif, methode_valorisation) VALUES
('Informatique', 'INFO', 'Matériel informatique', true, 'CMUP'),
('Fournitures', 'FOUR', 'Fournitures de bureau', true, 'CMUP'),
('Consommables', 'CONS', 'Consommables informatiques', true, 'FIFO')
ON CONFLICT (code_famille) DO NOTHING;

-- ============================================
-- 7. ARTICLES
-- ============================================
INSERT INTO article (code_article, designation, unite_stock, unite_vente, prix_achat, prix_vente, actif, id_famille_article)
SELECT 
    'ART-001',
    'Ordinateur portable Dell Latitude 5420',
    'Unité',
    'Unité',
    2500000.00,
    3500000.00,
    true,
    fa.id_famille_article
FROM famille_article fa WHERE fa.code_famille = 'INFO'
ON CONFLICT (code_article) DO NOTHING;

INSERT INTO article (code_article, designation, unite_stock, unite_vente, prix_achat, prix_vente, actif, id_famille_article)
SELECT 
    'ART-002',
    'Souris sans fil Logitech M185',
    'Unité',
    'Unité',
    15000.00,
    25000.00,
    true,
    fa.id_famille_article
FROM famille_article fa WHERE fa.code_famille = 'INFO'
ON CONFLICT (code_article) DO NOTHING;

INSERT INTO article (code_article, designation, unite_stock, unite_vente, prix_achat, prix_vente, actif, id_famille_article)
SELECT 
    'ART-003',
    'Clavier USB standard',
    'Unité',
    'Unité',
    12000.00,
    20000.00,
    true,
    fa.id_famille_article
FROM famille_article fa WHERE fa.code_famille = 'INFO'
ON CONFLICT (code_article) DO NOTHING;

INSERT INTO article (code_article, designation, unite_stock, unite_vente, prix_achat, prix_vente, actif, id_famille_article)
SELECT 
    'ART-004',
    'Ramette papier A4 80g (500 feuilles)',
    'Ramette',
    'Ramette',
    8000.00,
    12000.00,
    true,
    fa.id_famille_article
FROM famille_article fa WHERE fa.code_famille = 'FOUR'
ON CONFLICT (code_article) DO NOTHING;

INSERT INTO article (code_article, designation, unite_stock, unite_vente, prix_achat, prix_vente, actif, id_famille_article)
SELECT 
    'ART-005',
    'Cartouche d''encre HP 950XL Noir',
    'Unité',
    'Unité',
    35000.00,
    50000.00,
    true,
    fa.id_famille_article
FROM famille_article fa WHERE fa.code_famille = 'CONS'
ON CONFLICT (code_article) DO NOTHING;

-- ============================================
-- 8. STOCK INITIAL
-- ============================================
-- Stock pour les articles dans le dépôt principal
INSERT INTO stock (id_article, id_depot, quantite_disponible, quantite_reservee, quantite_bloquee, cout_unitaire_moyen)
SELECT 
    a.id_article,
    d.id_depot,
    10.00,  -- 10 unités en stock
    0.00,
    0.00,
    a.prix_achat
FROM article a
CROSS JOIN depot d
WHERE a.code_article = 'ART-001' AND d.code_depot = 'DEP-ANT-01'
ON CONFLICT (id_article, id_depot, id_emplacement, id_lot_article) DO NOTHING;

INSERT INTO stock (id_article, id_depot, quantite_disponible, quantite_reservee, quantite_bloquee, cout_unitaire_moyen)
SELECT 
    a.id_article,
    d.id_depot,
    50.00,  -- 50 souris
    0.00,
    0.00,
    a.prix_achat
FROM article a
CROSS JOIN depot d
WHERE a.code_article = 'ART-002' AND d.code_depot = 'DEP-ANT-01'
ON CONFLICT (id_article, id_depot, id_emplacement, id_lot_article) DO NOTHING;

INSERT INTO stock (id_article, id_depot, quantite_disponible, quantite_reservee, quantite_bloquee, cout_unitaire_moyen)
SELECT 
    a.id_article,
    d.id_depot,
    30.00,  -- 30 claviers
    0.00,
    0.00,
    a.prix_achat
FROM article a
CROSS JOIN depot d
WHERE a.code_article = 'ART-003' AND d.code_depot = 'DEP-ANT-01'
ON CONFLICT (id_article, id_depot, id_emplacement, id_lot_article) DO NOTHING;

INSERT INTO stock (id_article, id_depot, quantite_disponible, quantite_reservee, quantite_bloquee, cout_unitaire_moyen)
SELECT 
    a.id_article,
    d.id_depot,
    100.00,  -- 100 ramettes
    0.00,
    0.00,
    a.prix_achat
FROM article a
CROSS JOIN depot d
WHERE a.code_article = 'ART-004' AND d.code_depot = 'DEP-ANT-01'
ON CONFLICT (id_article, id_depot, id_emplacement, id_lot_article) DO NOTHING;

INSERT INTO stock (id_article, id_depot, quantite_disponible, quantite_reservee, quantite_bloquee, cout_unitaire_moyen)
SELECT 
    a.id_article,
    d.id_depot,
    25.00,  -- 25 cartouches
    0.00,
    0.00,
    a.prix_achat
FROM article a
CROSS JOIN depot d
WHERE a.code_article = 'ART-005' AND d.code_depot = 'DEP-ANT-01'
ON CONFLICT (id_article, id_depot, id_emplacement, id_lot_article) DO NOTHING;

-- ============================================
-- VÉRIFICATION
-- ============================================
SELECT 'Données insérées avec succès !' AS message;
SELECT 'Utilisateurs: ' || COUNT(*) FROM utilisateur;
SELECT 'Clients: ' || COUNT(*) FROM client;
SELECT 'Articles: ' || COUNT(*) FROM article;
SELECT 'Stock (lignes): ' || COUNT(*) FROM stock;

-- Afficher les comptes de test
SELECT '========================================' AS separator;
SELECT 'COMPTES DE TEST' AS titre;
SELECT '========================================' AS separator;
SELECT 'Admin: admin / password' AS compte;
SELECT 'Commercial: commercial / password' AS compte;
