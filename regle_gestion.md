Module Achats — Description fonctionnelle détaillée
1.1 Objectifs du module Achats

Le module Achats a pour objectif de :

Centraliser l’ensemble du processus d’achat

Garantir la traçabilité complète des engagements financiers

Appliquer une séparation stricte des tâches

Réduire les risques de fraude, d’erreurs et de dépassement budgétaire

Assurer la conformité comptable et opérationnelle (audit interne/externe)

2. Périmètre fonctionnel du module Achats
2.1 Référentiels utilisés

Articles (familles, unités, méthodes de valorisation)

Fournisseurs (conditions, délais, plafonds, statut)

Dépôts / sites

Taxes

Budgets (par entité, département, période)

3. Cycle de vie Achat (Workflow standard)
3.1 Demande d’Achat (DA)

Fonctionnalités

Création d’une DA par un Demandeur

DA multi-lignes (articles ou services)

Possibilité de DA hors catalogue

Justification obligatoire (texte + pièce jointe)

Date souhaitée de livraison

Règles de gestion

❌ Le créateur ne peut pas approuver sa propre DA

✔️ Statuts : Brouillon → Soumise → Approuvée / Rejetée

✔️ Numérotation automatique et non modifiable

✔️ DA modifiable uniquement tant qu’elle n’est pas approuvée

✔️ Historique complet des modifications

✔️ DA partiellement approuvable selon lignes

3.2 Approbation des DA (Niveaux N1 / N2 / N3)

Fonctionnalités

Circuit d’approbation configurable

Validation selon :

Montant

Catégorie d’article

Fournisseur

Département

Notifications automatiques

Règles de gestion

✔️ Approbation séquentielle obligatoire

✔️ Seuils paramétrables

✔️ Rejet avec motif obligatoire

✔️ Toute modification d’une DA approuvée ⇒ retour au circuit de validation

✔️ Journalisation : qui / quand / décision / justification

3.3 Vérification Finance (Disponibilité budgétaire)

Fonctionnalités

Contrôle de la disponibilité budgétaire

Réservation budgétaire (engagement)

Blocage automatique si budget insuffisant

Règles de gestion

❌ Aucune DA ne peut être transformée en BC sans validation Finance

✔️ Suivi des engagements vs consommations

✔️ Annulation ou ajustement d’engagement en cas de rejet

3.4 Pro-forma Fournisseur (optionnel mais recommandé)

Fonctionnalités

Saisie ou import du devis fournisseur

Comparaison multi-devis

Historique de négociation

Règles de gestion

✔️ Pro-forma lié obligatoirement à une DA

✔️ Prix hors tolérance ⇒ validation Responsable Achats

✔️ Conservation de toutes les versions de devis

3.5 Bon de Commande (BC)

Fonctionnalités

Transformation DA → BC par un Acheteur

BC multi-lignes / multi-dépôts

Gestion des livraisons partielles

Impression / envoi fournisseur

Règles de gestion

❌ L’Acheteur ne peut pas approuver un BC qu’il a créé

✔️ BC reprend automatiquement les lignes de DA

✔️ BC modifiable tant qu’il n’est pas approuvé

✔️ Numérotation unique, séquentielle et non réutilisable

✔️ BC partiellement livrable

✔️ Suivi quantités commandées / reçues / restantes

3.6 Approbation du Bon de Commande

Acteurs

Responsable Achats

DAF / DG (signataires légaux)

Règles de gestion

✔️ Approbation obligatoire selon seuils

✔️ BC non approuvé = non réceptionnable

✔️ Toute modification après approbation ⇒ nouvelle validation

✔️ Double validation requise pour montants sensibles

3.7 Réception Fournisseur (interaction avec Stock)

Fonctionnalités

Réception totale ou partielle

Contrôle quantités / qualité

Génération Bon de Réception (BR)

Gestion des écarts

Règles de gestion

❌ Réception impossible sans BC approuvé

✔️ Réception partielle autorisée

✔️ Écart quantité/prix tracé et justifié

✔️ Mise à jour automatique du stock

✔️ Traçabilité lot / série si requis

3.8 Facture Fournisseur

Fonctionnalités

Enregistrement facture fournisseur

Rapprochement automatique :

BC

Réception

Facture (3-way match)

Règles de gestion

✔️ Blocage automatique en cas de mismatch

✔️ Validation manuelle requise pour déblocage

❌ Même utilisateur ne peut pas réceptionner et valider facture

✔️ Historique des écarts conservé

3.9 Paiement Fournisseur (hors scope détaillé mais lié)

Règles clés

✔️ Paiement possible uniquement si facture validée

✔️ Paiement tracé et non modifiable

✔️ Lié au BC, à la facture et au fournisseur

4. Sécurité, contrôles et traçabilité (Achats)
4.1 Séparation des tâches obligatoire

DA ≠ Approbation DA

BC ≠ Approbation BC

Réception ≠ Validation facture

Achat ≠ Paiement

4.2 Journalisation

Chaque action doit enregistrer :

Utilisateur

Date / heure

Action

Ancienne valeur / nouvelle valeur

Justification

5. KPI spécifiques au module Achats

Cycle time DA → BC

Taux DA rejetées

Taux commandes urgentes

Respect délais fournisseurs (OTD)

Taux litiges facture

Évolution prix d’achat par article

Dépendance fournisseur (% top 5)