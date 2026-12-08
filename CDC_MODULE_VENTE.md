# Cahier des Charges - Module VENTE
## Application Web ERP - Grande Entreprise(Rôle:admin peut tout faire)

---

## 📋 Table des matières

1. [Introduction](#1-introduction)
2. [Périmètre du Module Vente](#2-périmètre-du-module-vente)
3. [Processus de Vente](#3-processus-de-vente)
4. [Spécifications Fonctionnelles](#4-spécifications-fonctionnelles)
5. [Gestion des Rôles et Habilitations](#5-gestion-des-rôles-et-habilitations)
6. [Règles de Gestion](#6-règles-de-gestion)
7. [KPI et Tableaux de Bord](#7-kpi-et-tableaux-de-bord)
8. [Contraintes Techniques](#8-contraintes-techniques)
9. [Plan de Développement](#9-plan-de-développement)
10. [Annexes](#10-annexes)

---

## 1. Introduction

### 1.1 Contexte
Le module Vente fait partie intégrante d'un système ERP complet destiné à une grande entreprise multi-sites, multi-dépôts et multi-entités légales. Ce module doit gérer l'ensemble du cycle de vente depuis la demande de pro-forma jusqu'à l'encaissement client.

### 1.2 Objectifs du Module
- Centraliser tous les processus de vente
- Assurer la traçabilité complète (qui a fait quoi, quand, pourquoi)
- Contrôler les remises et conditions commerciales
- Garantir la disponibilité stock avant engagement
- Réduire les erreurs et délais de traitement
- Renforcer le contrôle interne (séparation des tâches)
- Fournir des indicateurs de performance par commercial/site/client

### 1.3 Problématiques à Résoudre
- ❌ Processus dispersés (Excel, emails, système partiel)
- ❌ Manque de traçabilité sur les remises accordées
- ❌ Engagement de vente sans vérification stock
- ❌ Erreurs de facturation et retards d'encaissement
- ❌ Risques de fraude (remises non autorisées, avoirs abusifs)
- ❌ Pas de visibilité sur les KPI commerciaux

---

## 2. Périmètre du Module Vente

### 2.1 Modules Concernés

#### Modules Inclus
1. **Gestion Clients** - Référentiel clients avec types et conditions
2. **Pro-forma (Devis)** - Devis commerciaux avec vérification stock
3. **Commandes Client** - Transformation devis → commande avec réservation stock
4. **Livraisons** - Préparation, picking et expédition
5. **Factures Client** - Facturation avec gestion TVA
6. **Avoirs** - Gestion des retours et avoirs
7. **Encaissements** - Suivi des paiements clients
8. **Réservations Stock** - Réservation automatique à la commande
9. **Reporting Ventes** - KPI et tableaux de bord

#### Interfaces avec Autres Modules
- **Stock** : vérification disponibilité, réservation, mouvements sortie
- **Trésorerie** : encaissements client, mouvements caisse
- **Comptabilité** : écritures comptables (hors périmètre détaillé ici)
- **RH** : lien commercial → utilisateur → employé → site

### 2.2 Hors Périmètre (Phase 1)
- Gestion multi-devises avancée
- Calcul automatique des commissions commerciales
- Integration CRM externe
- E-commerce / portail client
- Gestion des contrats cadres complexes

---

## 3. Processus de Vente

### 3.1 Workflow Global

```
┌─────────────────┐
│ Demande Client  │
└────────┬────────┘
         │
         ▼
┌─────────────────────────────────────────┐
│ 1. PRO-FORMA (Devis)                    │
│ - Commercial crée le devis              │
│ - Vérification stock disponible        │
│ - Application remise (plafonnée)       │
│ - Validation si remise > plafond       │
└────────┬────────────────────────────────┘
         │
         ▼
┌─────────────────────────────────────────┐
│ 2. COMMANDE CLIENT                      │
│ - Transformation devis → commande       │
│ - Réservation stock automatique         │
│ - Statuts : BROUILLON → CONFIRMEE       │
│              → EN_PREPARATION           │
└────────┬────────────────────────────────┘
         │
         ▼
┌─────────────────────────────────────────┐
│ 3. LIVRAISON                            │
│ - Préparation par magasinier            │
│ - Picking : article, quantité, lot      │
│ - Bon de livraison (BL)                 │
│ - Signature client/livreur              │
└────────┬────────────────────────────────┘
         │
         ▼
┌─────────────────────────────────────────┐
│ 4. FACTURATION                          │
│ - Génération facture depuis livraison   │
│ - Calcul TVA, totaux                    │
│ - Envoi client                          │
│ - Statut : EMISE → PARTIELLE → PAYEE   │
└────────┬────────────────────────────────┘
         │
         ▼
┌─────────────────────────────────────────┐
│ 5. ENCAISSEMENT                         │
│ - Enregistrement paiement               │
│ - Mode : Espèces, Chèque, Virement     │
│ - Mouvement caisse/banque               │
│ - Lettrage facture                      │
└─────────────────────────────────────────┘
```

### 3.2 Cas Particuliers

#### 3.2.1 Vente Sans Devis Préalable
- Commande directe possible (clients récurrents)
- Vérification stock obligatoire
- Respect des conditions tarifaires client

#### 3.2.2 Livraisons Partielles
- Une commande peut générer plusieurs livraisons
- Mise à jour quantité livrée par ligne
- Statut commande : EN_COURS_LIVRAISON
- Réservation ajustée automatiquement

#### 3.2.3 Factures Multiples
- Une commande peut avoir plusieurs factures
- Facturation au fur et à mesure des livraisons
- Contrôle : total facturé ≤ total commandé

#### 3.2.4 Retours et Avoirs
- Retour marchandise → réintégration stock
- Avoir financier → sans retour physique
- Validation obligatoire Responsable Ventes
- Traçabilité du motif (erreur prix, casse, défaut)

---

## 4. Spécifications Fonctionnelles

### 4.1 Gestion Clients

#### 4.1.1 Référentiel Client

**Table : `client`**

**Champs obligatoires :**
- Code client (unique, auto-généré ou manuel)
- Raison sociale
- Type client (id_type_client)
- Conditions de paiement (ex : 30j fin de mois, comptant)
- Plafond crédit (contrôle encours)

**Champs optionnels :**
- Adresse facturation / livraison (peuvent différer)
- Contact (nom, email, téléphone)
- Ville, code postal, pays

**Règles :**
- ✅ Un client peut avoir plusieurs contacts
- ✅ Actif/Inactif : un client inactif ne peut plus commander
- ✅ Historique des modifications tracé (journal_audit)

#### 4.1.2 Types de Client

**Table : `type_client`**

**Exemples :**
- Grossiste
- Détaillant
- Particulier
- Export
- Gouvernement

**Utilité :**
- Tarification différenciée
- Conditions de paiement spécifiques
- Reporting par segment

#### 4.1.3 Fonctionnalités CRUD

| Action | Rôle | Contraintes |
|--------|------|-------------|
| Créer | Commercial, Admin Ventes | Code unique, type obligatoire |
| Modifier | Commercial (ses clients), Admin | Traçabilité complète |
| Désactiver | Responsable Ventes | Vérification : pas de commandes en cours |
| Consulter | Commercial, Comptable | Filtres : actif, type, ville, CA |

---

### 4.2 Pro-forma (Devis Client)

#### 4.2.1 En-tête Devis

**Table : `devis_clients`**

**Champs :**
- `numero_devis` : auto-généré (ex: DEV-2026-0001)
- `client_id` : référence client
- `date_devis` : date création (auto)
- `date_validite` : date limite validité (ex: +15 jours)
- `statut` : BROUILLON | ENVOYE | ACCEPTE | REFUSE | EXPIRE
- `montant_ht`, `montant_tva`, `montant_ttc` : calculés automatiquement
- `taux_remise` : remise globale (%) sur l'ensemble
- `commentaire` : notes commerciales

**Statuts et Transitions :**

```
BROUILLON → (envoi) → ENVOYE → (client accepte) → ACCEPTE
                              → (client refuse) → REFUSE
                              → (date dépassée) → EXPIRE
```

#### 4.2.2 Lignes de Devis

**Table : `ligne_devis_clients`**

**Champs :**
- `article_id` : article vendu
- `quantite` : quantité proposée
- `prix_unitaire` : prix de vente unitaire
- `remise_ligne` : remise spécifique (%)
- `taux_tva` : taux TVA applicable

**Calculs :**
```
Montant_ligne_HT = quantite × prix_unitaire × (1 - remise_ligne/100)
Montant_ligne_TVA = Montant_ligne_HT × taux_tva/100
Montant_ligne_TTC = Montant_ligne_HT + Montant_ligne_TVA

Montant_devis_HT = SUM(Montant_ligne_HT) × (1 - taux_remise/100)
Montant_devis_TVA = Montant_devis_HT × (taux_tva_moyen/100)
Montant_devis_TTC = Montant_devis_HT + Montant_devis_TVA
```

#### 4.2.3 Fonctionnalités

**Création de Devis :**
1. Sélection client
2. Ajout lignes : recherche article, saisie quantité
3. **Vérification stock disponible** (alerte si insuffisant)
4. Application prix selon grille tarifaire client
5. Remise ligne/globale (contrôle plafond)
6. Validation et génération PDF

**Actions :**
- Envoyer au client (email, PDF)
- Dupliquer devis
- Convertir en commande (si ACCEPTE)
- Annuler/Refuser
- Historique des versions

**Contrôles :**
- ⚠️ Remise ligne > 10% → validation Responsable
- ⚠️ Remise globale > 5% → validation Responsable
- ⚠️ Stock insuffisant → avertissement (pas de blocage)
- ⚠️ Prix < coût achat → alerte marge négative

---

### 4.3 Commandes Client

#### 4.3.1 En-tête Commande

**Table : `commande_client`**

**Champs :**
- `numero_commande` : auto-généré (ex: CMD-2026-0001)
- `client_id` : client
- `commercial_id` : commercial responsable
- `devis_client_id` : référence devis (nullable si commande directe)
- `date_commande` : date de la commande
- `date_livraison_souhaitee` : date souhaitée par client
- `date_livraison_confirmee` : date confirmée par logistique
- `statut` : BROUILLON | CONFIRMEE | EN_PREPARATION | LIVREE_PARTIELLE | LIVREE | FACTUREE | ANNULEE
- `montant_ht`, `montant_tva`, `montant_ttc` : montants
- `taux_remise` : remise globale
- `validateur_remise` : utilisateur ayant validé remise exceptionnelle
- `motif_annulation` : obligatoire si annulation

**Statuts et Transitions :**

```
BROUILLON → (validation) → CONFIRMEE → (préparation) → EN_PREPARATION
                                    → (livraison partielle) → LIVREE_PARTIELLE
                                    → (livraison complète) → LIVREE
                                    → (facturation) → FACTUREE
                                    
CONFIRMEE → (annulation) → ANNULEE (avec motif obligatoire)
```

#### 4.3.2 Lignes de Commande

**Table : `ligne_commande_client`**

**Champs :**
- `article_id` : article commandé
- `commande_id` : commande parent
- `ligne_devis_id` : référence ligne devis (nullable)
- `quantite_commandee` : quantité initiale
- `quantite_livree` : quantité déjà livrée (incrémentée)
- `quantite_facturee` : quantité déjà facturée (incrémentée)
- `prix_unitaire` : prix unitaire
- `remise_ligne` : remise ligne (%)
- `taux_tva` : taux TVA

**Règles :**
- `quantite_livree` ≤ `quantite_commandee`
- `quantite_facturee` ≤ `quantite_livree`

#### 4.3.3 Réservation Stock

**Table : `reservation_stock`**

**Automatisation :**
Lors du passage de BROUILLON → CONFIRMEE :
1. Pour chaque ligne de commande :
   - Vérifier stock disponible (par dépôt)
   - Créer réservation_stock :
     - `article_id`, `depot_id`
     - `commande_id`, `ligne_commande_id`
     - `quantite` : quantité à réserver
     - `statut` : ACTIVE
     - `date_expiration` : date_livraison + 7j
2. Déduire quantité réservée du stock disponible
3. Statut réservation : ACTIVE | CONSOMMEE | ANNULEE | EXPIREE

**Stratégie d'Allocation :**
- **FIFO** : First In, First Out (lot le plus ancien)
- **FEFO** : First Expired, First Out (produits périssables)
- Multi-dépôts : allocation prioritaire selon proximité client

**Libération de Réservation :**
- À la livraison : ACTIVE → CONSOMMEE
- À l'annulation commande : ACTIVE → ANNULEE
- À l'expiration (si non livré) : ACTIVE → EXPIREE

#### 4.3.4 Fonctionnalités

**Création Commande :**
1. **Depuis Devis :**
   - Bouton "Convertir en Commande"
   - Reprise automatique des lignes
   - Vérification stock à jour
   - Ajustement quantités si besoin
   
2. **Commande Directe :**
   - Sélection client
   - Ajout lignes manuellement
   - Vérification stock obligatoire

**Validation Commande (BROUILLON → CONFIRMEE) :**
```java
// Pseudo-code
validerCommande(commandeId) {
    // 1. Vérifications
    if (client.actif == false) throw "Client inactif";
    if (lignes.isEmpty()) throw "Commande vide";
    
    // 2. Contrôle plafond crédit
    encours_actuel = getEncoursClient(client.id);
    if (encours_actuel + commande.montant_ttc > client.plafond_credit) {
        throw "Dépassement plafond crédit";
    }
    
    // 3. Contrôle remise
    if (commande.taux_remise > PLAFOND_REMISE_COMMERCIAL) {
        if (commande.validateur_remise == null) {
            throw "Remise nécessite validation Responsable";
        }
    }
    
    // 4. Réservation stock
    for (ligne in commande.lignes) {
        stock_dispo = getStockDisponible(ligne.article_id, depot_id);
        if (stock_dispo < ligne.quantite_commandee) {
            throw "Stock insuffisant pour " + ligne.article.designation;
        }
        creerReservationStock(ligne);
    }
    
    // 5. Mise à jour statut
    commande.statut = "CONFIRMEE";
    commande.save();
    
    // 6. Notification magasin
    notifierMagasin(commande);
}
```

**Modification Commande :**
- Possible uniquement si statut = BROUILLON
- Si CONFIRMEE : nécessite annulation → nouvelle commande

**Annulation Commande :**
- Motif obligatoire
- Libération réservations stock
- Traçabilité complète (journal_audit)
- Validation Responsable si commande facturée

---

### 4.4 Livraisons

#### 4.4.1 En-tête Livraison

**Table : `livraison`**

**Champs :**
- `numero_livraison` : auto-généré (ex: LIV-2026-0001)
- `commande_id` : commande liée
- `client_id` : client
- `depot_id` : dépôt d'expédition
- `magasinier_id` : préparateur
- `date_livraison` : date effective
- `statut` : EN_PREPARATION | PRETE | EN_COURS_LIVRAISON | LIVREE | ANNULEE
- `transporteur` : nom transporteur
- `numero_colis` : tracking
- `adresse_livraison` : adresse complète
- `commentaire` : notes

**Statuts :**
```
EN_PREPARATION → (préparation terminée) → PRETE
               → (expédition) → EN_COURS_LIVRAISON
               → (réception client) → LIVREE
```

#### 4.4.2 Lignes de Livraison

**Table : `ligne_livraison`**

**Champs :**
- `livraison_id` : livraison parent
- `ligne_commande_id` : ligne commande source
- `article_id` : article livré
- `emplacement_id` : emplacement picking
- `quantite` : quantité livrée
- `lot_numero` : numéro de lot (traçabilité)
- `commentaire` : notes

**Contraintes :**
- Pour chaque ligne_commande : SUM(quantites_livrees) ≤ quantite_commandee

#### 4.4.3 Processus de Préparation (Picking)

**Étapes :**

1. **Création Livraison :**
   - Depuis commande (bouton "Créer Livraison")
   - Sélection lignes à livrer (livraison partielle possible)
   - Sélection dépôt

2. **Génération Bon de Préparation :**
   - Liste articles : code, désignation, quantité, emplacement
   - Ordre optimisé (par zone, allée, étagère)
   - Affichage lots disponibles (FIFO/FEFO)

3. **Picking par Magasinier :**
   ```
   Pour chaque ligne :
   - Scanner code-barres article (contrôle)
   - Scanner emplacement (contrôle localisation)
   - Saisir quantité prélevée
   - Sélectionner lot/série
   - Validation ligne
   ```

4. **Contrôle Qualité (optionnel) :**
   - Vérification conformité
   - Contrôle état produit

5. **Emballage et Étiquetage :**
   - Impression étiquettes colis
   - Génération Bon de Livraison (BL)

6. **Expédition :**
   - Remise transporteur
   - Signature et scan BL
   - Statut → EN_COURS_LIVRAISON

7. **Confirmation Livraison :**
   - Réception client (signature BL)
   - Statut → LIVREE
   - Mise à jour quantite_livree sur ligne_commande
   - Consommation réservation stock
   - **Mouvement stock** : sortie (sens='S', type='LIVRAISON_CLIENT')

#### 4.4.4 Fonctionnalités

**Interface Préparation (Magasinier) :**
- Liste commandes à préparer (filtre priorité, date)
- Vue détaillée : articles, emplacements, lots
- Saisie/scan picking en temps réel
- Alertes : lot expiré, stock insuffisant
- Historique préparations (productivité)

**Impression Documents :**
- Bon de préparation (picking list)
- Bon de livraison (BL) : 2 exemplaires (client + souche)
- Étiquettes transport

**Suivi Livraisons :**
- Tableau de bord : statuts, retards, en-cours
- Traçabilité transporteur
- Gestion litiges livraison

---

### 4.5 Factures Client

#### 4.5.1 En-tête Facture

**Table : `facture_client`**

**Champs :**
- `numero_facture` : auto-généré (ex: FAC-2026-0001)
- `commande_id` : commande liée
- `livraison_id` : livraison liée (nullable si multiple)
- `client_id` : client
- `comptable_id` : utilisateur émetteur
- `date_facture` : date émission
- `date_echeance` : date paiement (selon conditions client)
- `statut` : EMISE | PARTIELLE | PAYEE | ANNULEE
- `montant_ht`, `montant_tva`, `montant_ttc` : montants

**Règles :**
- Date échéance = date_facture + délai_paiement_client
- Numérotation chronologique et sans trou (légal)

#### 4.5.2 Génération Facture

**Déclenchement :**
- Automatique : à la validation livraison (configurable)
- Manuel : bouton "Facturer" depuis livraison/commande

**Processus :**
1. Vérification : livraison statut = LIVREE
2. Création facture avec lignes depuis ligne_livraison
3. Calcul montants (HT, TVA, TTC)
4. Attribution numéro facture (séquentiel)
5. Génération PDF
6. Envoi email client (optionnel)
7. Mise à jour quantite_facturee sur ligne_commande

**Modèle Facture (PDF) :**
```
┌──────────────────────────────────────────────┐
│ FACTURE N° FAC-2026-0001                     │
│ Date : 26/01/2026                            │
│ Échéance : 25/02/2026                        │
├──────────────────────────────────────────────┤
│ Client :                                     │
│   Raison Sociale                             │
│   Adresse                                    │
│   Code Client : CLI-0123                     │
├──────────────────────────────────────────────┤
│ Commande : CMD-2026-0045                     │
│ Livraison : LIV-2026-0089                    │
├──────────────────────────────────────────────┤
│ Désignation  │ Qté │ P.U. │ TVA │ Montant  │
│──────────────┼─────┼──────┼─────┼──────────│
│ Article 1    │ 10  │ 100€ │ 20% │ 1 200€   │
│ Article 2    │  5  │  50€ │ 20% │   300€   │
├──────────────────────────────────────────────┤
│                           Total HT : 1 250€  │
│                              TVA 20% : 250€  │
│                           Total TTC : 1 500€ │
└──────────────────────────────────────────────┘
```

#### 4.5.3 Fonctionnalités

**Actions :**
- Créer facture (depuis livraison/commande)
- Consulter facture (PDF)
- Envoyer facture (email)
- Annuler facture (avec avoir automatique)
- Relancer facture impayée

**Contrôles :**
- Une commande peut avoir plusieurs factures
- Total facturé ≤ Total livré
- Facture annulée → génération avoir obligatoire

---

### 4.6 Avoirs

#### 4.6.1 Table Avoir

**Table : `avoir`**

**Champs :**
- `numero_avoir` : auto-généré (ex: AVO-2026-0001)
- `facture_id` : facture d'origine
- `client_id` : client
- `created_by` : utilisateur créateur
- `motif` : RETOUR_MARCHANDISE | ERREUR_PRIX | CASSE | REMISE_COMMERCIALE | AUTRE
- `montant_ht`, `montant_tva`, `montant_ttc` : montants
- `statut` : EMIS | VALIDE | COMPTABILISE | REMBOURSE

**Règles :**
- Avoir ≤ Montant facture
- Validation obligatoire Responsable Ventes
- Traçabilité complète (journal_audit)

#### 4.6.2 Types d'Avoir

**1. Avoir sur Retour Marchandise :**
- Retour physique produit
- Réintégration stock (mouvement entrée)
- Contrôle qualité produit retourné
- Si défectueux → stock bloqué

**2. Avoir sans Retour :**
- Erreur prix/quantité sur facture
- Geste commercial
- Remise rétroactive

#### 4.6.3 Processus de Création

```
1. Commercial crée demande avoir
   - Motif obligatoire
   - Montant ou articles concernés
   - Justificatifs (photos, BL, etc.)

2. Responsable Ventes valide
   - Vérification motif
   - Contrôle montant
   - Approbation ou rejet

3. Si retour physique :
   - Création réception retour
   - Contrôle qualité
   - Réintégration stock

4. Génération avoir
   - Numéro auto
   - Envoi client
   - Mise à jour solde client

5. Remboursement (Finance)
   - Compensation factures futures
   - Remboursement chèque/virement
```

---

### 4.7 Encaissements

#### 4.7.1 Paiements Client

**Table : `paiement_client`**

**Champs :**
- `numero_paiement` : auto-généré (ex: PAYCLI-2026-0001)
- `facture_client_id` : facture payée
- `caisse_id` : caisse/compte receveur
- `date_paiement` : date encaissement
- `montant` : montant payé
- `mode_paiement` : ESPECES | CHEQUE | VIREMENT | CARTE_BANCAIRE | MOBILE_MONEY
- `reference_paiement` : n° chèque, transaction, etc.
- `statut` : VALIDE | ANNULE | EN_ATTENTE
- `commentaire` : notes

#### 4.7.2 Modes de Paiement

**Espèces :**
- Enregistrement direct caisse
- Mouvement caisse automatique (sens='E')

**Chèque :**
- N° chèque, banque, date
- Statut : EN_ATTENTE (compensation) → ENCAISSE | REJETE

**Virement :**
- Référence virement
- Rapprochement bancaire

**Carte Bancaire / Mobile Money :**
- ID transaction
- Frais éventuels

#### 4.7.3 Lettrage Factures

**Scénarios :**

**1. Paiement Total :**
```
Facture TTC = 1 500€
Paiement = 1 500€
→ Facture.statut = PAYEE
```

**2. Paiement Partiel :**
```
Facture TTC = 1 500€
Paiement 1 = 1 000€ → Facture.statut = PARTIELLE
Paiement 2 = 500€ → Facture.statut = PAYEE
```

**3. Trop-Perçu :**
```
Facture TTC = 1 500€
Paiement = 1 600€
→ Facture.statut = PAYEE
→ Crédit client = 100€ (à imputer sur prochaine facture)
```

#### 4.7.4 Intégration Trésorerie

**Table : `mouvement_caisse`**

À chaque paiement_client validé :
```sql
INSERT INTO mouvement_caisse (
    numero_mouvement,
    type_mouvement,
    montant,
    sens,
    id_caisse,
    id_paiement_client,
    date_mouvement
) VALUES (
    'MVC-2026-XXXX',
    'ENCAISSEMENT_CLIENT',
    1500.00,
    'E', -- Entrée
    caisse_id,
    paiement_id,
    CURRENT_TIMESTAMP
);

UPDATE caisse 
SET solde_actuel = solde_actuel + 1500.00 
WHERE id_caisse = caisse_id;
```

---

## 5. Gestion des Rôles et Habilitations

### 5.1 Rôles du Module Vente

#### 5.1.1 Commercial

**Permissions :**
- ✅ Créer/Modifier/Supprimer ses propres devis (BROUILLON)
- ✅ Envoyer devis client
- ✅ Créer/Modifier ses commandes (BROUILLON)
- ✅ Consulter historique clients (ses clients)
- ✅ Consulter stock disponible
- ✅ Créer avoir (soumis validation)

**Restrictions :**
- ❌ Valider devis avec remise > plafond
- ❌ Modifier commande CONFIRMEE
- ❌ Accéder commandes autres commerciaux (sauf délégation)
- ❌ Valider avoir
- ❌ Modifier prix hors grille tarifaire
- ❌ Forcer livraison sans stock

**Plafonds :**
- Remise ligne max : 10%
- Remise globale max : 5%
- Au-delà → validation Responsable Ventes

#### 5.1.2 Responsable Ventes

**Permissions :**
- ✅ Toutes permissions Commercial
- ✅ Consulter tous devis/commandes (son équipe)
- ✅ Valider remises exceptionnelles
- ✅ Annuler commandes CONFIRMEE (avec motif)
- ✅ Valider avoirs
- ✅ Débloquer situations litigieuses
- ✅ Accès KPI équipe et clients

**Restrictions :**
- ❌ Valider ses propres avoirs (double validation)
- ❌ Modifier factures comptabilisées

**Plafonds :**
- Remise ligne max : 20%
- Remise globale max : 15%

#### 5.1.3 Magasinier Sortie

**Permissions :**
- ✅ Consulter commandes à préparer
- ✅ Créer livraisons
- ✅ Enregistrer picking (articles, lots, quantités)
- ✅ Valider livraison (statut LIVREE)
- ✅ Imprimer BL

**Restrictions :**
- ❌ Modifier prix/montants commande
- ❌ Créer/Modifier client
- ❌ Accéder données financières (CA, marges)
- ❌ Livrer sans stock physique

#### 5.1.4 Comptable Client

**Permissions :**
- ✅ Générer factures depuis livraisons
- ✅ Consulter toutes commandes/factures
- ✅ Enregistrer paiements clients
- ✅ Lettrer factures
- ✅ Relancer factures impayées
- ✅ Générer états financiers (balance âgée)

**Restrictions :**
- ❌ Créer/Modifier commandes
- ❌ Valider avoirs seul (besoin validation Resp. Ventes)
- ❌ Modifier facture émise (sauf annulation avec avoir)

#### 5.1.5 Directeur Ventes / DAF

**Permissions :**
- ✅ Accès lecture totale (tous devis, commandes, factures)
- ✅ KPI globaux et consolidés
- ✅ Validation avoirs > seuil
- ✅ Déblocage situations exceptionnelles
- ✅ Accès historiques et audits

**Restrictions :**
- ❌ Opérations courantes (création devis, picking) - délégation

### 5.2 Règles de Séparation des Tâches

| Règle | Justification | Contrôle Système |
|-------|---------------|------------------|
| Commercial ≠ Responsable Validation Remise | Éviter remises abusives | Champ `validateur_remise` ≠ `commercial_id` |
| Créateur Avoir ≠ Validateur Avoir | Contrôle fraude | Champ `created_by` ≠ `validateur_id` |
| Magasinier ≠ Commercial | Indépendance préparation | Séparation rôles |
| Commercial ≠ Comptable Client | Séparation commerciale/financière | Permissions distinctes |

### 5.3 Délégations Temporaires

**Table : `utilisateur_role`**

**Scénarios :**
- Absence (congés, maladie)
- Pic d'activité (renfort temporaire)
- Formation (accès supervisé)

**Mécanisme :**
```sql
INSERT INTO utilisateur_role (
    id_utilisateur,
    id_role,
    date_debut,
    date_fin,
    delegue_par,
    justification
) VALUES (
    utilisateur_remplacant_id,
    role_commercial_id,
    '2026-02-01',
    '2026-02-15',
    utilisateur_absent_id,
    'Congés annuels'
);
```

**Affichage Interface :**
```
👤 Jean Dupont (Commercial)
🔄 Délégation active pour Marie Martin
   Du : 01/02/2026
   Au : 15/02/2026
   Motif : Congés annuels
```

---

## 6. Règles de Gestion

### 6.1 Règles de Prix

#### 6.1.1 Grille Tarifaire

**Sources Prix (ordre priorité) :**
1. **Prix spécifique client** (tarif négocié)
2. **Prix type client** (grossiste, détaillant, etc.)
3. **Prix de vente standard** (article)
4. **Prix minimum** (coût + marge min)

**Application :**
```java
getPrixVente(article_id, client_id) {
    // 1. Prix spécifique client
    prix = getPrixClientArticle(client_id, article_id);
    if (prix != null && isValide(prix)) return prix;
    
    // 2. Prix type client
    type_client_id = getTypeClient(client_id);
    prix = getPrixTypeClient(type_client_id, article_id);
    if (prix != null && isValide(prix)) return prix;
    
    // 3. Prix standard
    prix = getPrixStandard(article_id);
    if (prix != null) return prix;
    
    // 4. Coût + marge
    cout = getCoutMoyenArticle(article_id);
    return cout * (1 + MARGE_MINIMALE);
}
```

#### 6.1.2 Gestion Remises

**Types de Remise :**
- **Remise ligne** : sur un article spécifique
- **Remise globale** : sur total commande
- **Remise quantité** : paliers (ex: >100u → -5%, >500u → -10%)
- **Remise promotionnelle** : période limitée

**Contrôles :**
```
SI Commercial :
    remise_ligne <= 10% : OK
    remise_ligne > 10% : VALIDATION RESPONSABLE

SI Responsable Ventes :
    remise_ligne <= 20% : OK
    remise_ligne > 20% : VALIDATION DAF

SI Directeur Ventes / DAF :
    remise_ligne <= 50% : OK (avec justification)
    remise_ligne > 50% : BLOCAGE (anomalie)
```

**Enregistrement :**
- Chaque remise exceptionnelle tracée (journal_audit)
- Champ `validateur_remise` renseigné
- Motif obligatoire si > 15%

### 6.2 Règles de Stock

#### 6.2.1 Disponibilité Stock

**Formule :**
```
Stock_Disponible = Stock_Physique - Stock_Réservé - Stock_Bloqué

Où :
- Stock_Physique = quantite_disponible (table stock)
- Stock_Réservé = SUM(reservations actives)
- Stock_Bloqué = quantite_bloquee (défauts, quarantaine)
```

**Vérification à la Commande :**
```java
verifierStockCommande(ligne_commande) {
    stock_dispo = getStockDisponible(
        ligne.article_id, 
        depot_id
    );
    
    if (stock_dispo >= ligne.quantite_commandee) {
        return OK;
    } else if (stock_dispo > 0) {
        return ALERTE_PARTIEL(stock_dispo);
    } else {
        return ERREUR_RUPTURE;
    }
}
```

#### 6.2.2 Réservation Automatique

**Déclenchement :**
- Validation commande (BROUILLON → CONFIRMEE)
- Création automatique par système

**Stratégie Allocation (FIFO) :**
```sql
-- Allocation lots par ordre ancienneté
SELECT 
    s.id_stock,
    s.quantite_disponible,
    s.id_lot_article,
    l.date_reception
FROM stock s
JOIN lot_article l ON s.id_lot_article = l.id_lot_article
WHERE s.id_article = :article_id
  AND s.id_depot = :depot_id
  AND s.quantite_disponible > 0
  AND (l.dlc IS NULL OR l.dlc > CURRENT_DATE)
ORDER BY l.date_reception ASC;
```

**Stratégie Allocation (FEFO) :**
```sql
-- Allocation lots par date expiration
SELECT 
    s.id_stock,
    s.quantite_disponible,
    s.id_lot_article,
    l.dlc
FROM stock s
JOIN lot_article l ON s.id_lot_article = l.id_lot_article
WHERE s.id_article = :article_id
  AND s.id_depot = :depot_id
  AND s.quantite_disponible > 0
  AND l.dlc IS NOT NULL
  AND l.dlc > CURRENT_DATE + INTERVAL '7 days'
ORDER BY l.dlc ASC;
```

#### 6.2.3 Mouvement Stock à la Livraison

**Enregistrement Automatique :**
```java
enregistrerLivraison(livraison) {
    for (ligne_livraison in livraison.lignes) {
        // 1. Mouvement sortie
        mouvement = {
            reference_document: livraison.numero_livraison,
            type_mouvement: 'LIVRAISON_CLIENT',
            quantite: ligne.quantite,
            sens: 'S', // Sortie
            cout_unitaire: getCoutMoyenArticle(ligne.article_id),
            id_article: ligne.article_id,
            id_depot: livraison.depot_id,
            id_emplacement: ligne.emplacement_id,
            id_lot_article: ligne.lot_numero
        };
        creerMouvementStock(mouvement);
        
        // 2. Mise à jour stock
        UPDATE stock 
        SET quantite_disponible = quantite_disponible - ligne.quantite
        WHERE id_article = ligne.article_id
          AND id_depot = livraison.depot_id
          AND id_lot_article = ligne.lot_numero;
        
        // 3. Consommation réservation
        UPDATE reservation_stock
        SET statut = 'CONSOMMEE'
        WHERE ligne_commande_id = ligne.ligne_commande_id;
        
        // 4. Mise à jour ligne commande
        UPDATE ligne_commande_client
        SET quantite_livree = quantite_livree + ligne.quantite
        WHERE id_ligne_commande_client = ligne.ligne_commande_id;
    }
}
```

### 6.3 Règles Financières

#### 6.3.1 Conditions de Paiement

**Types :**
- Comptant (paiement immédiat)
- 30 jours net
- 30 jours fin de mois
- 45 jours fin de mois le 10
- 60 jours net

**Calcul Date Échéance :**
```java
calculerDateEcheance(date_facture, condition_paiement, client) {
    switch (condition_paiement) {
        case "COMPTANT":
            return date_facture;
        
        case "30_JOURS_NET":
            return date_facture + 30 jours;
        
        case "30_JOURS_FDM":
            return finDuMois(date_facture) + 30 jours;
        
        case "45_JOURS_FDM_10":
            mois_suivant = finDuMois(date_facture) + 45 jours;
            return debutDuMois(mois_suivant) + 10 jours;
        
        default:
            return date_facture + client.delai_paiement_defaut;
    }
}
```

#### 6.3.2 Contrôle Encours Client

**Calcul Encours :**
```sql
SELECT 
    SUM(fc.montant_ttc - COALESCE(paiements.total_paye, 0)) AS encours_actuel
FROM facture_client fc
LEFT JOIN (
    SELECT 
        id_facture_client,
        SUM(montant) AS total_paye
    FROM paiement_client
    WHERE statut = 'VALIDE'
    GROUP BY id_facture_client
) paiements ON fc.id_facture_client = paiements.id_facture_client
WHERE fc.client_id = :client_id
  AND fc.statut IN ('EMISE', 'PARTIELLE');
```

**Blocage Commande :**
```java
verifierPlafondCredit(client_id, montant_commande) {
    encours_actuel = getEncoursClient(client_id);
    plafond_credit = getPlafondCredit(client_id);
    
    if (encours_actuel + montant_commande > plafond_credit) {
        throw new PlafondCreditDepasse(
            "Encours actuel : " + encours_actuel +
            " + Commande : " + montant_commande +
            " > Plafond : " + plafond_credit
        );
    }
}
```

**Déblocage Exceptionnel :**
- Validation DAF obligatoire
- Justification écrite
- Traçabilité complète

#### 6.3.3 Calcul TVA

**Taux TVA (à adapter selon pays) :**
- Standard : 20%
- Réduit : 10%
- Super-réduit : 5,5%
- Zéro : 0%

**Application :**
```java
calculerMontantsTTC(lignes_commande, taux_remise_globale) {
    montant_ht_total = 0;
    montant_tva_total = 0;
    
    for (ligne in lignes_commande) {
        // HT ligne
        ht_ligne = ligne.quantite * ligne.prix_unitaire;
        ht_ligne_remise = ht_ligne * (1 - ligne.remise_ligne / 100);
        montant_ht_total += ht_ligne_remise;
        
        // TVA ligne
        tva_ligne = ht_ligne_remise * (ligne.taux_tva / 100);
        montant_tva_total += tva_ligne;
    }
    
    // Remise globale sur HT
    montant_ht_final = montant_ht_total * (1 - taux_remise_globale / 100);
    
    // Recalcul TVA si remise globale
    if (taux_remise_globale > 0) {
        montant_tva_final = montant_tva_total * (1 - taux_remise_globale / 100);
    } else {
        montant_tva_final = montant_tva_total;
    }
    
    montant_ttc = montant_ht_final + montant_tva_final;
    
    return {
        montant_ht: montant_ht_final,
        montant_tva: montant_tva_final,
        montant_ttc: montant_ttc
    };
}
```

### 6.4 Règles Multi-Sites

#### 6.4.1 Visibilité Stock

**Scénario :**
- Site Antananarivo : Dépôt A, Dépôt B
- Site Antsirabe : Dépôt C
- Site Tamatave : Dépôt D

**Questions :**
1. Un commercial à Antananarivo voit-il stock Antsirabe ?
2. Peut-on vendre depuis un autre site ?

**Règles Définies :**

| Cas | Visibilité | Vente Possible |
|-----|------------|----------------|
| Commercial site A consulte stock site A | ✅ OUI | ✅ OUI |
| Commercial site A consulte stock site B | ⚠️ OUI (lecture seule) | ❌ NON (sauf transfert) |
| Responsable Ventes national | ✅ OUI (tous sites) | ✅ OUI (avec allocation) |

**Implémentation :**
```java
// Filtrage par site utilisateur
getStockDisponible(article_id, utilisateur_id) {
    utilisateur = getUtilisateur(utilisateur_id);
    site_id = utilisateur.getSite().id;
    
    if (utilisateur.hasRole("RESPONSABLE_VENTES_NATIONAL")) {
        // Voir tous les stocks
        return getStockGlobal(article_id);
    } else {
        // Voir uniquement son site
        return getStockBySite(article_id, site_id);
    }
}
```

#### 6.4.2 Transferts Inter-Sites

**Processus :**
1. Commercial Antananarivo : besoin article (stock local insuffisant)
2. Vérification stock autres sites
3. Demande transfert (module Stock)
4. Après réception : création commande/livraison

**Délai :**
- Transfert interne : 2-5 jours
- À intégrer dans date_livraison_confirmee

---

## 7. KPI et Tableaux de Bord

### 7.1 KPI Ventes

**Table : `kpi_ventes`**

**Indicateurs Calculés (Mensuel) :**

| KPI | Formule | Objectif | Alerte |
|-----|---------|----------|--------|
| CA HT | SUM(factures.montant_ht) | +10% / an | < -5% vs N-1 |
| CA TTC | SUM(factures.montant_ttc) | - | - |
| Marge Brute | CA HT - Coût Achat | >30% | <20% |
| Taux Marge | (Marge / CA HT) * 100 | >30% | <25% |
| Nombre Commandes | COUNT(commandes) | +15% / an | < -10% vs N-1 |
| Panier Moyen | CA / Nb Commandes | - | - |
| Taux Annulation | (Commandes annulées / Total) * 100 | <5% | >10% |
| Montant Remises | SUM(remises accordées) | <3% CA | >5% CA |
| Délai Moyen Devis→Commande | AVG(date_commande - date_devis) | <7 jours | >15 jours |
| Taux Transformation Devis | (Commandes / Devis) * 100 | >50% | <30% |

### 7.2 Tableaux de Bord par Rôle

#### 7.2.1 Commercial

**Vue Personnelle :**
```
┌─────────────────────────────────────────────┐
│ 📊 Mon Tableau de Bord - Janvier 2026      │
├─────────────────────────────────────────────┤
│ CA du Mois : 45 000€ (Objectif : 50 000€)  │
│ █████████████░░░ 90%                        │
├─────────────────────────────────────────────┤
│ 🎯 Objectifs                                │
│   • Nb Commandes : 12 / 15                  │
│   • Panier Moyen : 3 750€ (Obj : 3 500€) ✅ │
│   • Taux Transfo : 55% (Obj : 50%) ✅       │
├─────────────────────────────────────────────┤
│ 📋 Mes Devis en Cours (5)                   │
│   • DEV-2026-0123 - Client ABC - 12 500€    │
│     Envoyé le 20/01, expire le 04/02        │
│   • DEV-2026-0145 - Client XYZ - 8 200€     │
│     Brouillon                               │
│   [...]                                     │
├─────────────────────────────────────────────┤
│ 📦 Mes Commandes en Cours (8)               │
│   • CMD-2026-0234 - EN_PREPARATION          │
│   • CMD-2026-0235 - CONFIRMEE               │
│   [...]                                     │
├─────────────────────────────────────────────┤
│ ⚠️ Alertes                                  │
│   • 2 devis expirent dans 3 jours           │
│   • 1 commande en retard livraison          │
└─────────────────────────────────────────────┘
```

**Graphiques :**
- Évolution CA mensuel (12 derniers mois)
- Top 10 clients (CA)
- Répartition CA par type client

#### 7.2.2 Responsable Ventes

**Vue Équipe :**
```
┌─────────────────────────────────────────────┐
│ 📊 Tableau de Bord Équipe - Janvier 2026   │
├─────────────────────────────────────────────┤
│ CA Équipe : 320 000€ (Objectif : 350 000€) │
│ ████████████████████░░░ 91%                 │
├─────────────────────────────────────────────┤
│ 👥 Performance Commerciaux                  │
│                                             │
│ Jean D.  │ 45 000€ │ █████████████░░ 90%    │
│ Marie M. │ 52 000€ │ ██████████████████ 104%│
│ Paul L.  │ 38 000€ │ ███████████░░░░ 76% ⚠️ │
│ [...]                                       │
├─────────────────────────────────────────────┤
│ 📈 Indicateurs Clés                         │
│   • Taux Transformation : 52%               │
│   • Panier Moyen : 3 850€                   │
│   • Taux Annulation : 4,2% ✅               │
│   • Remises Moyennes : 2,8% ✅              │
├─────────────────────────────────────────────┤
│ 🔔 Validations en Attente (3)               │
│   • Remise 18% - Devis DEV-2026-0156        │
│   • Avoir 1 200€ - Facture FAC-2026-0089    │
│   • Annulation CMD-2026-0198                │
├─────────────────────────────────────────────┤
│ ⚠️ Alertes                                  │
│   • 5 commandes en retard livraison         │
│   • 12 factures impayées >30j (23 500€)     │
└─────────────────────────────────────────────┘
```

**Graphiques :**
- Évolution CA mensuel équipe
- Comparaison performance commerciaux
- Top clients (CA, marge, nb commandes)
- Analyse remises (par commercial, par client)

#### 7.2.3 Directeur Ventes / DAF

**Vue Consolidée :**
```
┌─────────────────────────────────────────────┐
│ 📊 Dashboard Direction - Janvier 2026      │
├─────────────────────────────────────────────┤
│ CA Global : 1 250 000€                      │
│ Marge Brute : 375 000€ (30%)                │
│ Encours Clients : 450 000€                  │
├─────────────────────────────────────────────┤
│ 📍 CA par Site                              │
│   • Antananarivo : 650 000€ (52%)           │
│   • Antsirabe : 320 000€ (26%)              │
│   • Tamatave : 280 000€ (22%)               │
├─────────────────────────────────────────────┤
│ 👥 Top 5 Clients (CA)                       │
│   1. Client A - 85 000€                     │
│   2. Client B - 72 000€                     │
│   3. Client C - 68 000€                     │
│   4. Client D - 55 000€                     │
│   5. Client E - 48 000€                     │
├─────────────────────────────────────────────┤
│ 📉 Alertes Stratégiques                     │
│   • Marge site Tamatave : 22% ⚠️            │
│   • Taux annulation site Antsirabe : 8% ⚠️  │
│   • 5 clients dépassent plafond crédit      │
│   • Objectif CA global : 89% (à J-5)        │
└─────────────────────────────────────────────┘
```

**Rapports Disponibles :**
- Balance âgée clients (30/60/90j)
- Analyse marge (par article, client, commercial)
- Prévisions CA (tendances)
- Compte de résultat simplifié

### 7.3 Rapports Standards

#### 7.3.1 Liste des Rapports

| Rapport | Description | Fréquence | Destinataire |
|---------|-------------|-----------|--------------|
| CA Mensuel | Évolution CA par site/commercial | Mensuel | Direction |
| Analyse Marge | Marge par article/client/famille | Mensuel | DAF, Dir. Ventes |
| Balance Âgée | Créances clients par ancienneté | Hebdomadaire | Comptable, DAF |
| Top Clients | Classement clients (CA, marge) | Mensuel | Direction |
| Commandes en Retard | Commandes non livrées à date | Quotidien | Resp. Ventes, Logistique |
| Avoirs | Statistiques avoirs (montant, motifs) | Mensuel | Dir. Ventes, DAF |
| Performance Commerciaux | Objectifs vs Réalisé | Mensuel | Dir. Ventes |
| Taux Transformation | Devis → Commandes | Mensuel | Dir. Ventes |

#### 7.3.2 Export des Données

**Formats :**
- PDF (impression, archivage)
- Excel (analyse complémentaire)
- CSV (import autres outils)

**Planification :**
- Envoi automatique email (hebdo/mensuel)
- Téléchargement à la demande

---

## 8. Contraintes Techniques

### 8.1 Architecture

**Stack Technologique :**
- **Backend** : Java 17, Spring Boot 3.x
- **Base de données** : PostgreSQL 14+
- **Frontend** : Thymeleaf, Bootstrap 5, JavaScript (vanilla ou Vue.js)
- **Sécurité** : Spring Security, JWT
- **API** : REST API (JSON)

**Structure Projet :**
```
src/main/java/itu/org/gestionstock/
├── vente/
│   ├── model/
│   │   ├── Client.java
│   │   ├── TypeClient.java
│   │   ├── DevisClient.java
│   │   ├── LigneDevisClient.java
│   │   ├── CommandeClient.java
│   │   ├── LigneCommandeClient.java
│   │   ├── Livraison.java
│   │   ├── LigneLivraison.java
│   │   ├── FactureClient.java
│   │   ├── Avoir.java
│   │   ├── PaiementClient.java
│   │   └── ReservationStock.java
│   ├── repository/
│   │   ├── ClientRepository.java
│   │   ├── DevisClientRepository.java
│   │   ├── CommandeClientRepository.java
│   │   ├── LivraisonRepository.java
│   │   ├── FactureClientRepository.java
│   │   └── [...]
│   ├── service/
│   │   ├── ClientService.java
│   │   ├── DevisClientService.java
│   │   ├── CommandeClientService.java
│   │   ├── LivraisonService.java
│   │   ├── FactureClientService.java
│   │   ├── ReservationStockService.java
│   │   ├── KpiVenteService.java
│   │   └── [...]
│   ├── controller/
│   │   ├── ClientController.java
│   │   ├── DevisClientController.java
│   │   ├── CommandeClientController.java
│   │   ├── LivraisonController.java
│   │   ├── FactureClientController.java
│   │   └── [...]
│   ├── dto/
│   │   ├── ClientDTO.java
│   │   ├── DevisClientDTO.java
│   │   ├── CommandeClientDTO.java
│   │   └── [...]
│   └── util/
│       ├── NumeroGenerator.java
│       ├── PrixCalculator.java
│       └── StockValidator.java
```

### 8.2 Modèle de Données

**Voir fichier** : `bdd/table.sql`

**Relations Principales :**
```
client (1) ─── (N) devis_clients
client (1) ─── (N) commande_client
commande_client (1) ─── (N) ligne_commande_client
commande_client (1) ─── (N) livraison
livraison (1) ─── (N) ligne_livraison
commande_client (1) ─── (N) facture_client
facture_client (1) ─── (N) paiement_client
facture_client (1) ─── (N) avoir
ligne_commande_client (1) ─── (N) reservation_stock
```

### 8.3 Sécurité

#### 8.3.1 Authentification

**Mécanisme :**
- Login : username + password
- Génération JWT (durée : 8h)
- Refresh token (durée : 30j)

**Intégration RH :**
```
utilisateur → employe → personne
                     ↓
                  site (affectation)
```

#### 8.3.2 Autorisation

**Spring Security :**
```java
@PreAuthorize("hasRole('COMMERCIAL') or hasRole('RESPONSABLE_VENTES')")
@GetMapping("/vente/devis")
public String listDevis() { ... }

@PreAuthorize("hasRole('RESPONSABLE_VENTES')")
@PostMapping("/vente/devis/{id}/valider-remise")
public String validerRemise(@PathVariable Long id) { ... }
```

**Contrôles Métier :**
```java
public void validerCommande(Long commandeId, Long utilisateurId) {
    Commande cmd = commandeRepository.findById(commandeId);
    Utilisateur user = utilisateurRepository.findById(utilisateurId);
    
    // Vérification : commercial ne peut valider que ses propres commandes
    if (user.hasRole("COMMERCIAL") && 
        !cmd.getCommercialId().equals(utilisateurId)) {
        throw new AccessDeniedException("Accès refusé");
    }
    
    // Suite du traitement...
}
```

#### 8.3.3 Audit Trail

**Table : `journal_audit`**

**Événements Tracés :**
- Création/Modification/Suppression client
- Création/Validation devis, commande
- Application remise > plafond
- Annulation commande
- Création/Validation avoir
- Modification prix

**Exemple :**
```java
@Transactional
public Commande validerCommande(Long id, Long validateurId) {
    Commande cmd = commandeRepository.findById(id);
    
    // Sauvegarde état ancien
    Map<String, Object> oldValues = {
        "statut": cmd.getStatut(),
        "montant_ttc": cmd.getMontantTtc()
    };
    
    // Modification
    cmd.setStatut("CONFIRMEE");
    cmd = commandeRepository.save(cmd);
    
    // Audit
    journalAuditService.log(
        module: "VENTE",
        action: "VALIDATION_COMMANDE",
        entite: "commande_client",
        entite_id: cmd.getId(),
        ancienne_valeur: oldValues,
        nouvelle_valeur: {
            "statut": "CONFIRMEE",
            "montant_ttc": cmd.getMontantTtc()
        },
        utilisateur_id: validateurId
    );
    
    return cmd;
}
```

### 8.4 Performance

#### 8.4.1 Optimisations Base de Données

**Index :**
```sql
-- Recherche clients
CREATE INDEX idx_client_code ON client(code_client);
CREATE INDEX idx_client_raison_sociale ON client(raison_sociale);
CREATE INDEX idx_client_actif ON client(actif);

-- Recherche commandes
CREATE INDEX idx_commande_numero ON commande_client(numero_commande);
CREATE INDEX idx_commande_client ON commande_client(client_id);
CREATE INDEX idx_commande_commercial ON commande_client(commercial_id);
CREATE INDEX idx_commande_statut ON commande_client(statut);
CREATE INDEX idx_commande_date ON commande_client(date_commande);

-- Recherche factures
CREATE INDEX idx_facture_numero ON facture_client(numero_facture);
CREATE INDEX idx_facture_client ON facture_client(client_id);
CREATE INDEX idx_facture_statut ON facture_client(statut);
CREATE INDEX idx_facture_date_echeance ON facture_client(date_echeance);

-- Réservations stock
CREATE INDEX idx_reservation_article ON reservation_stock(article_id);
CREATE INDEX idx_reservation_depot ON reservation_stock(depot_id);
CREATE INDEX idx_reservation_commande ON reservation_stock(commande_id);
CREATE INDEX idx_reservation_statut ON reservation_stock(statut);
```

#### 8.4.2 Requêtes Optimisées

**Exemple : Liste Commandes avec Jointures :**
```java
@Query("""
    SELECT c 
    FROM CommandeClient c
    LEFT JOIN FETCH c.client cl
    LEFT JOIN FETCH c.commercial com
    WHERE c.statut IN :statuts
      AND c.dateCommande BETWEEN :dateDebut AND :dateFin
    ORDER BY c.dateCommande DESC
""")
List<CommandeClient> findCommandesAvecDetails(
    @Param("statuts") List<String> statuts,
    @Param("dateDebut") LocalDate dateDebut,
    @Param("dateFin") LocalDate dateFin
);
```

#### 8.4.3 Cache

**Spring Cache :**
```java
@Cacheable(value = "clients", key = "#id")
public Client getClientById(Long id) {
    return clientRepository.findById(id)
        .orElseThrow(() -> new NotFoundException("Client non trouvé"));
}

@CacheEvict(value = "clients", key = "#client.id")
public Client updateClient(Client client) {
    return clientRepository.save(client);
}
```

### 8.5 Validation des Données

**Bean Validation :**
```java
@Entity
public class DevisClient {
    
    @NotNull(message = "Client obligatoire")
    private Long clientId;
    
    @NotNull(message = "Date devis obligatoire")
    @PastOrPresent(message = "Date devis ne peut être future")
    private LocalDate dateDevis;
    
    @NotNull(message = "Date validité obligatoire")
    @Future(message = "Date validité doit être future")
    private LocalDate dateValidite;
    
    @DecimalMin(value = "0.0", message = "Montant HT doit être positif")
    private BigDecimal montantHt;
    
    @DecimalMin(value = "0.0", message = "Remise minimum 0%")
    @DecimalMax(value = "100.0", message = "Remise maximum 100%")
    private BigDecimal tauxRemise;
    
    @Size(max = 1000, message = "Commentaire trop long")
    private String commentaire;
}
```

### 8.6 Gestion des Transactions

**Principes :**
- Toute modification impliquant plusieurs tables = Transaction
- Rollback automatique si erreur
- Isolation : READ_COMMITTED (défaut)

**Exemple :**
```java
@Transactional
public Commande confirmerCommande(Long commandeId) {
    // 1. Vérifications (lecture)
    Commande cmd = getCommandeById(commandeId);
    verifierStockDisponible(cmd);
    verifierPlafondCredit(cmd);
    
    // 2. Réservations stock (écriture)
    for (LigneCommande ligne : cmd.getLignes()) {
        reservationStockService.creerReservation(ligne);
    }
    
    // 3. Mise à jour commande (écriture)
    cmd.setStatut("CONFIRMEE");
    cmd = commandeRepository.save(cmd);
    
    // 4. Audit (écriture)
    journalAuditService.log(...);
    
    return cmd;
    // Si erreur à n'importe quelle étape → rollback total
}
```

---

## 9. Plan de Développement

### 9.1 Découpage en Phases

#### Phase 1 : Référentiels et Devis (4 semaines)

**Sprint 1 (2 sem) : Clients**
- [ ] Modèle Client, TypeClient
- [ ] CRUD Client (backend + frontend)
- [ ] Recherche, filtres, pagination
- [ ] Tests unitaires + intégration

**Sprint 2 (2 sem) : Devis**
- [ ] Modèle DevisClient, LigneDevisClient
- [ ] CRUD Devis
- [ ] Vérification stock disponible
- [ ] Calcul prix, remises, totaux
- [ ] Gestion statuts (BROUILLON → ENVOYE → ACCEPTE)
- [ ] Génération PDF
- [ ] Tests

#### Phase 2 : Commandes et Réservations (4 semaines)

**Sprint 3 (2 sem) : Commandes**
- [ ] Modèle CommandeClient, LigneCommandeClient
- [ ] Création commande (depuis devis ou direct)
- [ ] Validation commande
- [ ] Contrôle plafond crédit
- [ ] Contrôle remises (workflow validation)
- [ ] Tests

**Sprint 4 (2 sem) : Réservations Stock**
- [ ] Modèle ReservationStock
- [ ] Logique allocation automatique (FIFO/FEFO)
- [ ] Mise à jour stock disponible
- [ ] Gestion expiration réservations
- [ ] Tests (scénarios complexes)

#### Phase 3 : Livraisons (3 semaines)

**Sprint 5 (2 sem) : Préparation et Picking**
- [ ] Modèle Livraison, LigneLivraison
- [ ] Interface préparation magasinier
- [ ] Sélection lots (FIFO/FEFO)
- [ ] Saisie picking (articles, quantités, emplacements)
- [ ] Génération Bon de Livraison (PDF)
- [ ] Tests

**Sprint 6 (1 sem) : Finalisation Livraison**
- [ ] Validation livraison (signature)
- [ ] Mouvement stock sortie
- [ ] Consommation réservations
- [ ] Mise à jour quantité livrée
- [ ] Tests intégration complète

#### Phase 4 : Facturation et Encaissements (3 semaines)

**Sprint 7 (2 sem) : Factures**
- [ ] Modèle FactureClient
- [ ] Génération facture (depuis livraison)
- [ ] Calcul TVA, totaux
- [ ] Numérotation légale (séquentielle)
- [ ] Génération PDF facture
- [ ] Envoi email client
- [ ] Tests

**Sprint 8 (1 sem) : Paiements**
- [ ] Modèle PaiementClient
- [ ] Enregistrement paiements (modes multiples)
- [ ] Lettrage factures (total/partiel)
- [ ] Intégration mouvements caisse
- [ ] Tests

#### Phase 5 : Avoirs et Retours (2 semaines)

**Sprint 9 (2 sem) : Avoirs**
- [ ] Modèle Avoir
- [ ] Création avoir (avec/sans retour physique)
- [ ] Workflow validation (Commercial → Resp. Ventes)
- [ ] Réintégration stock (si retour)
- [ ] Génération PDF avoir
- [ ] Tests

#### Phase 6 : KPI et Reporting (3 semaines)

**Sprint 10 (2 sem) : Tableaux de Bord**
- [ ] Modèle KpiVentes
- [ ] Calcul automatique KPI (batch quotidien/mensuel)
- [ ] Dashboard Commercial (Vue personnelle)
- [ ] Dashboard Responsable Ventes (Vue équipe)
- [ ] Dashboard Direction (Vue consolidée)
- [ ] Tests

**Sprint 11 (1 sem) : Rapports**
- [ ] Rapport CA mensuel
- [ ] Rapport Analyse marge
- [ ] Balance âgée clients
- [ ] Export PDF/Excel/CSV
- [ ] Planification envois automatiques
- [ ] Tests

#### Phase 7 : Optimisations et Finalisation (2 semaines)

**Sprint 12 (2 sem) :**
- [ ] Optimisation requêtes SQL
- [ ] Ajout index base de données
- [ ] Cache (clients, articles, tarifs)
- [ ] Revue sécurité (failles, injections)
- [ ] Tests de charge (100+ utilisateurs)
- [ ] Documentation technique
- [ ] Formation utilisateurs

### 9.2 Estimation Globale

| Phase | Durée | Charge (j/h) |
|-------|-------|--------------|
| Phase 1 : Référentiels + Devis | 4 sem | 28 j/h |
| Phase 2 : Commandes + Réservations | 4 sem | 28 j/h |
| Phase 3 : Livraisons | 3 sem | 21 j/h |
| Phase 4 : Facturation + Encaissements | 3 sem | 21 j/h |
| Phase 5 : Avoirs | 2 sem | 14 j/h |
| Phase 6 : KPI + Reporting | 3 sem | 21 j/h |
| Phase 7 : Optimisations + Finalisation | 2 sem | 14 j/h |
| **TOTAL** | **21 semaines** | **~147 j/h** |

**Hypothèses :**
- 1 développeur full-stack
- Sprints de 2 semaines (7 j/h par semaine)
- Incluant : développement, tests, documentation

### 9.3 Livrables

| Sprint | Livrable | Format |
|--------|----------|--------|
| Fin Phase 1 | Module Référentiels + Devis | Code + Doc + Tests |
| Fin Phase 2 | Module Commandes + Réservations | Code + Doc + Tests |
| Fin Phase 3 | Module Livraisons | Code + Doc + Tests |
| Fin Phase 4 | Module Facturation | Code + Doc + Tests |
| Fin Phase 5 | Module Avoirs | Code + Doc + Tests |
| Fin Phase 6 | KPI + Reporting | Code + Doc + Tests |
| Fin Phase 7 | Application Complète | Code + Doc + Tests + Manue utilisateur |

### 9.4 Risques et Mitigation

| Risque | Probabilité | Impact | Mitigation |
|--------|-------------|--------|------------|
| Complexité règles métier sous-estimée | Moyenne | Élevé | Validation cahier des charges avec utilisateurs en amont |
| Performance insuffisante (volumétrie) | Moyenne | Élevé | Tests de charge dès Phase 2, optimisation continue |
| Intégration module Stock retardée | Faible | Élevé | Définir interfaces API tôt, mocks pour tests |
| Changements réglementaires (TVA, numérotation) | Faible | Moyen | Architecture flexible, paramétrage externalisé |
| Indisponibilité utilisateurs pour tests | Moyenne | Moyen | Planifier sessions tests à l'avance, jeux de données réalistes |

---

## 10. Annexes

### 10.1 Glossaire

| Terme | Définition |
|-------|------------|
| **Pro-forma** | Devis commercial, aperçu facture future (non engageant) |
| **Bon de Commande (BC)** | Document contractuel engageant l'acheteur/vendeur |
| **Bon de Livraison (BL)** | Document accompagnant marchandise livrée, preuve de réception |
| **Facture** | Document comptable exigible, base paiement |
| **Avoir** | Document annulant tout ou partie d'une facture (crédit client) |
| **FIFO** | First In, First Out - Premier entré, premier sorti |
| **FEFO** | First Expired, First Out - Premier expiré, premier sorti |
| **CUMP** | Coût Unitaire Moyen Pondéré (valorisation stock) |
| **DLC** | Date Limite de Consommation (produits périssables) |
| **DLUO** | Date Limite d'Utilisation Optimale (qualité optimale) |
| **DDM** | Date de Durabilité Minimale (remplace DLUO) |
| **Picking** | Préparation commande (prélèvement articles en stock) |
| **Lettrage** | Rapprochement facture ↔ paiement (comptabilité) |
| **Encours Client** | Total factures non payées (créances) |
| **Balance Âgée** | Répartition créances par ancienneté (0-30j, 30-60j, etc.) |

### 10.2 Règles de Nommage

**Numérotation :**
- Devis : `DEV-AAAA-NNNN` (ex: DEV-2026-0001)
- Commande : `CMD-AAAA-NNNN`
- Livraison : `LIV-AAAA-NNNN`
- Facture : `FAC-AAAA-NNNN`
- Avoir : `AVO-AAAA-NNNN`
- Paiement : `PAYCLI-AAAA-NNNN`

**Code Client :**
- Auto-généré : `CLI-NNNN` (ex: CLI-0001)
- Ou manuel : code personnalisé (ex: ABC-CORP)

### 10.3 Exemples de Calculs

**Exemple 1 : Commande avec Remises**
```
Article A : 10 unités × 100€ = 1 000€
  Remise ligne : 5%
  → Montant ligne HT = 950€

Article B : 5 unités × 50€ = 250€
  Remise ligne : 0%
  → Montant ligne HT = 250€

Total HT brut = 1 200€
Remise globale : 3%
→ Total HT net = 1 164€

TVA 20% = 232,80€
→ Total TTC = 1 396,80€
```

**Exemple 2 : Réservation Stock Multi-Lots (FIFO)**
```
Article X : 50 unités commandées
Stock disponible :
  Lot A (2024-01-15) : 30 unités
  Lot B (2024-02-10) : 40 unités
  Lot C (2024-03-05) : 20 unités

Allocation FIFO :
  Réservation 1 : 30 unités (Lot A) - épuisé
  Réservation 2 : 20 unités (Lot B) - reste 20u
```

**Exemple 3 : Lettrage Facture Partiel**
```
Facture FAC-2026-0123 : 1 500€ TTC
  Date émission : 2026-01-15
  Date échéance : 2026-02-15
  Statut initial : EMISE

Paiement 1 (2026-01-25) : 1 000€
  → Statut facture : PARTIELLE
  → Reste à payer : 500€

Paiement 2 (2026-02-10) : 500€
  → Statut facture : PAYEE
  → Reste à payer : 0€
```

### 10.4 Captures d'Écran (Maquettes)

#### Liste Clients
```
┌──────────────────────────────────────────────────────────────┐
│ 📂 Clients                            [+ Nouveau Client]     │
├──────────────────────────────────────────────────────────────┤
│ Recherche : [___________]  Type: [Tous ▼]  Actif: [☑]       │
├──────────────────────────────────────────────────────────────┤
│ Code      │ Raison Sociale       │ Type      │ Ville   │ 🛠️ │
├───────────┼──────────────────────┼───────────┼─────────┼────┤
│ CLI-0001  │ ABC Corporation      │ Grossiste │ Tana    │ ⋮  │
│ CLI-0002  │ XYZ Sarl             │ Détaillant│ Antsirabe│ ⋮  │
│ CLI-0003  │ Société TEST         │ Export    │ Tamatave│ ⋮  │
│ [...]                                                         │
├──────────────────────────────────────────────────────────────┤
│ ← Précédent  1 2 3 ... 10  Suivant →       Total : 250      │
└──────────────────────────────────────────────────────────────┘
```

#### Formulaire Devis
```
┌──────────────────────────────────────────────────────────────┐
│ 📄 Nouveau Devis                                             │
├──────────────────────────────────────────────────────────────┤
│ N° Devis : DEV-2026-0156             Statut : BROUILLON     │
│                                                              │
│ Client* : [ABC Corporation ▼]        [Fiche Client]         │
│ Commercial : Jean Dupont (auto)                              │
│ Date Devis : 2026-01-26 (auto)                               │
│ Date Validité* : [2026-02-10]                                │
├──────────────────────────────────────────────────────────────┤
│ 📦 Lignes de Devis                          [+ Ajouter]      │
├──────────────────────────────────────────────────────────────┤
│ Article      │ Qté │ P.U. │ Remise% │ TVA │ Total HT │ 🗑️  │
├──────────────┼─────┼──────┼─────────┼─────┼──────────┼─────┤
│ Article A    │ 10  │ 100€ │ 5%      │ 20% │ 950€     │ 🗑️  │
│ [Rechercher] │     │      │         │     │          │     │
├──────────────────────────────────────────────────────────────┤
│                            Remise Globale : [3%]             │
│                                    Total HT : 950,00€        │
│                                  TVA (20%) : 184,60€         │
│                                   Total TTC : 1 134,60€      │
├──────────────────────────────────────────────────────────────┤
│ Commentaire :                                                │
│ [_________________________________________________________]  │
├──────────────────────────────────────────────────────────────┤
│ [Enregistrer Brouillon]  [Envoyer Client]  [Annuler]        │
└──────────────────────────────────────────────────────────────┘
```

### 10.5 Documentation Complémentaire

**Fichiers à Créer :**
1. `MANUEL_UTILISATEUR_VENTE.md` : Guide utilisateur détaillé
2. `API_VENTE.md` : Documentation API REST (endpoints, payloads)
3. `TESTS_VENTE.md` : Scénarios de tests (unitaires, intégration, UAT)
4. `DEPLOIEMENT_VENTE.md` : Procédure déploiement et configuration

---

## ✅ Validation et Approbation

| Rôle | Nom | Date | Signature |
|------|-----|------|-----------|
| Auteur | [Votre Nom] | 26/01/2026 | _________ |
| Responsable Module Vente | [...] | ______ | _________ |
| Directeur Projet ERP | [...] | ______ | _________ |
| Validation Utilisateurs | [...] | ______ | _________ |

---

**Version** : 1.0
**Date de création** : 26 janvier 2026
**Dernière mise à jour** : 26 janvier 2026
**Statut** : 🚧 EN COURS DE VALIDATION

---

_Ce document est confidentiel et destiné uniquement aux équipes du projet ERP GestionStock._
