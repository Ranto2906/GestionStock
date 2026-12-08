-- Script de création des données de base pour Sites et Dépôts
-- Adapté à la structure réelle de la base de données

-- 1. Entité Légale (colonne: nom, code)
INSERT INTO entite_legale (code, nom, adresse, code_postal, ville, pays, active, created_at)
VALUES ('ENT-001', 'Ma Société SARL', '123 Rue du Commerce', '101', 'Antananarivo', 'Madagascar', true, NOW())
ON CONFLICT (code) DO NOTHING;

-- 2. Type de Site (colonne: nom_type_site)
INSERT INTO type_site (code, nom_type_site) 
VALUES ('SIEGE', 'Siège Social')
ON CONFLICT DO NOTHING;

INSERT INTO type_site (code, nom_type_site) 
VALUES ('AGENCE', 'Agence')
ON CONFLICT DO NOTHING;

INSERT INTO type_site (code, nom_type_site) 
VALUES ('ENTREPOT', 'Entrepôt')
ON CONFLICT DO NOTHING;

-- 3. Sites
-- On récupère les IDs dynamiquement
INSERT INTO site (code, nom, adresse, active, id_entite_legale, id_type_site)
SELECT 'SITE-SIEGE', 'Siège Principal', '123 Rue du Commerce, Antananarivo', true, 
       e.id_entite_legale, t.id_type_site
FROM entite_legale e, type_site t
WHERE e.code = 'ENT-001' AND t.code = 'SIEGE'
ON CONFLICT (code) DO NOTHING;

INSERT INTO site (code, nom, adresse, active, id_entite_legale, id_type_site)
SELECT 'SITE-ENT01', 'Entrepôt Central', 'Zone Industrielle, Tanjombato', true, 
       e.id_entite_legale, t.id_type_site
FROM entite_legale e, type_site t
WHERE e.code = 'ENT-001' AND t.code = 'ENTREPOT'
ON CONFLICT (code) DO NOTHING;

-- 4. Dépôts
INSERT INTO depot (code_depot, nom_depot, type_depot, active, site_id)
SELECT 'DEP-SIEGE-01', 'Dépôt Siège Principal', 'PRINCIPAL', true, s.id_site
FROM site s WHERE s.code = 'SITE-SIEGE'
ON CONFLICT DO NOTHING;

INSERT INTO depot (code_depot, nom_depot, type_depot, active, site_id)
SELECT 'DEP-ENT-01', 'Dépôt Entrepôt Central', 'PRINCIPAL', true, s.id_site
FROM site s WHERE s.code = 'SITE-ENT01'
ON CONFLICT DO NOTHING;

INSERT INTO depot (code_depot, nom_depot, type_depot, active, site_id)
SELECT 'DEP-ENT-02', 'Dépôt Secondaire', 'SECONDAIRE', true, s.id_site
FROM site s WHERE s.code = 'SITE-ENT01'
ON CONFLICT DO NOTHING;

-- 5. Emplacements dans les dépôts
INSERT INTO emplacement (code_emplacement, nom_emplacement, capacite_max, active, id_depot)
SELECT 'EMP-A1', 'Zone A - Rangée 1', 1000, true, d.id_depot
FROM depot d WHERE d.code_depot = 'DEP-SIEGE-01'
ON CONFLICT DO NOTHING;

INSERT INTO emplacement (code_emplacement, nom_emplacement, capacite_max, active, id_depot)
SELECT 'EMP-A2', 'Zone A - Rangée 2', 1000, true, d.id_depot
FROM depot d WHERE d.code_depot = 'DEP-SIEGE-01'
ON CONFLICT DO NOTHING;

INSERT INTO emplacement (code_emplacement, nom_emplacement, capacite_max, active, id_depot)
SELECT 'EMP-B1', 'Zone B - Rangée 1', 2000, true, d.id_depot
FROM depot d WHERE d.code_depot = 'DEP-ENT-01'
ON CONFLICT DO NOTHING;

INSERT INTO emplacement (code_emplacement, nom_emplacement, capacite_max, active, id_depot)
SELECT 'EMP-B2', 'Zone B - Rangée 2', 2000, true, d.id_depot
FROM depot d WHERE d.code_depot = 'DEP-ENT-01'
ON CONFLICT DO NOTHING;

-- Afficher les résultats
SELECT 'Entités légales:' as info;
SELECT id_entite_legale, code, nom FROM entite_legale;

SELECT 'Types de site:' as info;
SELECT id_type_site, code, nom_type_site FROM type_site;

SELECT 'Sites:' as info;
SELECT id_site, code, nom FROM site;

SELECT 'Dépôts:' as info;
SELECT id_depot, code_depot, nom_depot, site_id FROM depot;
