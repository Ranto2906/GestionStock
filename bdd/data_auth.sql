-- Active: 1767941341411@@127.0.0.1@5432@gestion_stock
-- ============================================
-- DONNÉES D'AUTHENTIFICATION ET AUTORISATION
-- GestionStock - Janvier 2026
-- ============================================

-- ============================================
-- 0. STRUCTURES ORGANISATIONNELLES
-- ============================================

-- ----------------------------------------
-- ENTITÉS LÉGALES
-- ----------------------------------------
INSERT INTO
    entite_legale (
        code,
        nom,
        adresse,
        ville,
        code_postal,
        pays,
        active
    )
VALUES (
        'ENT-HOLDING',
        'Groupe StockMaster Holding',
        '1 Avenue des Champs-Élysées',
        'Paris',
        '75008',
        'France',
        true
    ),
    (
        'ENT-FRANCE',
        'StockMaster France SAS',
        '25 Rue de la Logistique',
        'Lyon',
        '69003',
        'France',
        true
    ),
    (
        'ENT-NORD',
        'StockMaster Nord SARL',
        '10 Boulevard Industriel',
        'Lille',
        '59000',
        'France',
        true
    ),
    (
        'ENT-SUD',
        'StockMaster Sud SAS',
        '45 Avenue du Commerce',
        'Marseille',
        '13008',
        'France',
        true
    ),
    (
        'ENT-EXPORT',
        'StockMaster Export SA',
        '5 Quai des Exportations',
        'Le Havre',
        '76600',
        'France',
        true
    ),
    (
        'ENT-SERVICES',
        'StockMaster Services',
        '12 Rue du Support',
        'Nantes',
        '44000',
        'France',
        false
    );

-- ----------------------------------------
-- TYPES DE SITES
-- ----------------------------------------
INSERT INTO
    type_site (nom_type_site, code)
VALUES ('Siège Social', 'SIEGE'),
    (
        'Entrepôt Principal',
        'ENTREPOT_PRINCIPAL'
    ),
    (
        'Entrepôt Secondaire',
        'ENTREPOT_SECONDAIRE'
    ),
    ('Point de Vente', 'PDV'),
    (
        'Centre de Distribution',
        'DISTRIB'
    ),
    (
        'Plateforme Logistique',
        'PLATEFORME'
    ),
    (
        'Bureau Commercial',
        'BUREAU_COMMERCIAL'
    ),
    ('Atelier', 'ATELIER');

-- ----------------------------------------
-- DÉPARTEMENTS
-- ----------------------------------------
INSERT INTO
    departements (nom_departement)
VALUES ('Direction Générale'),
    (
        'Direction Administrative et Financière'
    ),
    ('Direction des Achats'),
    ('Direction Commerciale'),
    ('Direction Logistique'),
    ('Ressources Humaines'),
    ('Comptabilité'),
    ('Achats'),
    ('Ventes'),
    ('Logistique et Stock'),
    ('Qualité'),
    ('Informatique'),
    ('Service Client'),
    ('Marketing'),
    ('Juridique');

-- ============================================
-- 1. RÔLES
-- ============================================
INSERT INTO
    role (
        code_role,
        nom,
        description,
        niveau_hierarchique
    )
VALUES
    -- Niveau Direction (niveau 5)
    (
        'ADMIN',
        'Administrateur Système',
        'Accès complet à toutes les fonctionnalités du système',
        5
    ),
    (
        'DIRECTEUR_GENERAL',
        'Directeur Général',
        'Supervision globale de l''entreprise',
        5
    ),

-- Niveau Management (niveau 4)
(
    'DIRECTEUR_ACHATS',
    'Directeur des Achats',
    'Responsable du département achats',
    4
),
(
    'DIRECTEUR_VENTES',
    'Directeur des Ventes',
    'Responsable du département ventes',
    4
),
(
    'DIRECTEUR_LOGISTIQUE',
    'Directeur Logistique',
    'Responsable de la logistique et des stocks',
    4
),
(
    'DIRECTEUR_FINANCIER',
    'Directeur Financier',
    'Responsable des finances et comptabilité',
    4
),

-- Niveau Responsable (niveau 3)
(
    'RESP_STOCK',
    'Responsable Stock',
    'Gestion des stocks et inventaires',
    3
),
(
    'RESP_DEPOT',
    'Responsable Dépôt',
    'Gestion d''un dépôt spécifique',
    3
),
(
    'RESP_ACHAT',
    'Responsable Achats',
    'Validation et suivi des achats',
    3
),
(
    'RESP_COMMERCIAL',
    'Responsable Commercial',
    'Supervision de l''équipe commerciale',
    3
),
(
    'CHEF_COMPTABLE',
    'Chef Comptable',
    'Supervision de la comptabilité',
    3
),

-- Niveau Opérationnel (niveau 2)
(
    'ACHETEUR',
    'Acheteur',
    'Création et suivi des commandes fournisseurs',
    2
),
(
    'COMMERCIAL',
    'Commercial',
    'Gestion des clients et commandes clients',
    2
),
(
    'MAGASINIER',
    'Magasinier',
    'Opérations de stock (entrées/sorties)',
    2
),
(
    'COMPTABLE',
    'Comptable',
    'Gestion des factures et paiements',
    2
),
(
    'PREPARATEUR',
    'Préparateur de Commandes',
    'Préparation des livraisons',
    2
),
(
    'TRESORIER',
    'Trésorier',
    'Gestion de la trésorerie et des paiements',
    2
),

-- Niveau Externe (niveau 1)
(
    'CONSULTANT',
    'Consultant',
    'Consultation des données sans modification',
    1
),
(
    'AUDITEUR',
    'Auditeur',
    'Accès en lecture pour audit',
    1
),
(
    'FOURNISSEUR',
    'Fournisseur',
    'Accès portail fournisseur pour consultation et réponse proformas',
    1
);

-- ============================================
-- 2. UTILISATEURS
-- ============================================
INSERT INTO
    utilisateur (username, actif)
VALUES
    -- Direction
    ('admin', true),
    ('j.dupont', true), -- Directeur Général

-- Management
('m.martin', true), -- Directeur Achats
('s.bernard', true), -- Directeur Ventes
('p.robert', true), -- Directeur Logistique
('c.richard', true), -- Directeur Financier

-- Responsables
('l.moreau', true), -- Responsable Stock
('a.simon', true), -- Responsable Dépôt Principal
('n.laurent', true), -- Responsable Dépôt Secondaire
('f.lefevre', true), -- Responsable Achats
('d.garcia', true), -- Responsable Commercial
('e.martinez', true), -- Chef Comptable

-- Opérationnels Achats
('k.anderson', true), -- Acheteur 1
('r.thomas', true), -- Acheteur 2
('h.jackson', true), -- Acheteur 3

-- Commerciaux
('v.wilson', true), -- Commercial 1
('g.moore', true), -- Commercial 2
('b.taylor', true), -- Commercial 3
('w.white', true), -- Commercial 4

-- Magasiniers
('y.harris', true), -- Magasinier 1
('z.clark', true), -- Magasinier 2
('q.lewis', true), -- Magasinier 3
('u.walker', true), -- Magasinier 4

-- Préparateurs
('i.hall', true), -- Préparateur 1
('o.allen', true), -- Préparateur 2

-- Comptabilité
('t.young', true), -- Comptable 1
('j.king', true), -- Comptable 2

-- Consultation
('audit.externe', true), -- Auditeur externe
('consultant.erp', false);
-- Consultant ERP (inactif)

-- ============================================
-- 3. ATTRIBUTION DES RÔLES AUX UTILISATEURS
-- ============================================
INSERT INTO
    utilisateur_role (
        date_debut,
        date_fin,
        justification,
        delegue_par,
        id_role,
        id_utilisateur
    )
VALUES
    -- Admin système
    (
        '2024-01-01',
        NULL,
        'Administrateur principal du système',
        NULL,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'ADMIN'
        ),
        (
            SELECT id_utilisateur
            FROM utilisateur
            WHERE
                username = 'admin'
        )
    ),

-- Directeur Général
(
    '2024-01-01',
    NULL,
    'Nomination au poste de DG',
    NULL,
    (
        SELECT id_role
        FROM role
        WHERE
            code_role = 'DIRECTEUR_GENERAL'
    ),
    (
        SELECT id_utilisateur
        FROM utilisateur
        WHERE
            username = 'j.dupont'
    )
),

-- Directeurs de département
(
    '2024-01-15',
    NULL,
    'Nomination Directeur Achats',
    NULL,
    (
        SELECT id_role
        FROM role
        WHERE
            code_role = 'DIRECTEUR_ACHATS'
    ),
    (
        SELECT id_utilisateur
        FROM utilisateur
        WHERE
            username = 'm.martin'
    )
),
(
    '2024-01-15',
    NULL,
    'Nomination Directeur Ventes',
    NULL,
    (
        SELECT id_role
        FROM role
        WHERE
            code_role = 'DIRECTEUR_VENTES'
    ),
    (
        SELECT id_utilisateur
        FROM utilisateur
        WHERE
            username = 's.bernard'
    )
),
(
    '2024-01-15',
    NULL,
    'Nomination Directeur Logistique',
    NULL,
    (
        SELECT id_role
        FROM role
        WHERE
            code_role = 'DIRECTEUR_LOGISTIQUE'
    ),
    (
        SELECT id_utilisateur
        FROM utilisateur
        WHERE
            username = 'p.robert'
    )
),
(
    '2024-01-15',
    NULL,
    'Nomination Directeur Financier',
    NULL,
    (
        SELECT id_role
        FROM role
        WHERE
            code_role = 'DIRECTEUR_FINANCIER'
    ),
    (
        SELECT id_utilisateur
        FROM utilisateur
        WHERE
            username = 'c.richard'
    )
),

-- Responsables
(
    '2024-02-01',
    NULL,
    'Promotion Responsable Stock',
    NULL,
    (
        SELECT id_role
        FROM role
        WHERE
            code_role = 'RESP_STOCK'
    ),
    (
        SELECT id_utilisateur
        FROM utilisateur
        WHERE
            username = 'l.moreau'
    )
),
(
    '2024-02-01',
    NULL,
    'Affectation Responsable Dépôt Principal',
    NULL,
    (
        SELECT id_role
        FROM role
        WHERE
            code_role = 'RESP_DEPOT'
    ),
    (
        SELECT id_utilisateur
        FROM utilisateur
        WHERE
            username = 'a.simon'
    )
),
(
    '2024-03-01',
    NULL,
    'Affectation Responsable Dépôt Secondaire',
    NULL,
    (
        SELECT id_role
        FROM role
        WHERE
            code_role = 'RESP_DEPOT'
    ),
    (
        SELECT id_utilisateur
        FROM utilisateur
        WHERE
            username = 'n.laurent'
    )
),
(
    '2024-02-01',
    NULL,
    'Affectation Responsable Achats',
    NULL,
    (
        SELECT id_role
        FROM role
        WHERE
            code_role = 'RESP_ACHAT'
    ),
    (
        SELECT id_utilisateur
        FROM utilisateur
        WHERE
            username = 'f.lefevre'
    )
),
(
    '2024-02-01',
    NULL,
    'Affectation Responsable Commercial',
    NULL,
    (
        SELECT id_role
        FROM role
        WHERE
            code_role = 'RESP_COMMERCIAL'
    ),
    (
        SELECT id_utilisateur
        FROM utilisateur
        WHERE
            username = 'd.garcia'
    )
),
(
    '2024-02-01',
    NULL,
    'Affectation Chef Comptable',
    NULL,
    (
        SELECT id_role
        FROM role
        WHERE
            code_role = 'CHEF_COMPTABLE'
    ),
    (
        SELECT id_utilisateur
        FROM utilisateur
        WHERE
            username = 'e.martinez'
    )
),

-- Acheteurs
(
    '2024-03-01',
    NULL,
    'Embauche Acheteur',
    NULL,
    (
        SELECT id_role
        FROM role
        WHERE
            code_role = 'ACHETEUR'
    ),
    (
        SELECT id_utilisateur
        FROM utilisateur
        WHERE
            username = 'k.anderson'
    )
),
(
    '2024-03-15',
    NULL,
    'Embauche Acheteur',
    NULL,
    (
        SELECT id_role
        FROM role
        WHERE
            code_role = 'ACHETEUR'
    ),
    (
        SELECT id_utilisateur
        FROM utilisateur
        WHERE
            username = 'r.thomas'
    )
),
(
    '2024-06-01',
    NULL,
    'Embauche Acheteur',
    NULL,
    (
        SELECT id_role
        FROM role
        WHERE
            code_role = 'ACHETEUR'
    ),
    (
        SELECT id_utilisateur
        FROM utilisateur
        WHERE
            username = 'h.jackson'
    )
),

-- Commerciaux
(
    '2024-02-15',
    NULL,
    'Embauche Commercial',
    NULL,
    (
        SELECT id_role
        FROM role
        WHERE
            code_role = 'COMMERCIAL'
    ),
    (
        SELECT id_utilisateur
        FROM utilisateur
        WHERE
            username = 'v.wilson'
    )
),
(
    '2024-02-15',
    NULL,
    'Embauche Commercial',
    NULL,
    (
        SELECT id_role
        FROM role
        WHERE
            code_role = 'COMMERCIAL'
    ),
    (
        SELECT id_utilisateur
        FROM utilisateur
        WHERE
            username = 'g.moore'
    )
),
(
    '2024-04-01',
    NULL,
    'Embauche Commercial',
    NULL,
    (
        SELECT id_role
        FROM role
        WHERE
            code_role = 'COMMERCIAL'
    ),
    (
        SELECT id_utilisateur
        FROM utilisateur
        WHERE
            username = 'b.taylor'
    )
),
(
    '2024-07-01',
    NULL,
    'Embauche Commercial',
    NULL,
    (
        SELECT id_role
        FROM role
        WHERE
            code_role = 'COMMERCIAL'
    ),
    (
        SELECT id_utilisateur
        FROM utilisateur
        WHERE
            username = 'w.white'
    )
),

-- Magasiniers
(
    '2024-02-01',
    NULL,
    'Embauche Magasinier',
    NULL,
    (
        SELECT id_role
        FROM role
        WHERE
            code_role = 'MAGASINIER'
    ),
    (
        SELECT id_utilisateur
        FROM utilisateur
        WHERE
            username = 'y.harris'
    )
),
(
    '2024-02-01',
    NULL,
    'Embauche Magasinier',
    NULL,
    (
        SELECT id_role
        FROM role
        WHERE
            code_role = 'MAGASINIER'
    ),
    (
        SELECT id_utilisateur
        FROM utilisateur
        WHERE
            username = 'z.clark'
    )
),
(
    '2024-05-01',
    NULL,
    'Embauche Magasinier',
    NULL,
    (
        SELECT id_role
        FROM role
        WHERE
            code_role = 'MAGASINIER'
    ),
    (
        SELECT id_utilisateur
        FROM utilisateur
        WHERE
            username = 'q.lewis'
    )
),
(
    '2024-08-01',
    NULL,
    'Embauche Magasinier',
    NULL,
    (
        SELECT id_role
        FROM role
        WHERE
            code_role = 'MAGASINIER'
    ),
    (
        SELECT id_utilisateur
        FROM utilisateur
        WHERE
            username = 'u.walker'
    )
),

-- Préparateurs
(
    '2024-03-01',
    NULL,
    'Embauche Préparateur',
    NULL,
    (
        SELECT id_role
        FROM role
        WHERE
            code_role = 'PREPARATEUR'
    ),
    (
        SELECT id_utilisateur
        FROM utilisateur
        WHERE
            username = 'i.hall'
    )
),
(
    '2024-06-01',
    NULL,
    'Embauche Préparateur',
    NULL,
    (
        SELECT id_role
        FROM role
        WHERE
            code_role = 'PREPARATEUR'
    ),
    (
        SELECT id_utilisateur
        FROM utilisateur
        WHERE
            username = 'o.allen'
    )
),

-- Comptables
(
    '2024-02-15',
    NULL,
    'Embauche Comptable',
    NULL,
    (
        SELECT id_role
        FROM role
        WHERE
            code_role = 'COMPTABLE'
    ),
    (
        SELECT id_utilisateur
        FROM utilisateur
        WHERE
            username = 't.young'
    )
),
(
    '2024-04-01',
    NULL,
    'Embauche Comptable',
    NULL,
    (
        SELECT id_role
        FROM role
        WHERE
            code_role = 'COMPTABLE'
    ),
    (
        SELECT id_utilisateur
        FROM utilisateur
        WHERE
            username = 'j.king'
    )
),

-- Auditeur
(
    '2025-01-01',
    '2025-12-31',
    'Mission audit annuel 2025',
    NULL,
    (
        SELECT id_role
        FROM role
        WHERE
            code_role = 'AUDITEUR'
    ),
    (
        SELECT id_utilisateur
        FROM utilisateur
        WHERE
            username = 'audit.externe'
    )
),

-- Délégation temporaire : Commercial devient aussi Responsable Commercial pendant vacances
(
    '2025-12-15',
    '2026-01-15',
    'Intérim pendant congés D. Garcia',
    (
        SELECT id_utilisateur
        FROM utilisateur
        WHERE
            username = 'd.garcia'
    ),
    (
        SELECT id_role
        FROM role
        WHERE
            code_role = 'RESP_COMMERCIAL'
    ),
    (
        SELECT id_utilisateur
        FROM utilisateur
        WHERE
            username = 'v.wilson'
    )
);

-- ============================================
-- 4. RÈGLES D'ACCÈS PAR RÔLE
-- ============================================

-- ----------------------------------------
-- ADMIN - Accès total
-- ----------------------------------------
INSERT INTO
    regle_acces (
        module_,
        action,
        condition_type,
        condition_valeur,
        condition_operateur,
        actif,
        id_role
    )
VALUES (
        '*',
        '*',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'ADMIN'
        )
    );

-- ----------------------------------------
-- DIRECTEUR GÉNÉRAL - Accès total en lecture, validation sur montants élevés
-- ----------------------------------------
INSERT INTO
    regle_acces (
        module_,
        action,
        condition_type,
        condition_valeur,
        condition_operateur,
        actif,
        id_role
    )
VALUES (
        '*',
        'LIRE',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'DIRECTEUR_GENERAL'
        )
    ),
    (
        '*',
        'VALIDER',
        'MONTANT',
        '100000',
        '>=',
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'DIRECTEUR_GENERAL'
        )
    ),
    (
        'TABLEAU_BORD',
        '*',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'DIRECTEUR_GENERAL'
        )
    ),
    (
        'KPI',
        '*',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'DIRECTEUR_GENERAL'
        )
    );

-- ----------------------------------------
-- DIRECTEUR ACHATS
-- ----------------------------------------
INSERT INTO
    regle_acces (
        module_,
        action,
        condition_type,
        condition_valeur,
        condition_operateur,
        actif,
        id_role
    )
VALUES (
        'DEMANDE_ACHAT',
        '*',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'DIRECTEUR_ACHATS'
        )
    ),
    (
        'BON_COMMANDE',
        '*',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'DIRECTEUR_ACHATS'
        )
    ),
    (
        'BON_COMMANDE',
        'VALIDER',
        'MONTANT',
        '50000',
        '>=',
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'DIRECTEUR_ACHATS'
        )
    ),
    (
        'FOURNISSEUR',
        '*',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'DIRECTEUR_ACHATS'
        )
    ),
    (
        'RECEPTION',
        'LIRE',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'DIRECTEUR_ACHATS'
        )
    ),
    (
        'FACTURE_FOURNISSEUR',
        '*',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'DIRECTEUR_ACHATS'
        )
    ),
    (
        'KPI_ACHATS',
        '*',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'DIRECTEUR_ACHATS'
        )
    ),
    (
        'DEVIS_ACHAT',
        '*',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'DIRECTEUR_ACHATS'
        )
    );

-- ----------------------------------------
-- DIRECTEUR VENTES
-- ----------------------------------------
INSERT INTO
    regle_acces (
        module_,
        action,
        condition_type,
        condition_valeur,
        condition_operateur,
        actif,
        id_role
    )
VALUES (
        'CLIENT',
        '*',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'DIRECTEUR_VENTES'
        )
    ),
    (
        'COMMANDE_CLIENT',
        '*',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'DIRECTEUR_VENTES'
        )
    ),
    (
        'COMMANDE_CLIENT',
        'VALIDER_REMISE',
        'TAUX_REMISE',
        '20',
        '>=',
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'DIRECTEUR_VENTES'
        )
    ),
    (
        'DEVIS_CLIENT',
        '*',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'DIRECTEUR_VENTES'
        )
    ),
    (
        'LIVRAISON',
        'LIRE',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'DIRECTEUR_VENTES'
        )
    ),
    (
        'FACTURE_CLIENT',
        '*',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'DIRECTEUR_VENTES'
        )
    ),
    (
        'AVOIR',
        '*',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'DIRECTEUR_VENTES'
        )
    ),
    (
        'KPI_VENTES',
        '*',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'DIRECTEUR_VENTES'
        )
    );

-- ----------------------------------------
-- DIRECTEUR LOGISTIQUE
-- ----------------------------------------
INSERT INTO
    regle_acces (
        module_,
        action,
        condition_type,
        condition_valeur,
        condition_operateur,
        actif,
        id_role
    )
VALUES (
        'STOCK',
        '*',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'DIRECTEUR_LOGISTIQUE'
        )
    ),
    (
        'DEPOT',
        '*',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'DIRECTEUR_LOGISTIQUE'
        )
    ),
    (
        'EMPLACEMENT',
        '*',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'DIRECTEUR_LOGISTIQUE'
        )
    ),
    (
        'MOUVEMENT_STOCK',
        '*',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'DIRECTEUR_LOGISTIQUE'
        )
    ),
    (
        'TRANSFERT_STOCK',
        '*',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'DIRECTEUR_LOGISTIQUE'
        )
    ),
    (
        'AJUSTEMENT_STOCK',
        'VALIDER',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'DIRECTEUR_LOGISTIQUE'
        )
    ),
    (
        'INVENTAIRE',
        '*',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'DIRECTEUR_LOGISTIQUE'
        )
    ),
    (
        'RECEPTION',
        '*',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'DIRECTEUR_LOGISTIQUE'
        )
    ),
    (
        'LIVRAISON',
        '*',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'DIRECTEUR_LOGISTIQUE'
        )
    ),
    (
        'KPI_STOCK',
        '*',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'DIRECTEUR_LOGISTIQUE'
        )
    );

-- ----------------------------------------
-- DIRECTEUR FINANCIER
-- ----------------------------------------
INSERT INTO
    regle_acces (
        module_,
        action,
        condition_type,
        condition_valeur,
        condition_operateur,
        actif,
        id_role
    )
VALUES (
        'FACTURE_CLIENT',
        '*',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'DIRECTEUR_FINANCIER'
        )
    ),
    (
        'FACTURE_FOURNISSEUR',
        '*',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'DIRECTEUR_FINANCIER'
        )
    ),
    (
        'PAIEMENT_CLIENT',
        '*',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'DIRECTEUR_FINANCIER'
        )
    ),
    (
        'PAIEMENT_FOURNISSEUR',
        '*',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'DIRECTEUR_FINANCIER'
        )
    ),
    (
        'CAISSE',
        '*',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'DIRECTEUR_FINANCIER'
        )
    ),
    (
        'MOUVEMENT_CAISSE',
        '*',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'DIRECTEUR_FINANCIER'
        )
    ),
    (
        'AVOIR',
        '*',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'DIRECTEUR_FINANCIER'
        )
    ),
    (
        'TRESORERIE',
        '*',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'DIRECTEUR_FINANCIER'
        )
    ),
    (
        'KPI',
        'LIRE',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'DIRECTEUR_FINANCIER'
        )
    );

-- ----------------------------------------
-- RESPONSABLE STOCK
-- ----------------------------------------
INSERT INTO
    regle_acces (
        module_,
        action,
        condition_type,
        condition_valeur,
        condition_operateur,
        actif,
        id_role
    )
VALUES (
        'STOCK',
        '*',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'RESP_STOCK'
        )
    ),
    (
        'MOUVEMENT_STOCK',
        '*',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'RESP_STOCK'
        )
    ),
    (
        'TRANSFERT_STOCK',
        '*',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'RESP_STOCK'
        )
    ),
    (
        'AJUSTEMENT_STOCK',
        'CREER',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'RESP_STOCK'
        )
    ),
    (
        'AJUSTEMENT_STOCK',
        'VALIDER',
        'MONTANT',
        '10000',
        '<',
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'RESP_STOCK'
        )
    ),
    (
        'INVENTAIRE',
        '*',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'RESP_STOCK'
        )
    ),
    (
        'DEPOT',
        'LIRE',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'RESP_STOCK'
        )
    ),
    (
        'EMPLACEMENT',
        '*',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'RESP_STOCK'
        )
    ),
    (
        'ARTICLE',
        'LIRE',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'RESP_STOCK'
        )
    ),
    (
        'KPI_STOCK',
        'LIRE',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'RESP_STOCK'
        )
    );

-- ----------------------------------------
-- RESPONSABLE DÉPÔT
-- ----------------------------------------
INSERT INTO
    regle_acces (
        module_,
        action,
        condition_type,
        condition_valeur,
        condition_operateur,
        actif,
        id_role
    )
VALUES (
        'STOCK',
        'LIRE',
        'DEPOT',
        'AFFECTE',
        '=',
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'RESP_DEPOT'
        )
    ),
    (
        'MOUVEMENT_STOCK',
        '*',
        'DEPOT',
        'AFFECTE',
        '=',
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'RESP_DEPOT'
        )
    ),
    (
        'TRANSFERT_STOCK',
        'CREER',
        'DEPOT',
        'AFFECTE',
        '=',
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'RESP_DEPOT'
        )
    ),
    (
        'RECEPTION',
        '*',
        'DEPOT',
        'AFFECTE',
        '=',
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'RESP_DEPOT'
        )
    ),
    (
        'LIVRAISON',
        '*',
        'DEPOT',
        'AFFECTE',
        '=',
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'RESP_DEPOT'
        )
    ),
    (
        'INVENTAIRE',
        '*',
        'DEPOT',
        'AFFECTE',
        '=',
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'RESP_DEPOT'
        )
    ),
    (
        'EMPLACEMENT',
        '*',
        'DEPOT',
        'AFFECTE',
        '=',
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'RESP_DEPOT'
        )
    );

-- ----------------------------------------
-- RESPONSABLE ACHATS
-- ----------------------------------------
INSERT INTO
    regle_acces (
        module_,
        action,
        condition_type,
        condition_valeur,
        condition_operateur,
        actif,
        id_role
    )
VALUES (
        'DEMANDE_ACHAT',
        '*',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'RESP_ACHAT'
        )
    ),
    (
        'BON_COMMANDE',
        '*',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'RESP_ACHAT'
        )
    ),
    (
        'BON_COMMANDE',
        'VALIDER',
        'MONTANT',
        '20000',
        '<',
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'RESP_ACHAT'
        )
    ),
    (
        'FOURNISSEUR',
        '*',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'RESP_ACHAT'
        )
    ),
    (
        'DEVIS_ACHAT',
        '*',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'RESP_ACHAT'
        )
    ),
    (
        'RECEPTION',
        'LIRE',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'RESP_ACHAT'
        )
    ),
    (
        'ARTICLE',
        'LIRE',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'RESP_ACHAT'
        )
    ),
    (
        'PRIX_ARTICLE',
        '*',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'RESP_ACHAT'
        )
    );

-- ----------------------------------------
-- RESPONSABLE COMMERCIAL
-- ----------------------------------------
INSERT INTO
    regle_acces (
        module_,
        action,
        condition_type,
        condition_valeur,
        condition_operateur,
        actif,
        id_role
    )
VALUES (
        'CLIENT',
        '*',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'RESP_COMMERCIAL'
        )
    ),
    (
        'COMMANDE_CLIENT',
        '*',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'RESP_COMMERCIAL'
        )
    ),
    (
        'COMMANDE_CLIENT',
        'VALIDER_REMISE',
        'TAUX_REMISE',
        '15',
        '<',
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'RESP_COMMERCIAL'
        )
    ),
    (
        'DEVIS_CLIENT',
        '*',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'RESP_COMMERCIAL'
        )
    ),
    (
        'LIVRAISON',
        'LIRE',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'RESP_COMMERCIAL'
        )
    ),
    (
        'FACTURE_CLIENT',
        'LIRE',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'RESP_COMMERCIAL'
        )
    ),
    (
        'STOCK',
        'LIRE',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'RESP_COMMERCIAL'
        )
    ),
    (
        'KPI_VENTES',
        'LIRE',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'RESP_COMMERCIAL'
        )
    );

-- ----------------------------------------
-- CHEF COMPTABLE
-- ----------------------------------------
INSERT INTO
    regle_acces (
        module_,
        action,
        condition_type,
        condition_valeur,
        condition_operateur,
        actif,
        id_role
    )
VALUES (
        'FACTURE_CLIENT',
        '*',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'CHEF_COMPTABLE'
        )
    ),
    (
        'FACTURE_FOURNISSEUR',
        '*',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'CHEF_COMPTABLE'
        )
    ),
    (
        'PAIEMENT_CLIENT',
        '*',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'CHEF_COMPTABLE'
        )
    ),
    (
        'PAIEMENT_FOURNISSEUR',
        '*',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'CHEF_COMPTABLE'
        )
    ),
    (
        'CAISSE',
        '*',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'CHEF_COMPTABLE'
        )
    ),
    (
        'MOUVEMENT_CAISSE',
        '*',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'CHEF_COMPTABLE'
        )
    ),
    (
        'AVOIR',
        '*',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'CHEF_COMPTABLE'
        )
    ),
    (
        'COMMANDE_CLIENT',
        'LIRE',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'CHEF_COMPTABLE'
        )
    ),
    (
        'BON_COMMANDE',
        'LIRE',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'CHEF_COMPTABLE'
        )
    );

-- ----------------------------------------
-- ACHETEUR
-- ----------------------------------------
INSERT INTO
    regle_acces (
        module_,
        action,
        condition_type,
        condition_valeur,
        condition_operateur,
        actif,
        id_role
    )
VALUES (
        'DEMANDE_ACHAT',
        'LIRE',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'ACHETEUR'
        )
    ),
    (
        'BON_COMMANDE',
        'CREER',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'ACHETEUR'
        )
    ),
    (
        'BON_COMMANDE',
        'MODIFIER',
        'STATUT',
        'BROUILLON',
        '=',
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'ACHETEUR'
        )
    ),
    (
        'BON_COMMANDE',
        'LIRE',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'ACHETEUR'
        )
    ),
    (
        'DEVIS_ACHAT',
        'CREER',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'ACHETEUR'
        )
    ),
    (
        'DEVIS_ACHAT',
        'LIRE',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'ACHETEUR'
        )
    ),
    (
        'FOURNISSEUR',
        'LIRE',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'ACHETEUR'
        )
    ),
    (
        'ARTICLE',
        'LIRE',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'ACHETEUR'
        )
    ),
    (
        'PRIX_ARTICLE',
        'LIRE',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'ACHETEUR'
        )
    );

-- ----------------------------------------
-- COMMERCIAL
-- ----------------------------------------
INSERT INTO
    regle_acces (
        module_,
        action,
        condition_type,
        condition_valeur,
        condition_operateur,
        actif,
        id_role
    )
VALUES (
        'CLIENT',
        'LIRE',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'COMMERCIAL'
        )
    ),
    (
        'CLIENT',
        'CREER',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'COMMERCIAL'
        )
    ),
    (
        'CLIENT',
        'MODIFIER',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'COMMERCIAL'
        )
    ),
    (
        'COMMANDE_CLIENT',
        'CREER',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'COMMERCIAL'
        )
    ),
    (
        'COMMANDE_CLIENT',
        'MODIFIER',
        'STATUT',
        'BROUILLON',
        '=',
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'COMMERCIAL'
        )
    ),
    (
        'COMMANDE_CLIENT',
        'LIRE',
        'COMMERCIAL',
        'AFFECTE',
        '=',
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'COMMERCIAL'
        )
    ),
    (
        'DEVIS_CLIENT',
        '*',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'COMMERCIAL'
        )
    ),
    (
        'STOCK',
        'LIRE',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'COMMERCIAL'
        )
    ),
    (
        'ARTICLE',
        'LIRE',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'COMMERCIAL'
        )
    ),
    (
        'LIVRAISON',
        'LIRE',
        'COMMERCIAL',
        'AFFECTE',
        '=',
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'COMMERCIAL'
        )
    );

-- ----------------------------------------
-- MAGASINIER
-- ----------------------------------------
INSERT INTO
    regle_acces (
        module_,
        action,
        condition_type,
        condition_valeur,
        condition_operateur,
        actif,
        id_role
    )
VALUES (
        'STOCK',
        'LIRE',
        'DEPOT',
        'AFFECTE',
        '=',
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'MAGASINIER'
        )
    ),
    (
        'MOUVEMENT_STOCK',
        'CREER',
        'DEPOT',
        'AFFECTE',
        '=',
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'MAGASINIER'
        )
    ),
    (
        'MOUVEMENT_STOCK',
        'LIRE',
        'DEPOT',
        'AFFECTE',
        '=',
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'MAGASINIER'
        )
    ),
    (
        'RECEPTION',
        'CREER',
        'DEPOT',
        'AFFECTE',
        '=',
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'MAGASINIER'
        )
    ),
    (
        'RECEPTION',
        'MODIFIER',
        'DEPOT',
        'AFFECTE',
        '=',
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'MAGASINIER'
        )
    ),
    (
        'RECEPTION',
        'LIRE',
        'DEPOT',
        'AFFECTE',
        '=',
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'MAGASINIER'
        )
    ),
    (
        'INVENTAIRE',
        'COMPTER',
        'DEPOT',
        'AFFECTE',
        '=',
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'MAGASINIER'
        )
    ),
    (
        'INVENTAIRE',
        'LIRE',
        'DEPOT',
        'AFFECTE',
        '=',
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'MAGASINIER'
        )
    ),
    (
        'EMPLACEMENT',
        'LIRE',
        'DEPOT',
        'AFFECTE',
        '=',
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'MAGASINIER'
        )
    ),
    (
        'ARTICLE',
        'LIRE',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'MAGASINIER'
        )
    );

-- ----------------------------------------
-- COMPTABLE
-- ----------------------------------------
INSERT INTO
    regle_acces (
        module_,
        action,
        condition_type,
        condition_valeur,
        condition_operateur,
        actif,
        id_role
    )
VALUES (
        'FACTURE_CLIENT',
        'CREER',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'COMPTABLE'
        )
    ),
    (
        'FACTURE_CLIENT',
        'LIRE',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'COMPTABLE'
        )
    ),
    (
        'FACTURE_FOURNISSEUR',
        'CREER',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'COMPTABLE'
        )
    ),
    (
        'FACTURE_FOURNISSEUR',
        'LIRE',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'COMPTABLE'
        )
    ),
    (
        'FACTURE_FOURNISSEUR',
        'RAPPROCHER',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'COMPTABLE'
        )
    ),
    (
        'PAIEMENT_CLIENT',
        'CREER',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'COMPTABLE'
        )
    ),
    (
        'PAIEMENT_CLIENT',
        'LIRE',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'COMPTABLE'
        )
    ),
    (
        'PAIEMENT_FOURNISSEUR',
        'CREER',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'COMPTABLE'
        )
    ),
    (
        'PAIEMENT_FOURNISSEUR',
        'LIRE',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'COMPTABLE'
        )
    ),
    (
        'MOUVEMENT_CAISSE',
        'CREER',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'COMPTABLE'
        )
    ),
    (
        'MOUVEMENT_CAISSE',
        'LIRE',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'COMPTABLE'
        )
    ),
    (
        'LIVRAISON',
        'LIRE',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'COMPTABLE'
        )
    ),
    (
        'RECEPTION',
        'LIRE',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'COMPTABLE'
        )
    );

-- ----------------------------------------
-- PRÉPARATEUR DE COMMANDES
-- ----------------------------------------
INSERT INTO
    regle_acces (
        module_,
        action,
        condition_type,
        condition_valeur,
        condition_operateur,
        actif,
        id_role
    )
VALUES (
        'LIVRAISON',
        'CREER',
        'DEPOT',
        'AFFECTE',
        '=',
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'PREPARATEUR'
        )
    ),
    (
        'LIVRAISON',
        'MODIFIER',
        'DEPOT',
        'AFFECTE',
        '=',
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'PREPARATEUR'
        )
    ),
    (
        'LIVRAISON',
        'LIRE',
        'DEPOT',
        'AFFECTE',
        '=',
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'PREPARATEUR'
        )
    ),
    (
        'COMMANDE_CLIENT',
        'LIRE',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'PREPARATEUR'
        )
    ),
    (
        'STOCK',
        'LIRE',
        'DEPOT',
        'AFFECTE',
        '=',
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'PREPARATEUR'
        )
    ),
    (
        'EMPLACEMENT',
        'LIRE',
        'DEPOT',
        'AFFECTE',
        '=',
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'PREPARATEUR'
        )
    ),
    (
        'ARTICLE',
        'LIRE',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'PREPARATEUR'
        )
    );

-- ----------------------------------------
-- CONSULTANT (lecture seule)
-- ----------------------------------------
INSERT INTO
    regle_acces (
        module_,
        action,
        condition_type,
        condition_valeur,
        condition_operateur,
        actif,
        id_role
    )
VALUES (
        '*',
        'LIRE',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'CONSULTANT'
        )
    );

-- ----------------------------------------
-- AUDITEUR (lecture seule avec accès audit)
-- ----------------------------------------
INSERT INTO
    regle_acces (
        module_,
        action,
        condition_type,
        condition_valeur,
        condition_operateur,
        actif,
        id_role
    )
VALUES (
        '*',
        'LIRE',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'AUDITEUR'
        )
    ),
    (
        'JOURNAL_AUDIT',
        '*',
        NULL,
        NULL,
        NULL,
        true,
        (
            SELECT id_role
            FROM role
            WHERE
                code_role = 'AUDITEUR'
        )
    );

-- ============================================
-- 5. EXEMPLES DE JOURNAL D'AUDIT
-- ============================================
INSERT INTO
    journal_audit (
        timestamp_,
        module_,
        action,
        entite,
        entite_id,
        ancienne_valeur,
        nouvelle_valeur,
        ip_address,
        user_agent,
        utilisateur_id
    )
VALUES (
        '2025-12-01 09:15:32',
        'UTILISATEUR',
        'CONNEXION',
        'utilisateur',
        1,
        NULL,
        '{"username": "admin", "success": true}',
        '192.168.1.100',
        'Mozilla/5.0 (Windows NT 10.0; Win64; x64)',
        (
            SELECT id_utilisateur
            FROM utilisateur
            WHERE
                username = 'admin'
        )
    ),
    (
        '2025-12-02 10:30:00',
        'BON_COMMANDE',
        'CREATION',
        'bon_commande',
        1,
        NULL,
        '{"numero_bc": "BC-2025-0001", "montant_total": 15000.00, "fournisseur": "FOURNI-001"}',
        '192.168.1.105',
        'Mozilla/5.0',
        (
            SELECT id_utilisateur
            FROM utilisateur
            WHERE
                username = 'k.anderson'
        )
    ),
    (
        '2025-12-02 14:22:15',
        'BON_COMMANDE',
        'VALIDATION',
        'bon_commande',
        1,
        '{"statut": "BROUILLON"}',
        '{"statut": "VALIDE", "valide_par": "f.lefevre"}',
        '192.168.1.110',
        'Mozilla/5.0',
        (
            SELECT id_utilisateur
            FROM utilisateur
            WHERE
                username = 'f.lefevre'
        )
    ),
    (
        '2025-12-03 08:45:00',
        'COMMANDE_CLIENT',
        'CREATION',
        'commande_client',
        1,
        NULL,
        '{"numero_commande": "CMD-2025-0001", "client": "CLI-001", "montant_ttc": 5500.00}',
        '192.168.1.112',
        'Mozilla/5.0',
        (
            SELECT id_utilisateur
            FROM utilisateur
            WHERE
                username = 'v.wilson'
        )
    ),
    (
        '2025-12-03 11:00:00',
        'STOCK',
        'MOUVEMENT',
        'mouvement_stock',
        1,
        '{"quantite_disponible": 100}',
        '{"quantite_disponible": 80, "mouvement": "SORTIE", "quantite": 20}',
        '192.168.1.120',
        'Mozilla/5.0',
        (
            SELECT id_utilisateur
            FROM utilisateur
            WHERE
                username = 'y.harris'
        )
    ),
    (
        '2025-12-05 16:30:45',
        'CLIENT',
        'MODIFICATION',
        'client',
        5,
        '{"plafond_credit": 10000.00}',
        '{"plafond_credit": 25000.00, "motif": "Augmentation suite à bonne relation commerciale"}',
        '192.168.1.112',
        'Mozilla/5.0',
        (
            SELECT id_utilisateur
            FROM utilisateur
            WHERE
                username = 'd.garcia'
        )
    ),
    (
        '2025-12-10 09:00:00',
        'UTILISATEUR_ROLE',
        'DELEGATION',
        'utilisateur_role',
        25,
        NULL,
        '{"delegue_a": "v.wilson", "role": "RESP_COMMERCIAL", "date_debut": "2025-12-15", "date_fin": "2026-01-15", "motif": "Intérim congés"}',
        '192.168.1.115',
        'Mozilla/5.0',
        (
            SELECT id_utilisateur
            FROM utilisateur
            WHERE
                username = 'd.garcia'
        )
    ),
    (
        '2026-01-05 10:15:00',
        'AJUSTEMENT_STOCK',
        'DEMANDE',
        'ajustement_stock',
        1,
        NULL,
        '{"numero_ajustement": "AJS-2026-0001", "type": "INVENTAIRE", "montant_total": 2500.00}',
        '192.168.1.118',
        'Mozilla/5.0',
        (
            SELECT id_utilisateur
            FROM utilisateur
            WHERE
                username = 'l.moreau'
        )
    ),
    (
        '2026-01-10 14:00:00',
        'FACTURE_CLIENT',
        'CREATION',
        'facture_client',
        1,
        NULL,
        '{"numero_facture": "FAC-2026-0001", "montant_ttc": 12500.00, "client": "CLI-003"}',
        '192.168.1.125',
        'Mozilla/5.0',
        (
            SELECT id_utilisateur
            FROM utilisateur
            WHERE
                username = 't.young'
        )
    ),
    (
        '2026-01-15 11:30:00',
        'PAIEMENT_CLIENT',
        'ENREGISTREMENT',
        'paiement_client',
        1,
        NULL,
        '{"numero_paiement": "PAY-2026-0001", "montant": 12500.00, "mode": "VIREMENT", "facture": "FAC-2026-0001"}',
        '192.168.1.125',
        'Mozilla/5.0',
        (
            SELECT id_utilisateur
            FROM utilisateur
            WHERE
                username = 't.young'
        )
    );

-- ============================================
-- 6. SITES
-- ============================================
INSERT INTO
    site (
        code,
        nom,
        adresse,
        active,
        responsable_id,
        id_type_site,
        id_entite_legale
    )
VALUES
    -- Siège Social (Entité Holding)
    (
        'SITE-SIEGE',
        'Siège Social Paris',
        '1 Avenue des Champs-Élysées, 75008 Paris',
        true,
        (
            SELECT id_utilisateur
            FROM utilisateur
            WHERE
                username = 'j.dupont'
        ),
        (
            SELECT id_type_site
            FROM type_site
            WHERE
                code = 'SIEGE'
        ),
        (
            SELECT id_entite_legale
            FROM entite_legale
            WHERE
                code = 'ENT-HOLDING'
        )
    ),

-- Sites Entité France
(
    'SITE-LYON-ENT',
    'Entrepôt Principal Lyon',
    '25 Rue de la Logistique, 69003 Lyon',
    true,
    (
        SELECT id_utilisateur
        FROM utilisateur
        WHERE
            username = 'p.robert'
    ),
    (
        SELECT id_type_site
        FROM type_site
        WHERE
            code = 'ENTREPOT_PRINCIPAL'
    ),
    (
        SELECT id_entite_legale
        FROM entite_legale
        WHERE
            code = 'ENT-FRANCE'
    )
),
(
    'SITE-LYON-BUR',
    'Bureau Commercial Lyon',
    '30 Place Bellecour, 69002 Lyon',
    true,
    (
        SELECT id_utilisateur
        FROM utilisateur
        WHERE
            username = 's.bernard'
    ),
    (
        SELECT id_type_site
        FROM type_site
        WHERE
            code = 'BUREAU_COMMERCIAL'
    ),
    (
        SELECT id_entite_legale
        FROM entite_legale
        WHERE
            code = 'ENT-FRANCE'
    )
),

-- Sites Entité Nord
(
    'SITE-LILLE-ENT',
    'Entrepôt Lille',
    '10 Boulevard Industriel, 59000 Lille',
    true,
    (
        SELECT id_utilisateur
        FROM utilisateur
        WHERE
            username = 'a.simon'
    ),
    (
        SELECT id_type_site
        FROM type_site
        WHERE
            code = 'ENTREPOT_PRINCIPAL'
    ),
    (
        SELECT id_entite_legale
        FROM entite_legale
        WHERE
            code = 'ENT-NORD'
    )
),
(
    'SITE-LILLE-DIST',
    'Centre Distribution Nord',
    '15 Zone Logistique, 59650 Villeneuve-d''Ascq',
    true,
    (
        SELECT id_utilisateur
        FROM utilisateur
        WHERE
            username = 'n.laurent'
    ),
    (
        SELECT id_type_site
        FROM type_site
        WHERE
            code = 'DISTRIB'
    ),
    (
        SELECT id_entite_legale
        FROM entite_legale
        WHERE
            code = 'ENT-NORD'
    )
),

-- Sites Entité Sud
(
    'SITE-MARS-ENT',
    'Entrepôt Marseille',
    '45 Avenue du Commerce, 13008 Marseille',
    true,
    (
        SELECT id_utilisateur
        FROM utilisateur
        WHERE
            username = 'l.moreau'
    ),
    (
        SELECT id_type_site
        FROM type_site
        WHERE
            code = 'ENTREPOT_PRINCIPAL'
    ),
    (
        SELECT id_entite_legale
        FROM entite_legale
        WHERE
            code = 'ENT-SUD'
    )
),
(
    'SITE-MARS-PDV',
    'Point de Vente Marseille',
    '20 Rue Paradis, 13001 Marseille',
    true,
    (
        SELECT id_utilisateur
        FROM utilisateur
        WHERE
            username = 'd.garcia'
    ),
    (
        SELECT id_type_site
        FROM type_site
        WHERE
            code = 'PDV'
    ),
    (
        SELECT id_entite_legale
        FROM entite_legale
        WHERE
            code = 'ENT-SUD'
    )
),
(
    'SITE-NICE-SEC',
    'Entrepôt Secondaire Nice',
    '8 Zone Industrielle, 06200 Nice',
    true,
    NULL,
    (
        SELECT id_type_site
        FROM type_site
        WHERE
            code = 'ENTREPOT_SECONDAIRE'
    ),
    (
        SELECT id_entite_legale
        FROM entite_legale
        WHERE
            code = 'ENT-SUD'
    )
),

-- Sites Entité Export
(
    'SITE-HAVRE-PLAT',
    'Plateforme Export Le Havre',
    '5 Quai des Exportations, 76600 Le Havre',
    true,
    (
        SELECT id_utilisateur
        FROM utilisateur
        WHERE
            username = 'm.martin'
    ),
    (
        SELECT id_type_site
        FROM type_site
        WHERE
            code = 'PLATEFORME'
    ),
    (
        SELECT id_entite_legale
        FROM entite_legale
        WHERE
            code = 'ENT-EXPORT'
    )
),
(
    'SITE-HAVRE-ENT',
    'Entrepôt Export Le Havre',
    '12 Zone Portuaire, 76600 Le Havre',
    true,
    NULL,
    (
        SELECT id_type_site
        FROM type_site
        WHERE
            code = 'ENTREPOT_SECONDAIRE'
    ),
    (
        SELECT id_entite_legale
        FROM entite_legale
        WHERE
            code = 'ENT-EXPORT'
    )
);

-- ============================================
-- 7. DÉPÔTS
-- ============================================
INSERT INTO
    depot (
        code,
        nom,
        type_depot,
        capacite_max,
        responsable_id,
        site_id
    )
VALUES
    -- Dépôts Lyon
    (
        'DEP-LYON-A',
        'Dépôt Lyon Zone A - Produits Finis',
        'PRODUITS_FINIS',
        50000.00,
        (
            SELECT id_utilisateur
            FROM utilisateur
            WHERE
                username = 'a.simon'
        ),
        (
            SELECT id_site
            FROM site
            WHERE
                code = 'SITE-LYON-ENT'
        )
    ),
    (
        'DEP-LYON-B',
        'Dépôt Lyon Zone B - Matières Premières',
        'MATIERES_PREMIERES',
        30000.00,
        (
            SELECT id_utilisateur
            FROM utilisateur
            WHERE
                username = 'y.harris'
        ),
        (
            SELECT id_site
            FROM site
            WHERE
                code = 'SITE-LYON-ENT'
        )
    ),
    (
        'DEP-LYON-C',
        'Dépôt Lyon Zone C - Consommables',
        'CONSOMMABLES',
        10000.00,
        (
            SELECT id_utilisateur
            FROM utilisateur
            WHERE
                username = 'z.clark'
        ),
        (
            SELECT id_site
            FROM site
            WHERE
                code = 'SITE-LYON-ENT'
        )
    ),

-- Dépôts Lille
(
    'DEP-LILLE-MAIN',
    'Dépôt Principal Lille',
    'GENERAL',
    40000.00,
    (
        SELECT id_utilisateur
        FROM utilisateur
        WHERE
            username = 'n.laurent'
    ),
    (
        SELECT id_site
        FROM site
        WHERE
            code = 'SITE-LILLE-ENT'
    )
),
(
    'DEP-LILLE-DIST',
    'Dépôt Distribution Nord',
    'DISTRIBUTION',
    25000.00,
    (
        SELECT id_utilisateur
        FROM utilisateur
        WHERE
            username = 'q.lewis'
    ),
    (
        SELECT id_site
        FROM site
        WHERE
            code = 'SITE-LILLE-DIST'
    )
),

-- Dépôts Marseille
(
    'DEP-MARS-MAIN',
    'Dépôt Principal Marseille',
    'GENERAL',
    35000.00,
    (
        SELECT id_utilisateur
        FROM utilisateur
        WHERE
            username = 'l.moreau'
    ),
    (
        SELECT id_site
        FROM site
        WHERE
            code = 'SITE-MARS-ENT'
    )
),
(
    'DEP-MARS-FRAIS',
    'Dépôt Marseille - Produits Frais',
    'TEMPERATURE_CONTROLEE',
    8000.00,
    (
        SELECT id_utilisateur
        FROM utilisateur
        WHERE
            username = 'u.walker'
    ),
    (
        SELECT id_site
        FROM site
        WHERE
            code = 'SITE-MARS-ENT'
    )
),
(
    'DEP-NICE',
    'Dépôt Nice',
    'GENERAL',
    15000.00,
    NULL,
    (
        SELECT id_site
        FROM site
        WHERE
            code = 'SITE-NICE-SEC'
    )
),

-- Dépôts Le Havre
(
    'DEP-HAVRE-EXP',
    'Dépôt Export Le Havre',
    'EXPORT',
    45000.00,
    (
        SELECT id_utilisateur
        FROM utilisateur
        WHERE
            username = 'i.hall'
    ),
    (
        SELECT id_site
        FROM site
        WHERE
            code = 'SITE-HAVRE-PLAT'
    )
),
(
    'DEP-HAVRE-TRANS',
    'Dépôt Transit Le Havre',
    'TRANSIT',
    20000.00,
    (
        SELECT id_utilisateur
        FROM utilisateur
        WHERE
            username = 'o.allen'
    ),
    (
        SELECT id_site
        FROM site
        WHERE
            code = 'SITE-HAVRE-ENT'
    )
);

-- ============================================
-- 8. EMPLACEMENTS (Exemples pour chaque dépôt)
-- ============================================
INSERT INTO
    emplacement (
        code_emplacement,
        zone,
        allee,
        etagere,
        niveau,
        capacite,
        actif,
        id_depot
    )
VALUES
    -- Emplacements Dépôt Lyon A
    (
        'LYON-A-A01-E01-N1',
        'STOCKAGE',
        'A01',
        'E01',
        'N1',
        500.00,
        true,
        (
            SELECT id_depot
            FROM depot
            WHERE
                code = 'DEP-LYON-A'
        )
    ),
    (
        'LYON-A-A01-E01-N2',
        'STOCKAGE',
        'A01',
        'E01',
        'N2',
        500.00,
        true,
        (
            SELECT id_depot
            FROM depot
            WHERE
                code = 'DEP-LYON-A'
        )
    ),
    (
        'LYON-A-A01-E01-N3',
        'STOCKAGE',
        'A01',
        'E01',
        'N3',
        400.00,
        true,
        (
            SELECT id_depot
            FROM depot
            WHERE
                code = 'DEP-LYON-A'
        )
    ),
    (
        'LYON-A-A01-E02-N1',
        'STOCKAGE',
        'A01',
        'E02',
        'N1',
        500.00,
        true,
        (
            SELECT id_depot
            FROM depot
            WHERE
                code = 'DEP-LYON-A'
        )
    ),
    (
        'LYON-A-A01-E02-N2',
        'STOCKAGE',
        'A01',
        'E02',
        'N2',
        500.00,
        true,
        (
            SELECT id_depot
            FROM depot
            WHERE
                code = 'DEP-LYON-A'
        )
    ),
    (
        'LYON-A-A02-E01-N1',
        'STOCKAGE',
        'A02',
        'E01',
        'N1',
        600.00,
        true,
        (
            SELECT id_depot
            FROM depot
            WHERE
                code = 'DEP-LYON-A'
        )
    ),
    (
        'LYON-A-RECEPT',
        'RECEPTION',
        'REC',
        'R01',
        'SOL',
        1000.00,
        true,
        (
            SELECT id_depot
            FROM depot
            WHERE
                code = 'DEP-LYON-A'
        )
    ),
    (
        'LYON-A-EXPED',
        'EXPEDITION',
        'EXP',
        'X01',
        'SOL',
        1000.00,
        true,
        (
            SELECT id_depot
            FROM depot
            WHERE
                code = 'DEP-LYON-A'
        )
    ),
    (
        'LYON-A-QUARANT',
        'QUARANTAINE',
        'QUA',
        'Q01',
        'SOL',
        200.00,
        true,
        (
            SELECT id_depot
            FROM depot
            WHERE
                code = 'DEP-LYON-A'
        )
    ),

-- Emplacements Dépôt Lyon B
(
    'LYON-B-B01-E01-N1',
    'STOCKAGE',
    'B01',
    'E01',
    'N1',
    800.00,
    true,
    (
        SELECT id_depot
        FROM depot
        WHERE
            code = 'DEP-LYON-B'
    )
),
(
    'LYON-B-B01-E01-N2',
    'STOCKAGE',
    'B01',
    'E01',
    'N2',
    800.00,
    true,
    (
        SELECT id_depot
        FROM depot
        WHERE
            code = 'DEP-LYON-B'
    )
),
(
    'LYON-B-B01-E02-N1',
    'STOCKAGE',
    'B01',
    'E02',
    'N1',
    800.00,
    true,
    (
        SELECT id_depot
        FROM depot
        WHERE
            code = 'DEP-LYON-B'
    )
),
(
    'LYON-B-RECEPT',
    'RECEPTION',
    'REC',
    'R01',
    'SOL',
    500.00,
    true,
    (
        SELECT id_depot
        FROM depot
        WHERE
            code = 'DEP-LYON-B'
    )
),

-- Emplacements Dépôt Lille
(
    'LILLE-M-A01-E01-N1',
    'STOCKAGE',
    'A01',
    'E01',
    'N1',
    600.00,
    true,
    (
        SELECT id_depot
        FROM depot
        WHERE
            code = 'DEP-LILLE-MAIN'
    )
),
(
    'LILLE-M-A01-E01-N2',
    'STOCKAGE',
    'A01',
    'E01',
    'N2',
    600.00,
    true,
    (
        SELECT id_depot
        FROM depot
        WHERE
            code = 'DEP-LILLE-MAIN'
    )
),
(
    'LILLE-M-A01-E02-N1',
    'STOCKAGE',
    'A01',
    'E02',
    'N1',
    600.00,
    true,
    (
        SELECT id_depot
        FROM depot
        WHERE
            code = 'DEP-LILLE-MAIN'
    )
),
(
    'LILLE-M-A02-E01-N1',
    'STOCKAGE',
    'A02',
    'E01',
    'N1',
    700.00,
    true,
    (
        SELECT id_depot
        FROM depot
        WHERE
            code = 'DEP-LILLE-MAIN'
    )
),
(
    'LILLE-M-RECEPT',
    'RECEPTION',
    'REC',
    'R01',
    'SOL',
    800.00,
    true,
    (
        SELECT id_depot
        FROM depot
        WHERE
            code = 'DEP-LILLE-MAIN'
    )
),
(
    'LILLE-M-EXPED',
    'EXPEDITION',
    'EXP',
    'X01',
    'SOL',
    800.00,
    true,
    (
        SELECT id_depot
        FROM depot
        WHERE
            code = 'DEP-LILLE-MAIN'
    )
),

-- Emplacements Dépôt Distribution Lille
(
    'LILLE-D-PICK01',
    'PICKING',
    'P01',
    'E01',
    'SOL',
    300.00,
    true,
    (
        SELECT id_depot
        FROM depot
        WHERE
            code = 'DEP-LILLE-DIST'
    )
),
(
    'LILLE-D-PICK02',
    'PICKING',
    'P01',
    'E02',
    'SOL',
    300.00,
    true,
    (
        SELECT id_depot
        FROM depot
        WHERE
            code = 'DEP-LILLE-DIST'
    )
),
(
    'LILLE-D-PICK03',
    'PICKING',
    'P02',
    'E01',
    'SOL',
    300.00,
    true,
    (
        SELECT id_depot
        FROM depot
        WHERE
            code = 'DEP-LILLE-DIST'
    )
),
(
    'LILLE-D-PREPA',
    'PREPARATION',
    'PRE',
    'PR1',
    'SOL',
    500.00,
    true,
    (
        SELECT id_depot
        FROM depot
        WHERE
            code = 'DEP-LILLE-DIST'
    )
),

-- Emplacements Dépôt Marseille
(
    'MARS-M-A01-E01-N1',
    'STOCKAGE',
    'A01',
    'E01',
    'N1',
    550.00,
    true,
    (
        SELECT id_depot
        FROM depot
        WHERE
            code = 'DEP-MARS-MAIN'
    )
),
(
    'MARS-M-A01-E01-N2',
    'STOCKAGE',
    'A01',
    'E01',
    'N2',
    550.00,
    true,
    (
        SELECT id_depot
        FROM depot
        WHERE
            code = 'DEP-MARS-MAIN'
    )
),
(
    'MARS-M-A01-E02-N1',
    'STOCKAGE',
    'A01',
    'E02',
    'N1',
    550.00,
    true,
    (
        SELECT id_depot
        FROM depot
        WHERE
            code = 'DEP-MARS-MAIN'
    )
),
(
    'MARS-M-RECEPT',
    'RECEPTION',
    'REC',
    'R01',
    'SOL',
    600.00,
    true,
    (
        SELECT id_depot
        FROM depot
        WHERE
            code = 'DEP-MARS-MAIN'
    )
),
(
    'MARS-M-EXPED',
    'EXPEDITION',
    'EXP',
    'X01',
    'SOL',
    600.00,
    true,
    (
        SELECT id_depot
        FROM depot
        WHERE
            code = 'DEP-MARS-MAIN'
    )
),

-- Emplacements Dépôt Frais Marseille
(
    'MARS-F-FROID01',
    'FROID_POSITIF',
    'F01',
    'E01',
    'N1',
    200.00,
    true,
    (
        SELECT id_depot
        FROM depot
        WHERE
            code = 'DEP-MARS-FRAIS'
    )
),
(
    'MARS-F-FROID02',
    'FROID_POSITIF',
    'F01',
    'E02',
    'N1',
    200.00,
    true,
    (
        SELECT id_depot
        FROM depot
        WHERE
            code = 'DEP-MARS-FRAIS'
    )
),
(
    'MARS-F-SURGEL01',
    'FROID_NEGATIF',
    'S01',
    'E01',
    'N1',
    150.00,
    true,
    (
        SELECT id_depot
        FROM depot
        WHERE
            code = 'DEP-MARS-FRAIS'
    )
),

-- Emplacements Dépôt Export Le Havre
(
    'HAVRE-E-CONT01',
    'CONTENEURS',
    'C01',
    'E01',
    'SOL',
    2000.00,
    true,
    (
        SELECT id_depot
        FROM depot
        WHERE
            code = 'DEP-HAVRE-EXP'
    )
),
(
    'HAVRE-E-CONT02',
    'CONTENEURS',
    'C01',
    'E02',
    'SOL',
    2000.00,
    true,
    (
        SELECT id_depot
        FROM depot
        WHERE
            code = 'DEP-HAVRE-EXP'
    )
),
(
    'HAVRE-E-PALETTES',
    'PALETTES',
    'P01',
    'E01',
    'N1',
    1500.00,
    true,
    (
        SELECT id_depot
        FROM depot
        WHERE
            code = 'DEP-HAVRE-EXP'
    )
),
(
    'HAVRE-E-DOUANE',
    'DOUANE',
    'DOU',
    'D01',
    'SOL',
    1000.00,
    true,
    (
        SELECT id_depot
        FROM depot
        WHERE
            code = 'DEP-HAVRE-EXP'
    )
);

-- ============================================
-- 9. PERSONNES ET EMPLOYÉS
-- ============================================
INSERT INTO
    personnes (nom, prenom, date_naissance)
VALUES (
        'Dupont',
        'Jacques',
        '1970-05-15'
    ),
    (
        'Martin',
        'Marie',
        '1975-08-22'
    ),
    (
        'Bernard',
        'Sophie',
        '1978-03-10'
    ),
    (
        'Robert',
        'Pierre',
        '1972-11-28'
    ),
    (
        'Richard',
        'Claire',
        '1980-01-17'
    ),
    (
        'Moreau',
        'Laurent',
        '1982-06-05'
    ),
    (
        'Simon',
        'Antoine',
        '1979-09-12'
    ),
    (
        'Laurent',
        'Nicolas',
        '1983-04-30'
    ),
    (
        'Lefevre',
        'François',
        '1981-12-08'
    ),
    (
        'Garcia',
        'David',
        '1985-07-25'
    ),
    (
        'Martinez',
        'Emma',
        '1984-02-14'
    ),
    (
        'Anderson',
        'Kevin',
        '1988-10-03'
    ),
    (
        'Thomas',
        'Romain',
        '1990-05-20'
    ),
    (
        'Jackson',
        'Hugo',
        '1991-08-11'
    ),
    (
        'Wilson',
        'Victor',
        '1987-03-28'
    ),
    (
        'Moore',
        'Guillaume',
        '1989-11-16'
    ),
    (
        'Taylor',
        'Benjamin',
        '1992-01-07'
    ),
    (
        'White',
        'William',
        '1993-06-24'
    ),
    (
        'Harris',
        'Yann',
        '1986-09-19'
    ),
    (
        'Clark',
        'Zachary',
        '1988-04-02'
    ),
    (
        'Lewis',
        'Quentin',
        '1990-12-13'
    ),
    ('Walker', 'Ugo', '1991-07-08'),
    ('Hall', 'Ivan', '1989-02-26'),
    (
        'Allen',
        'Oscar',
        '1992-10-31'
    ),
    (
        'Young',
        'Thomas',
        '1987-05-09'
    ),
    ('King', 'Julie', '1990-08-18');

-- Liaison Employés
INSERT INTO
    employes (
        date_embauche,
        date_fin_contrat,
        id_personne,
        id_departement,
        id_site,
        id_utilisateur
    )
VALUES
    -- Direction
    (
        '2020-01-01',
        NULL,
        (
            SELECT id_personne
            FROM personnes
            WHERE
                nom = 'Dupont'
                AND prenom = 'Jacques'
        ),
        (
            SELECT id_departement
            FROM departements
            WHERE
                nom_departement = 'Direction Générale'
        ),
        (
            SELECT id_site
            FROM site
            WHERE
                code = 'SITE-SIEGE'
        ),
        (
            SELECT id_utilisateur
            FROM utilisateur
            WHERE
                username = 'j.dupont'
        )
    ),

-- Directeurs
(
    '2020-02-01',
    NULL,
    (
        SELECT id_personne
        FROM personnes
        WHERE
            nom = 'Martin'
            AND prenom = 'Marie'
    ),
    (
        SELECT id_departement
        FROM departements
        WHERE
            nom_departement = 'Direction des Achats'
    ),
    (
        SELECT id_site
        FROM site
        WHERE
            code = 'SITE-HAVRE-PLAT'
    ),
    (
        SELECT id_utilisateur
        FROM utilisateur
        WHERE
            username = 'm.martin'
    )
),
(
    '2020-02-01',
    NULL,
    (
        SELECT id_personne
        FROM personnes
        WHERE
            nom = 'Bernard'
            AND prenom = 'Sophie'
    ),
    (
        SELECT id_departement
        FROM departements
        WHERE
            nom_departement = 'Direction Commerciale'
    ),
    (
        SELECT id_site
        FROM site
        WHERE
            code = 'SITE-LYON-BUR'
    ),
    (
        SELECT id_utilisateur
        FROM utilisateur
        WHERE
            username = 's.bernard'
    )
),
(
    '2020-02-01',
    NULL,
    (
        SELECT id_personne
        FROM personnes
        WHERE
            nom = 'Robert'
            AND prenom = 'Pierre'
    ),
    (
        SELECT id_departement
        FROM departements
        WHERE
            nom_departement = 'Direction Logistique'
    ),
    (
        SELECT id_site
        FROM site
        WHERE
            code = 'SITE-LYON-ENT'
    ),
    (
        SELECT id_utilisateur
        FROM utilisateur
        WHERE
            username = 'p.robert'
    )
),
(
    '2020-02-01',
    NULL,
    (
        SELECT id_personne
        FROM personnes
        WHERE
            nom = 'Richard'
            AND prenom = 'Claire'
    ),
    (
        SELECT id_departement
        FROM departements
        WHERE
            nom_departement = 'Direction Administrative et Financière'
    ),
    (
        SELECT id_site
        FROM site
        WHERE
            code = 'SITE-SIEGE'
    ),
    (
        SELECT id_utilisateur
        FROM utilisateur
        WHERE
            username = 'c.richard'
    )
),

-- Responsables
(
    '2021-01-15',
    NULL,
    (
        SELECT id_personne
        FROM personnes
        WHERE
            nom = 'Moreau'
            AND prenom = 'Laurent'
    ),
    (
        SELECT id_departement
        FROM departements
        WHERE
            nom_departement = 'Logistique et Stock'
    ),
    (
        SELECT id_site
        FROM site
        WHERE
            code = 'SITE-MARS-ENT'
    ),
    (
        SELECT id_utilisateur
        FROM utilisateur
        WHERE
            username = 'l.moreau'
    )
),
(
    '2021-03-01',
    NULL,
    (
        SELECT id_personne
        FROM personnes
        WHERE
            nom = 'Simon'
            AND prenom = 'Antoine'
    ),
    (
        SELECT id_departement
        FROM departements
        WHERE
            nom_departement = 'Logistique et Stock'
    ),
    (
        SELECT id_site
        FROM site
        WHERE
            code = 'SITE-LYON-ENT'
    ),
    (
        SELECT id_utilisateur
        FROM utilisateur
        WHERE
            username = 'a.simon'
    )
),
(
    '2021-06-01',
    NULL,
    (
        SELECT id_personne
        FROM personnes
        WHERE
            nom = 'Laurent'
            AND prenom = 'Nicolas'
    ),
    (
        SELECT id_departement
        FROM departements
        WHERE
            nom_departement = 'Logistique et Stock'
    ),
    (
        SELECT id_site
        FROM site
        WHERE
            code = 'SITE-LILLE-DIST'
    ),
    (
        SELECT id_utilisateur
        FROM utilisateur
        WHERE
            username = 'n.laurent'
    )
),
(
    '2021-02-01',
    NULL,
    (
        SELECT id_personne
        FROM personnes
        WHERE
            nom = 'Lefevre'
            AND prenom = 'François'
    ),
    (
        SELECT id_departement
        FROM departements
        WHERE
            nom_departement = 'Achats'
    ),
    (
        SELECT id_site
        FROM site
        WHERE
            code = 'SITE-LYON-ENT'
    ),
    (
        SELECT id_utilisateur
        FROM utilisateur
        WHERE
            username = 'f.lefevre'
    )
),
(
    '2021-04-01',
    NULL,
    (
        SELECT id_personne
        FROM personnes
        WHERE
            nom = 'Garcia'
            AND prenom = 'David'
    ),
    (
        SELECT id_departement
        FROM departements
        WHERE
            nom_departement = 'Ventes'
    ),
    (
        SELECT id_site
        FROM site
        WHERE
            code = 'SITE-MARS-PDV'
    ),
    (
        SELECT id_utilisateur
        FROM utilisateur
        WHERE
            username = 'd.garcia'
    )
),
(
    '2021-02-15',
    NULL,
    (
        SELECT id_personne
        FROM personnes
        WHERE
            nom = 'Martinez'
            AND prenom = 'Emma'
    ),
    (
        SELECT id_departement
        FROM departements
        WHERE
            nom_departement = 'Comptabilité'
    ),
    (
        SELECT id_site
        FROM site
        WHERE
            code = 'SITE-SIEGE'
    ),
    (
        SELECT id_utilisateur
        FROM utilisateur
        WHERE
            username = 'e.martinez'
    )
),

-- Acheteurs
(
    '2022-03-01',
    NULL,
    (
        SELECT id_personne
        FROM personnes
        WHERE
            nom = 'Anderson'
            AND prenom = 'Kevin'
    ),
    (
        SELECT id_departement
        FROM departements
        WHERE
            nom_departement = 'Achats'
    ),
    (
        SELECT id_site
        FROM site
        WHERE
            code = 'SITE-LYON-ENT'
    ),
    (
        SELECT id_utilisateur
        FROM utilisateur
        WHERE
            username = 'k.anderson'
    )
),
(
    '2022-04-15',
    NULL,
    (
        SELECT id_personne
        FROM personnes
        WHERE
            nom = 'Thomas'
            AND prenom = 'Romain'
    ),
    (
        SELECT id_departement
        FROM departements
        WHERE
            nom_departement = 'Achats'
    ),
    (
        SELECT id_site
        FROM site
        WHERE
            code = 'SITE-LILLE-ENT'
    ),
    (
        SELECT id_utilisateur
        FROM utilisateur
        WHERE
            username = 'r.thomas'
    )
),
(
    '2023-01-10',
    NULL,
    (
        SELECT id_personne
        FROM personnes
        WHERE
            nom = 'Jackson'
            AND prenom = 'Hugo'
    ),
    (
        SELECT id_departement
        FROM departements
        WHERE
            nom_departement = 'Achats'
    ),
    (
        SELECT id_site
        FROM site
        WHERE
            code = 'SITE-HAVRE-PLAT'
    ),
    (
        SELECT id_utilisateur
        FROM utilisateur
        WHERE
            username = 'h.jackson'
    )
),

-- Commerciaux
(
    '2022-02-15',
    NULL,
    (
        SELECT id_personne
        FROM personnes
        WHERE
            nom = 'Wilson'
            AND prenom = 'Victor'
    ),
    (
        SELECT id_departement
        FROM departements
        WHERE
            nom_departement = 'Ventes'
    ),
    (
        SELECT id_site
        FROM site
        WHERE
            code = 'SITE-LYON-BUR'
    ),
    (
        SELECT id_utilisateur
        FROM utilisateur
        WHERE
            username = 'v.wilson'
    )
),
(
    '2022-03-01',
    NULL,
    (
        SELECT id_personne
        FROM personnes
        WHERE
            nom = 'Moore'
            AND prenom = 'Guillaume'
    ),
    (
        SELECT id_departement
        FROM departements
        WHERE
            nom_departement = 'Ventes'
    ),
    (
        SELECT id_site
        FROM site
        WHERE
            code = 'SITE-MARS-PDV'
    ),
    (
        SELECT id_utilisateur
        FROM utilisateur
        WHERE
            username = 'g.moore'
    )
),
(
    '2022-06-01',
    NULL,
    (
        SELECT id_personne
        FROM personnes
        WHERE
            nom = 'Taylor'
            AND prenom = 'Benjamin'
    ),
    (
        SELECT id_departement
        FROM departements
        WHERE
            nom_departement = 'Ventes'
    ),
    (
        SELECT id_site
        FROM site
        WHERE
            code = 'SITE-LILLE-ENT'
    ),
    (
        SELECT id_utilisateur
        FROM utilisateur
        WHERE
            username = 'b.taylor'
    )
),
(
    '2023-02-01',
    NULL,
    (
        SELECT id_personne
        FROM personnes
        WHERE
            nom = 'White'
            AND prenom = 'William'
    ),
    (
        SELECT id_departement
        FROM departements
        WHERE
            nom_departement = 'Ventes'
    ),
    (
        SELECT id_site
        FROM site
        WHERE
            code = 'SITE-HAVRE-PLAT'
    ),
    (
        SELECT id_utilisateur
        FROM utilisateur
        WHERE
            username = 'w.white'
    )
),

-- Magasiniers
(
    '2022-02-01',
    NULL,
    (
        SELECT id_personne
        FROM personnes
        WHERE
            nom = 'Harris'
            AND prenom = 'Yann'
    ),
    (
        SELECT id_departement
        FROM departements
        WHERE
            nom_departement = 'Logistique et Stock'
    ),
    (
        SELECT id_site
        FROM site
        WHERE
            code = 'SITE-LYON-ENT'
    ),
    (
        SELECT id_utilisateur
        FROM utilisateur
        WHERE
            username = 'y.harris'
    )
),
(
    '2022-02-15',
    NULL,
    (
        SELECT id_personne
        FROM personnes
        WHERE
            nom = 'Clark'
            AND prenom = 'Zachary'
    ),
    (
        SELECT id_departement
        FROM departements
        WHERE
            nom_departement = 'Logistique et Stock'
    ),
    (
        SELECT id_site
        FROM site
        WHERE
            code = 'SITE-LYON-ENT'
    ),
    (
        SELECT id_utilisateur
        FROM utilisateur
        WHERE
            username = 'z.clark'
    )
),
(
    '2022-08-01',
    NULL,
    (
        SELECT id_personne
        FROM personnes
        WHERE
            nom = 'Lewis'
            AND prenom = 'Quentin'
    ),
    (
        SELECT id_departement
        FROM departements
        WHERE
            nom_departement = 'Logistique et Stock'
    ),
    (
        SELECT id_site
        FROM site
        WHERE
            code = 'SITE-LILLE-DIST'
    ),
    (
        SELECT id_utilisateur
        FROM utilisateur
        WHERE
            username = 'q.lewis'
    )
),
(
    '2023-03-01',
    NULL,
    (
        SELECT id_personne
        FROM personnes
        WHERE
            nom = 'Walker'
            AND prenom = 'Ugo'
    ),
    (
        SELECT id_departement
        FROM departements
        WHERE
            nom_departement = 'Logistique et Stock'
    ),
    (
        SELECT id_site
        FROM site
        WHERE
            code = 'SITE-MARS-ENT'
    ),
    (
        SELECT id_utilisateur
        FROM utilisateur
        WHERE
            username = 'u.walker'
    )
),

-- Préparateurs
(
    '2022-05-01',
    NULL,
    (
        SELECT id_personne
        FROM personnes
        WHERE
            nom = 'Hall'
            AND prenom = 'Ivan'
    ),
    (
        SELECT id_departement
        FROM departements
        WHERE
            nom_departement = 'Logistique et Stock'
    ),
    (
        SELECT id_site
        FROM site
        WHERE
            code = 'SITE-HAVRE-PLAT'
    ),
    (
        SELECT id_utilisateur
        FROM utilisateur
        WHERE
            username = 'i.hall'
    )
),
(
    '2022-09-01',
    NULL,
    (
        SELECT id_personne
        FROM personnes
        WHERE
            nom = 'Allen'
            AND prenom = 'Oscar'
    ),
    (
        SELECT id_departement
        FROM departements
        WHERE
            nom_departement = 'Logistique et Stock'
    ),
    (
        SELECT id_site
        FROM site
        WHERE
            code = 'SITE-HAVRE-ENT'
    ),
    (
        SELECT id_utilisateur
        FROM utilisateur
        WHERE
            username = 'o.allen'
    )
),

-- Comptables
(
    '2022-03-15',
    NULL,
    (
        SELECT id_personne
        FROM personnes
        WHERE
            nom = 'Young'
            AND prenom = 'Thomas'
    ),
    (
        SELECT id_departement
        FROM departements
        WHERE
            nom_departement = 'Comptabilité'
    ),
    (
        SELECT id_site
        FROM site
        WHERE
            code = 'SITE-SIEGE'
    ),
    (
        SELECT id_utilisateur
        FROM utilisateur
        WHERE
            username = 't.young'
    )
),
(
    '2022-07-01',
    NULL,
    (
        SELECT id_personne
        FROM personnes
        WHERE
            nom = 'King'
            AND prenom = 'Julie'
    ),
    (
        SELECT id_departement
        FROM departements
        WHERE
            nom_departement = 'Comptabilité'
    ),
    (
        SELECT id_site
        FROM site
        WHERE
            code = 'SITE-LYON-BUR'
    ),
    (
        SELECT id_utilisateur
        FROM utilisateur
        WHERE
            username = 'j.king'
    )
);

-- ============================================
-- 10. CAISSES
-- ============================================
INSERT INTO
    caisse (
        code_caisse,
        libelle,
        solde_actuel,
        solde_initial,
        date_ouverture,
        date_fermeture,
        statut,
        id_site,
        responsable_id
    )
VALUES (
        'CAISSE-SIEGE',
        'Caisse Principale Siège',
        50000.00,
        10000.00,
        '2024-01-01',
        NULL,
        'OUVERTE',
        (
            SELECT id_site
            FROM site
            WHERE
                code = 'SITE-SIEGE'
        ),
        (
            SELECT id_utilisateur
            FROM utilisateur
            WHERE
                username = 'e.martinez'
        )
    ),
    (
        'CAISSE-LYON',
        'Caisse Lyon',
        25000.00,
        5000.00,
        '2024-01-01',
        NULL,
        'OUVERTE',
        (
            SELECT id_site
            FROM site
            WHERE
                code = 'SITE-LYON-BUR'
        ),
        (
            SELECT id_utilisateur
            FROM utilisateur
            WHERE
                username = 'j.king'
        )
    ),
    (
        'CAISSE-MARS-PDV',
        'Caisse Point de Vente Marseille',
        8500.00,
        2000.00,
        '2024-01-01',
        NULL,
        'OUVERTE',
        (
            SELECT id_site
            FROM site
            WHERE
                code = 'SITE-MARS-PDV'
        ),
        (
            SELECT id_utilisateur
            FROM utilisateur
            WHERE
                username = 'd.garcia'
        )
    ),
    (
        'CAISSE-LILLE',
        'Caisse Lille',
        15000.00,
        3000.00,
        '2024-02-01',
        NULL,
        'OUVERTE',
        (
            SELECT id_site
            FROM site
            WHERE
                code = 'SITE-LILLE-ENT'
        ),
        (
            SELECT id_utilisateur
            FROM utilisateur
            WHERE
                username = 't.young'
        )
    ),
    (
        'CAISSE-HAVRE',
        'Caisse Le Havre Export',
        30000.00,
        8000.00,
        '2024-03-01',
        NULL,
        'OUVERTE',
        (
            SELECT id_site
            FROM site
            WHERE
                code = 'SITE-HAVRE-PLAT'
        ),
        (
            SELECT id_utilisateur
            FROM utilisateur
            WHERE
                username = 'e.martinez'
        )
    );

-- ============================================
-- FIN DES DONNÉES D'AUTHENTIFICATION
-- ============================================