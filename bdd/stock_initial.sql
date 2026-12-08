-- Script pour ajouter du stock initial aux articles
-- Exécuter après avoir créé les articles et les dépôts/emplacements

-- D'abord, créer un lot par défaut si nécessaire
INSERT INTO lot_article (numero_lot, date_reception, statut, created_at)
SELECT 'LOT-INIT-001', CURRENT_DATE, 'ACTIF', CURRENT_DATE
WHERE NOT EXISTS (SELECT 1 FROM lot_article WHERE numero_lot = 'LOT-INIT-001');

-- Vérifier qu'un dépôt et emplacement existent
-- Si pas de dépôt, en créer un
INSERT INTO depot (nom_depot, code_depot, actif, created_at)
SELECT 'Dépôt Principal', 'DEP-001', true, CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM depot);

-- Si pas d'emplacement, en créer un
INSERT INTO emplacement (code_emplacement, zone, allee, etagere, niveau, actif, id_depot)
SELECT 'EMP-A1', 'Zone A', 'A', '1', '1', true, d.id_depot
FROM depot d
WHERE d.code_depot = 'DEP-001'
  AND NOT EXISTS (SELECT 1 FROM emplacement WHERE code_emplacement = 'EMP-A1');

-- Fonction pour ajouter du stock à un article
-- Pour chaque article, ajouter du stock initial

-- Ajouter du stock pour les articles existants
INSERT INTO stock (id_article, id_depot, id_emplacement, id_lot_article, 
                   quantite_disponible, quantite_reservee, quantite_bloquee, 
                   cout_unitaire, date_entree, created_at)
SELECT 
    a.id_article,
    d.id_depot,
    e.id_emplacement,
    l.id_lot_article,
    CASE 
        WHEN a.designation ILIKE '%papier%' THEN 500
        WHEN a.designation ILIKE '%stylo%' THEN 200
        WHEN a.designation ILIKE '%cartouche%' THEN 50
        WHEN a.designation ILIKE '%ciment%' THEN 100
        WHEN a.designation ILIKE '%fer%' THEN 80
        ELSE 100
    END as quantite_disponible,
    0 as quantite_reservee,
    0 as quantite_bloquee,
    CASE 
        WHEN a.designation ILIKE '%papier%' THEN 15000
        WHEN a.designation ILIKE '%stylo%' THEN 500
        WHEN a.designation ILIKE '%cartouche%' THEN 85000
        WHEN a.designation ILIKE '%ciment%' THEN 32000
        WHEN a.designation ILIKE '%fer%' THEN 45000
        ELSE 10000
    END as cout_unitaire,
    CURRENT_DATE,
    CURRENT_TIMESTAMP
FROM article a
CROSS JOIN (SELECT id_depot FROM depot LIMIT 1) d
CROSS JOIN (SELECT id_emplacement FROM emplacement LIMIT 1) e
CROSS JOIN (SELECT id_lot_article FROM lot_article WHERE numero_lot = 'LOT-INIT-001' LIMIT 1) l
WHERE NOT EXISTS (
    SELECT 1 FROM stock s WHERE s.id_article = a.id_article
);

-- Créer les mouvements d'entrée correspondants
INSERT INTO mouvement_stock (reference_document, type_mouvement, quantite, sens, 
                             cout_unitaire, valeur, date_mouvement, commentaire,
                             id_article, id_depot, id_emplacement, id_lot_article)
SELECT 
    'INIT-' || a.code_article,
    'INVENTAIRE_INITIAL',
    s.quantite_disponible,
    'E',
    s.cout_unitaire,
    s.quantite_disponible * s.cout_unitaire,
    CURRENT_TIMESTAMP,
    'Stock initial importé',
    a.id_article,
    s.id_depot,
    s.id_emplacement,
    s.id_lot_article
FROM stock s
JOIN article a ON a.id_article = s.id_article
WHERE NOT EXISTS (
    SELECT 1 FROM mouvement_stock m 
    WHERE m.id_article = a.id_article 
    AND m.type_mouvement = 'INVENTAIRE_INITIAL'
);

-- Vérification: afficher le stock créé
SELECT 
    a.code_article,
    a.designation,
    s.quantite_disponible,
    a.unite_stock,
    s.cout_unitaire as "Prix unitaire",
    d.nom_depot
FROM stock s
JOIN article a ON a.id_article = s.id_article
JOIN depot d ON d.id_depot = s.id_depot
ORDER BY a.designation;
