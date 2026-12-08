-- Active: 1767941341411@@127.0.0.1@5432@gestion_stock@public
-- ============================================================================
-- DONNEES DE TEST - GestionStock
-- ============================================================================

-- ============================================================================
-- 0. ENTITES LEGALES, TYPES DE SITE, SITES ET DEPOTS
-- ============================================================================

-- Entité légale par défaut
INSERT INTO entite_legale (code, raison_sociale, forme_juridique, nif, stat, adresse_siege, ville, pays, actif)
SELECT 'EL-001', 'Ma Société SARL', 'SARL', '12345678', '67890', 'Lot 123 Antananarivo', 'Antananarivo', 'Madagascar', true
WHERE NOT EXISTS (SELECT 1 FROM entite_legale WHERE code = 'EL-001');

-- Types de site
INSERT INTO type_site (code, nom, description)
SELECT 'SIEGE', 'Siège Social', 'Siège social de l''entreprise'
WHERE NOT EXISTS (SELECT 1 FROM type_site WHERE code = 'SIEGE');

INSERT INTO type_site (code, nom, description)
SELECT 'AGENCE', 'Agence', 'Agence régionale'
WHERE NOT EXISTS (SELECT 1 FROM type_site WHERE code = 'AGENCE');

INSERT INTO type_site (code, nom, description)
SELECT 'ENTREPOT', 'Entrepôt', 'Entrepôt de stockage'
WHERE NOT EXISTS (SELECT 1 FROM type_site WHERE code = 'ENTREPOT');

-- Sites
INSERT INTO site (code, nom, adresse, active, id_type_site, id_entite_legale)
SELECT 'SITE-001', 'Siège Social Antananarivo', 'Lot IVG 123 Ankorondrano, Antananarivo 101', true,
       (SELECT id_type_site FROM type_site WHERE code = 'SIEGE'),
       (SELECT id_entite_legale FROM entite_legale WHERE code = 'EL-001')
WHERE NOT EXISTS (SELECT 1 FROM site WHERE code = 'SITE-001');

INSERT INTO site (code, nom, adresse, active, id_type_site, id_entite_legale)
SELECT 'SITE-002', 'Agence Tamatave', '45 Boulevard Joffre, Tamatave 501', true,
       (SELECT id_type_site FROM type_site WHERE code = 'AGENCE'),
       (SELECT id_entite_legale FROM entite_legale WHERE code = 'EL-001')
WHERE NOT EXISTS (SELECT 1 FROM site WHERE code = 'SITE-002');

INSERT INTO site (code, nom, adresse, active, id_type_site, id_entite_legale)
SELECT 'SITE-003', 'Agence Antsirabe', '12 Rue Pasteur, Antsirabe 110', true,
       (SELECT id_type_site FROM type_site WHERE code = 'AGENCE'),
       (SELECT id_entite_legale FROM entite_legale WHERE code = 'EL-001')
WHERE NOT EXISTS (SELECT 1 FROM site WHERE code = 'SITE-003');

-- Dépôts
INSERT INTO depot (code, nom, type_depot, site_id)
SELECT 'DEP-CENTRAL', 'Dépôt Central', 'PRINCIPAL', (SELECT id_site FROM site WHERE code = 'SITE-001')
WHERE NOT EXISTS (SELECT 1 FROM depot WHERE code = 'DEP-CENTRAL');

INSERT INTO depot (code, nom, type_depot, site_id)
SELECT 'DEP-TRANSIT', 'Dépôt Transit', 'TRANSIT', (SELECT id_site FROM site WHERE code = 'SITE-001')
WHERE NOT EXISTS (SELECT 1 FROM depot WHERE code = 'DEP-TRANSIT');

INSERT INTO depot (code, nom, type_depot, site_id)
SELECT 'DEP-TAM', 'Dépôt Tamatave', 'REGIONAL', (SELECT id_site FROM site WHERE code = 'SITE-002')
WHERE NOT EXISTS (SELECT 1 FROM depot WHERE code = 'DEP-TAM');

INSERT INTO depot (code, nom, type_depot, site_id)
SELECT 'DEP-ANTS', 'Dépôt Antsirabe', 'REGIONAL', (SELECT id_site FROM site WHERE code = 'SITE-003')
WHERE NOT EXISTS (SELECT 1 FROM depot WHERE code = 'DEP-ANTS');

-- Emplacements pour le dépôt central
INSERT INTO emplacement (code_emplacement, zone, allee, etagere, niveau, actif, id_depot)
SELECT 'EMP-A1-01', 'Zone A', 'A1', '01', '1', true, (SELECT id_depot FROM depot WHERE code = 'DEP-CENTRAL')
WHERE NOT EXISTS (SELECT 1 FROM emplacement WHERE code_emplacement = 'EMP-A1-01');

INSERT INTO emplacement (code_emplacement, zone, allee, etagere, niveau, actif, id_depot)
SELECT 'EMP-A1-02', 'Zone A', 'A1', '02', '1', true, (SELECT id_depot FROM depot WHERE code = 'DEP-CENTRAL')
WHERE NOT EXISTS (SELECT 1 FROM emplacement WHERE code_emplacement = 'EMP-A1-02');

INSERT INTO emplacement (code_emplacement, zone, allee, etagere, niveau, actif, id_depot)
SELECT 'EMP-A2-01', 'Zone A', 'A2', '01', '1', true, (SELECT id_depot FROM depot WHERE code = 'DEP-CENTRAL')
WHERE NOT EXISTS (SELECT 1 FROM emplacement WHERE code_emplacement = 'EMP-A2-01');

INSERT INTO emplacement (code_emplacement, zone, allee, etagere, niveau, actif, id_depot)
SELECT 'EMP-B1-01', 'Zone B', 'B1', '01', '1', true, (SELECT id_depot FROM depot WHERE code = 'DEP-CENTRAL')
WHERE NOT EXISTS (SELECT 1 FROM emplacement WHERE code_emplacement = 'EMP-B1-01');

-- ============================================================================
-- 1. FAMILLES D'ARTICLES (nécessaire avant les articles)
-- ============================================================================
INSERT INTO famille_article (code, nom, tracabilite_lot_obligatoire, methode_valorisation, dluo_obligatoire, dlc_obligatoire, parent_id) VALUES
('MAT-PREM', 'Matières Premières', false, 'FIFO', false, false, NULL),
('FOURNITURES', 'Fournitures de Bureau', false, 'CUMP', false, false, NULL),
('INFORMATIQUE', 'Matériel Informatique', true, 'FIFO', false, false, NULL),
('ALIMENT', 'Produits Alimentaires', true, 'FEFO', true, true, NULL),
('NETTOYAGE', 'Produits d''Entretien', false, 'CUMP', false, false, NULL),
('EMBALLAGE', 'Emballages', false, 'FIFO', false, false, NULL),
('PIECES-DET', 'Pièces Détachées', true, 'FIFO', false, false, NULL),
('CONSOMMABLE', 'Consommables', false, 'CUMP', false, false, NULL);

-- Sous-familles
INSERT INTO famille_article (code, nom, tracabilite_lot_obligatoire, methode_valorisation, dluo_obligatoire, dlc_obligatoire, parent_id) VALUES
('INFO-PC', 'Ordinateurs', true, 'FIFO', false, false, (SELECT id_famille_article FROM famille_article WHERE code = 'INFORMATIQUE')),
('INFO-PERIPH', 'Périphériques', true, 'FIFO', false, false, (SELECT id_famille_article FROM famille_article WHERE code = 'INFORMATIQUE')),
('INFO-RESEAU', 'Équipements Réseau', true, 'FIFO', false, false, (SELECT id_famille_article FROM famille_article WHERE code = 'INFORMATIQUE')),
('FOUR-PAPIER', 'Papeterie', false, 'CUMP', false, false, (SELECT id_famille_article FROM famille_article WHERE code = 'FOURNITURES')),
('FOUR-ECRITURE', 'Instruments d''écriture', false, 'CUMP', false, false, (SELECT id_famille_article FROM famille_article WHERE code = 'FOURNITURES'));

-- ============================================================================
-- 2. ARTICLES
-- ============================================================================
INSERT INTO article (code_article, code_interne, designation, unite_stock, unite_achat, unite_vente, coefficient_achat_stock, coefficient_stock_vente, poids, volume, actif, seuil_reappro, stock_securite, stock_max, id_famille_article) VALUES
-- Fournitures de bureau - Papeterie
('ART-001', 'PAP-A4-80', 'Ramette papier A4 80g (500 feuilles)', 'RAMETTE', 'CARTON', 'RAMETTE', 5, 1, 2.5, 0.003, true, 50, 20, 500, (SELECT id_famille_article FROM famille_article WHERE code = 'FOUR-PAPIER')),
('ART-002', 'PAP-A4-90', 'Ramette papier A4 90g (500 feuilles)', 'RAMETTE', 'CARTON', 'RAMETTE', 5, 1, 2.8, 0.003, true, 30, 10, 300, (SELECT id_famille_article FROM famille_article WHERE code = 'FOUR-PAPIER')),
('ART-003', 'PAP-A3-80', 'Ramette papier A3 80g (500 feuilles)', 'RAMETTE', 'CARTON', 'RAMETTE', 5, 1, 5.0, 0.006, true, 20, 10, 200, (SELECT id_famille_article FROM famille_article WHERE code = 'FOUR-PAPIER')),
('ART-004', 'ENV-A4', 'Enveloppe A4 kraft', 'PIECE', 'BOITE', 'PIECE', 100, 1, 0.01, 0.0001, true, 200, 100, 2000, (SELECT id_famille_article FROM famille_article WHERE code = 'FOUR-PAPIER')),
('ART-005', 'ENV-A5', 'Enveloppe A5 blanche', 'PIECE', 'BOITE', 'PIECE', 100, 1, 0.005, 0.00005, true, 300, 150, 3000, (SELECT id_famille_article FROM famille_article WHERE code = 'FOUR-PAPIER')),
('ART-006', 'STY-BLEU', 'Stylo bille bleu BIC', 'PIECE', 'BOITE', 'PIECE', 50, 1, 0.01, 0.00001, true, 100, 50, 1000, (SELECT id_famille_article FROM famille_article WHERE code = 'FOUR-ECRITURE')),
('ART-007', 'STY-NOIR', 'Stylo bille noir BIC', 'PIECE', 'BOITE', 'PIECE', 50, 1, 0.01, 0.00001, true, 100, 50, 1000, (SELECT id_famille_article FROM famille_article WHERE code = 'FOUR-ECRITURE')),
('ART-008', 'STY-ROUGE', 'Stylo bille rouge BIC', 'PIECE', 'BOITE', 'PIECE', 50, 1, 0.01, 0.00001, true, 50, 25, 500, (SELECT id_famille_article FROM famille_article WHERE code = 'FOUR-ECRITURE')),
('ART-009', 'MARKER-FLUO', 'Surligneur fluo (lot de 4)', 'LOT', 'CARTON', 'LOT', 12, 1, 0.05, 0.0001, true, 30, 15, 200, (SELECT id_famille_article FROM famille_article WHERE code = 'FOUR-ECRITURE')),
('ART-010', 'CRAYON-HB', 'Crayon papier HB', 'PIECE', 'BOITE', 'PIECE', 100, 1, 0.005, 0.00001, true, 100, 50, 1000, (SELECT id_famille_article FROM famille_article WHERE code = 'FOUR-ECRITURE')),
('ART-011', 'PC-DELL-I5', 'Ordinateur Dell OptiPlex i5 16Go RAM', 'UNITE', 'UNITE', 'UNITE', 1, 1, 8.0, 0.02, true, 5, 2, 30, (SELECT id_famille_article FROM famille_article WHERE code = 'INFO-PC')),
('ART-012', 'PC-HP-I7', 'Ordinateur HP ProDesk i7 32Go RAM', 'UNITE', 'UNITE', 'UNITE', 1, 1, 9.0, 0.025, true, 3, 1, 20, (SELECT id_famille_article FROM famille_article WHERE code = 'INFO-PC')),
('ART-013', 'LAPTOP-LENOVO', 'Laptop Lenovo ThinkPad i5 8Go', 'UNITE', 'UNITE', 'UNITE', 1, 1, 2.0, 0.005, true, 5, 2, 25, (SELECT id_famille_article FROM famille_article WHERE code = 'INFO-PC')),
('ART-014', 'LAPTOP-HP', 'Laptop HP EliteBook i7 16Go', 'UNITE', 'UNITE', 'UNITE', 1, 1, 2.2, 0.006, true, 3, 1, 15, (SELECT id_famille_article FROM famille_article WHERE code = 'INFO-PC')),
('ART-015', 'ECRAN-24', 'Écran Dell 24 pouces Full HD', 'UNITE', 'UNITE', 'UNITE', 1, 1, 4.5, 0.015, true, 10, 5, 50, (SELECT id_famille_article FROM famille_article WHERE code = 'INFO-PERIPH')),
('ART-016', 'ECRAN-27', 'Écran LG 27 pouces 4K', 'UNITE', 'UNITE', 'UNITE', 1, 1, 6.0, 0.02, true, 5, 2, 30, (SELECT id_famille_article FROM famille_article WHERE code = 'INFO-PERIPH')),
('ART-017', 'CLAVIER-USB', 'Clavier USB Logitech', 'UNITE', 'CARTON', 'UNITE', 10, 1, 0.5, 0.002, true, 20, 10, 100, (SELECT id_famille_article FROM famille_article WHERE code = 'INFO-PERIPH')),
('ART-018', 'SOURIS-USB', 'Souris USB optique Logitech', 'UNITE', 'CARTON', 'UNITE', 20, 1, 0.1, 0.0005, true, 30, 15, 150, (SELECT id_famille_article FROM famille_article WHERE code = 'INFO-PERIPH')),
('ART-019', 'IMPRIM-LASER', 'Imprimante laser HP LaserJet', 'UNITE', 'UNITE', 'UNITE', 1, 1, 12.0, 0.05, true, 3, 1, 15, (SELECT id_famille_article FROM famille_article WHERE code = 'INFO-PERIPH')),
('ART-020', 'TONER-HP', 'Toner HP LaserJet noir', 'UNITE', 'CARTON', 'UNITE', 4, 1, 0.8, 0.003, true, 15, 8, 80, (SELECT id_famille_article FROM famille_article WHERE code = 'INFO-PERIPH')),

-- Matériel Informatique - Réseau
('ART-021', 'CABLE-RJ45-1M', 'Câble Ethernet RJ45 Cat6 1m', 'PIECE', 'SACHET', 'PIECE', 10, 1, 0.05, 0.0001, true, 50, 25, 300, (SELECT id_famille_article FROM famille_article WHERE code = 'INFO-RESEAU')),
('ART-022', 'CABLE-RJ45-3M', 'Câble Ethernet RJ45 Cat6 3m', 'PIECE', 'SACHET', 'PIECE', 10, 1, 0.1, 0.0002, true, 30, 15, 200, (SELECT id_famille_article FROM famille_article WHERE code = 'INFO-RESEAU')),
('ART-023', 'SWITCH-8P', 'Switch réseau 8 ports Gigabit', 'UNITE', 'UNITE', 'UNITE', 1, 1, 0.5, 0.002, true, 5, 2, 30, (SELECT id_famille_article FROM famille_article WHERE code = 'INFO-RESEAU')),
('ART-024', 'ROUTEUR-WIFI', 'Routeur WiFi 6 TP-Link', 'UNITE', 'UNITE', 'UNITE', 1, 1, 0.8, 0.003, true, 3, 1, 20, (SELECT id_famille_article FROM famille_article WHERE code = 'INFO-RESEAU')),

-- Produits d'entretien
('ART-025', 'SAVON-LIQ', 'Savon liquide mains 5L', 'BIDON', 'CARTON', 'BIDON', 4, 1, 5.2, 0.005, true, 20, 10, 100, (SELECT id_famille_article FROM famille_article WHERE code = 'NETTOYAGE')),
('ART-026', 'DESINF-SURF', 'Désinfectant surfaces 1L', 'FLACON', 'CARTON', 'FLACON', 12, 1, 1.1, 0.001, true, 30, 15, 150, (SELECT id_famille_article FROM famille_article WHERE code = 'NETTOYAGE')),
('ART-027', 'PAPIER-TOILET', 'Papier toilette (lot 12 rouleaux)', 'LOT', 'CARTON', 'LOT', 8, 1, 2.0, 0.02, true, 50, 25, 300, (SELECT id_famille_article FROM famille_article WHERE code = 'NETTOYAGE')),
('ART-028', 'ESSUIE-MAIN', 'Essuie-mains papier (carton 2500)', 'CARTON', 'CARTON', 'CARTON', 1, 1, 10.0, 0.05, true, 15, 8, 80, (SELECT id_famille_article FROM famille_article WHERE code = 'NETTOYAGE')),
('ART-029', 'SAC-POUB-50L', 'Sacs poubelle 50L (rouleau 20)', 'ROULEAU', 'CARTON', 'ROULEAU', 25, 1, 0.5, 0.005, true, 30, 15, 200, (SELECT id_famille_article FROM famille_article WHERE code = 'NETTOYAGE')),
('ART-030', 'BALAI-BROSSE', 'Balai brosse avec manche', 'PIECE', 'PIECE', 'PIECE', 1, 1, 0.8, 0.01, true, 10, 5, 50, (SELECT id_famille_article FROM famille_article WHERE code = 'NETTOYAGE')),

-- Consommables
('ART-031', 'CAFE-KG', 'Café moulu 1kg', 'KG', 'CARTON', 'KG', 10, 1, 1.0, 0.002, true, 10, 5, 50, (SELECT id_famille_article FROM famille_article WHERE code = 'CONSOMMABLE')),
('ART-032', 'THE-BOITE', 'Thé sachets (boîte 100)', 'BOITE', 'CARTON', 'BOITE', 12, 1, 0.2, 0.001, true, 15, 8, 80, (SELECT id_famille_article FROM famille_article WHERE code = 'CONSOMMABLE')),
('ART-033', 'SUCRE-KG', 'Sucre en morceaux 1kg', 'KG', 'CARTON', 'KG', 20, 1, 1.0, 0.001, true, 10, 5, 60, (SELECT id_famille_article FROM famille_article WHERE code = 'CONSOMMABLE')),
('ART-034', 'EAU-BOUTEILLE', 'Eau minérale 1.5L', 'BOUTEILLE', 'PACK', 'BOUTEILLE', 6, 1, 1.5, 0.0015, true, 48, 24, 300, (SELECT id_famille_article FROM famille_article WHERE code = 'CONSOMMABLE')),
('ART-035', 'GOBELET-PLAST', 'Gobelets plastique (lot 100)', 'LOT', 'CARTON', 'LOT', 20, 1, 0.3, 0.01, true, 20, 10, 100, (SELECT id_famille_article FROM famille_article WHERE code = 'CONSOMMABLE'));

-- ============================================================================
-- 3. FOURNISSEURS (nécessaire avant prix_article)
-- ============================================================================
INSERT INTO fournisseur (code_fournisseur, raison_sociale, type_fournisseur, adresse, ville, code_postal, pays, contact_nom, contact_email, contact_telephone, conditions_paiement, delai_livraison, actif) VALUES
('FOUR-001', 'SOMAPRO Distribution', 'GROSSISTE', 'Lot IVG 123 Ankorondrano', 'Antananarivo', '101', 'Madagascar', 'Jean Rakoto', 'contact@somapro.mg', '+261 34 00 123 45', '30J_NET', 5, true),
('FOUR-002', 'Bureau Plus Madagascar', 'DISTRIBUTEUR', '12 Rue du Commerce Analakely', 'Antananarivo', '101', 'Madagascar', 'Marie Rabe', 'commercial@bureauplus.mg', '+261 33 11 222 33', '45J_NET', 7, true),
('FOUR-003', 'TechnoMada SARL', 'IMPORTATEUR', 'Zone Industrielle Forello', 'Antananarivo', '102', 'Madagascar', 'Paul Andria', 'ventes@technomada.mg', '+261 32 44 555 66', '30J_NET', 10, true),
('FOUR-004', 'CleanPro Services', 'FABRICANT', 'Lot 45B Tanjombato', 'Antananarivo', '102', 'Madagascar', 'Sophie Aina', 'commande@cleanpro.mg', '+261 34 77 888 99', '15J_NET', 3, true),
('FOUR-005', 'InfoTech Solutions', 'REVENDEUR', 'Immeuble Galaxy Ankorondrano', 'Antananarivo', '101', 'Madagascar', 'Luc Randriana', 'info@infotech.mg', '+261 33 22 333 44', '30J_NET', 14, true),
('FOUR-006', 'MadaFood Distribution', 'GROSSISTE', '25 Avenue de l''Indépendance', 'Antananarivo', '101', 'Madagascar', 'Hery Ratsimba', 'contact@madafood.mg', '+261 34 55 666 77', '7J_NET', 2, true);

-- ============================================================================
-- 4. PRIX ARTICLES (prix d'achat par fournisseur)
-- ============================================================================
INSERT INTO prix_article (type_prix, valeur, devise, date_debut, date_fin, id_article, id_fournisseur) VALUES
-- Prix des fournitures de bureau chez SOMAPRO
('ACHAT', 18000.0000, 'MGA', '2025-01-01', NULL, (SELECT id_article FROM article WHERE code_article = 'ART-001'), (SELECT id_fournisseur FROM fournisseur WHERE code_fournisseur = 'FOUR-001')),
('ACHAT', 22000.0000, 'MGA', '2025-01-01', NULL, (SELECT id_article FROM article WHERE code_article = 'ART-002'), (SELECT id_fournisseur FROM fournisseur WHERE code_fournisseur = 'FOUR-001')),
('ACHAT', 35000.0000, 'MGA', '2025-01-01', NULL, (SELECT id_article FROM article WHERE code_article = 'ART-003'), (SELECT id_fournisseur FROM fournisseur WHERE code_fournisseur = 'FOUR-001')),
('ACHAT', 150.0000, 'MGA', '2025-01-01', NULL, (SELECT id_article FROM article WHERE code_article = 'ART-004'), (SELECT id_fournisseur FROM fournisseur WHERE code_fournisseur = 'FOUR-001')),
('ACHAT', 80.0000, 'MGA', '2025-01-01', NULL, (SELECT id_article FROM article WHERE code_article = 'ART-005'), (SELECT id_fournisseur FROM fournisseur WHERE code_fournisseur = 'FOUR-001')),
('ACHAT', 17500.0000, 'MGA', '2025-01-01', NULL, (SELECT id_article FROM article WHERE code_article = 'ART-001'), (SELECT id_fournisseur FROM fournisseur WHERE code_fournisseur = 'FOUR-002')),
('ACHAT', 21500.0000, 'MGA', '2025-01-01', NULL, (SELECT id_article FROM article WHERE code_article = 'ART-002'), (SELECT id_fournisseur FROM fournisseur WHERE code_fournisseur = 'FOUR-002')),
('ACHAT', 500.0000, 'MGA', '2025-01-01', NULL, (SELECT id_article FROM article WHERE code_article = 'ART-006'), (SELECT id_fournisseur FROM fournisseur WHERE code_fournisseur = 'FOUR-002')),
('ACHAT', 500.0000, 'MGA', '2025-01-01', NULL, (SELECT id_article FROM article WHERE code_article = 'ART-007'), (SELECT id_fournisseur FROM fournisseur WHERE code_fournisseur = 'FOUR-002')),
('ACHAT', 500.0000, 'MGA', '2025-01-01', NULL, (SELECT id_article FROM article WHERE code_article = 'ART-008'), (SELECT id_fournisseur FROM fournisseur WHERE code_fournisseur = 'FOUR-002')),
('ACHAT', 8500.0000, 'MGA', '2025-01-01', NULL, (SELECT id_article FROM article WHERE code_article = 'ART-009'), (SELECT id_fournisseur FROM fournisseur WHERE code_fournisseur = 'FOUR-002')),
('ACHAT', 200.0000, 'MGA', '2025-01-01', NULL, (SELECT id_article FROM article WHERE code_article = 'ART-010'), (SELECT id_fournisseur FROM fournisseur WHERE code_fournisseur = 'FOUR-002')),
('ACHAT', 2800000.0000, 'MGA', '2025-01-01', NULL, (SELECT id_article FROM article WHERE code_article = 'ART-011'), (SELECT id_fournisseur FROM fournisseur WHERE code_fournisseur = 'FOUR-003')),
('ACHAT', 4500000.0000, 'MGA', '2025-01-01', NULL, (SELECT id_article FROM article WHERE code_article = 'ART-012'), (SELECT id_fournisseur FROM fournisseur WHERE code_fournisseur = 'FOUR-003')),
('ACHAT', 3200000.0000, 'MGA', '2025-01-01', NULL, (SELECT id_article FROM article WHERE code_article = 'ART-013'), (SELECT id_fournisseur FROM fournisseur WHERE code_fournisseur = 'FOUR-003')),
('ACHAT', 5200000.0000, 'MGA', '2025-01-01', NULL, (SELECT id_article FROM article WHERE code_article = 'ART-014'), (SELECT id_fournisseur FROM fournisseur WHERE code_fournisseur = 'FOUR-003')),
('ACHAT', 650000.0000, 'MGA', '2025-01-01', NULL, (SELECT id_article FROM article WHERE code_article = 'ART-015'), (SELECT id_fournisseur FROM fournisseur WHERE code_fournisseur = 'FOUR-003')),
('ACHAT', 1200000.0000, 'MGA', '2025-01-01', NULL, (SELECT id_article FROM article WHERE code_article = 'ART-016'), (SELECT id_fournisseur FROM fournisseur WHERE code_fournisseur = 'FOUR-003')),
('ACHAT', 85000.0000, 'MGA', '2025-01-01', NULL, (SELECT id_article FROM article WHERE code_article = 'ART-017'), (SELECT id_fournisseur FROM fournisseur WHERE code_fournisseur = 'FOUR-003')),
('ACHAT', 45000.0000, 'MGA', '2025-01-01', NULL, (SELECT id_article FROM article WHERE code_article = 'ART-018'), (SELECT id_fournisseur FROM fournisseur WHERE code_fournisseur = 'FOUR-003')),
('ACHAT', 1800000.0000, 'MGA', '2025-01-01', NULL, (SELECT id_article FROM article WHERE code_article = 'ART-019'), (SELECT id_fournisseur FROM fournisseur WHERE code_fournisseur = 'FOUR-003')),
('ACHAT', 180000.0000, 'MGA', '2025-01-01', NULL, (SELECT id_article FROM article WHERE code_article = 'ART-020'), (SELECT id_fournisseur FROM fournisseur WHERE code_fournisseur = 'FOUR-003'));

-- Prix du matériel informatique chez InfoTech (concurrent)
('ACHAT', 2750000.0000, 'MGA', '2025-01-01', NULL, (SELECT id_article FROM article WHERE code_article = 'ART-011'), (SELECT id_fournisseur FROM fournisseur WHERE code_fournisseur = 'FOUR-005')),
('ACHAT', 4400000.0000, 'MGA', '2025-01-01', NULL, (SELECT id_article FROM article WHERE code_article = 'ART-012'), (SELECT id_fournisseur FROM fournisseur WHERE code_fournisseur = 'FOUR-005')),
('ACHAT', 15000.0000, 'MGA', '2025-01-01', NULL, (SELECT id_article FROM article WHERE code_article = 'ART-021'), (SELECT id_fournisseur FROM fournisseur WHERE code_fournisseur = 'FOUR-005')),
('ACHAT', 22000.0000, 'MGA', '2025-01-01', NULL, (SELECT id_article FROM article WHERE code_article = 'ART-022'), (SELECT id_fournisseur FROM fournisseur WHERE code_fournisseur = 'FOUR-005')),
('ACHAT', 180000.0000, 'MGA', '2025-01-01', NULL, (SELECT id_article FROM article WHERE code_article = 'ART-023'), (SELECT id_fournisseur FROM fournisseur WHERE code_fournisseur = 'FOUR-005')),
('ACHAT', 350000.0000, 'MGA', '2025-01-01', NULL, (SELECT id_article FROM article WHERE code_article = 'ART-024'), (SELECT id_fournisseur FROM fournisseur WHERE code_fournisseur = 'FOUR-005')),

-- Prix des produits d'entretien chez CleanPro
('ACHAT', 35000.0000, 'MGA', '2025-01-01', NULL, (SELECT id_article FROM article WHERE code_article = 'ART-025'), (SELECT id_fournisseur FROM fournisseur WHERE code_fournisseur = 'FOUR-004')),
('ACHAT', 12000.0000, 'MGA', '2025-01-01', NULL, (SELECT id_article FROM article WHERE code_article = 'ART-026'), (SELECT id_fournisseur FROM fournisseur WHERE code_fournisseur = 'FOUR-004')),
('ACHAT', 18000.0000, 'MGA', '2025-01-01', NULL, (SELECT id_article FROM article WHERE code_article = 'ART-027'), (SELECT id_fournisseur FROM fournisseur WHERE code_fournisseur = 'FOUR-004')),
('ACHAT', 95000.0000, 'MGA', '2025-01-01', NULL, (SELECT id_article FROM article WHERE code_article = 'ART-028'), (SELECT id_fournisseur FROM fournisseur WHERE code_fournisseur = 'FOUR-004')),
('ACHAT', 8500.0000, 'MGA', '2025-01-01', NULL, (SELECT id_article FROM article WHERE code_article = 'ART-029'), (SELECT id_fournisseur FROM fournisseur WHERE code_fournisseur = 'FOUR-004')),
('ACHAT', 25000.0000, 'MGA', '2025-01-01', NULL, (SELECT id_article FROM article WHERE code_article = 'ART-030'), (SELECT id_fournisseur FROM fournisseur WHERE code_fournisseur = 'FOUR-004')),

-- Prix des consommables chez MadaFood
('ACHAT', 45000.0000, 'MGA', '2025-01-01', NULL, (SELECT id_article FROM article WHERE code_article = 'ART-031'), (SELECT id_fournisseur FROM fournisseur WHERE code_fournisseur = 'FOUR-006')),
('ACHAT', 15000.0000, 'MGA', '2025-01-01', NULL, (SELECT id_article FROM article WHERE code_article = 'ART-032'), (SELECT id_fournisseur FROM fournisseur WHERE code_fournisseur = 'FOUR-006')),
('ACHAT', 5000.0000, 'MGA', '2025-01-01', NULL, (SELECT id_article FROM article WHERE code_article = 'ART-033'), (SELECT id_fournisseur FROM fournisseur WHERE code_fournisseur = 'FOUR-006')),
('ACHAT', 2500.0000, 'MGA', '2025-01-01', NULL, (SELECT id_article FROM article WHERE code_article = 'ART-034'), (SELECT id_fournisseur FROM fournisseur WHERE code_fournisseur = 'FOUR-006')),
('ACHAT', 12000.0000, 'MGA', '2025-01-01', NULL, (SELECT id_article FROM article WHERE code_article = 'ART-035'), (SELECT id_fournisseur FROM fournisseur WHERE code_fournisseur = 'FOUR-006')),

-- Prix des consommables chez SOMAPRO (alternative)
('ACHAT', 48000.0000, 'MGA', '2025-01-01', NULL, (SELECT id_article FROM article WHERE code_article = 'ART-031'), (SELECT id_fournisseur FROM fournisseur WHERE code_fournisseur = 'FOUR-001')),
('ACHAT', 16000.0000, 'MGA', '2025-01-01', NULL, (SELECT id_article FROM article WHERE code_article = 'ART-032'), (SELECT id_fournisseur FROM fournisseur WHERE code_fournisseur = 'FOUR-001')),
('ACHAT', 4800.0000, 'MGA', '2025-01-01', NULL, (SELECT id_article FROM article WHERE code_article = 'ART-033'), (SELECT id_fournisseur FROM fournisseur WHERE code_fournisseur = 'FOUR-001'));

-- ============================================================================
-- FIN DES DONNEES DE TEST
-- ============================================================================
