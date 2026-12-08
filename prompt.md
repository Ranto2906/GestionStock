Agis comme un architecte logiciel senior spécialisé ERP pour grande entreprise
(Achats / Stock / Finance / Gouvernance).

Objectif :
Concevoir et développer un module Achats robuste, sécurisé et traçable,
basé sur un processus réel d’entreprise, avec séparation stricte des tâches
et contrôle interne fort.

Contexte métier réel (à respecter strictement) :

1) Origine du besoin
- Un département (service utilisateur) initie une Demande d’Achat (DA).
- Une fois la DA créée, elle est transmise au Service Achats / Direction Achats.
- Le Magasinier est automatiquement mis en copie afin de vérifier
  si l’article demandé est déjà disponible en stock.

Règle stock préalable :
- Si le stock est disponible → l’achat est bloqué ou revalidé avec justification.
- Si le stock est insuffisant ou inexistant → poursuite du processus achat.

2) Pro-forma fournisseurs (obligatoire si achat externe)
- Le Service Achats demande des pro-forma (aperçu de facture future)
  auprès de plusieurs fournisseurs (ex : 3).
- Les pro-forma sont saisis dans le système et historisés.

Règle de sélection fournisseur :
- Le système compare automatiquement les pro-forma
  (prix unitaire, total, délai, conditions).
- Par défaut, le système sélectionne le fournisseur le moins-disant.
- Toute sélection différente du moins-disant nécessite :
  - une justification obligatoire
  - une validation du Responsable Achats / Direction.

Exemple :
Achat : 1000 tonnes de riz
- Fournisseur 1 : 1500 Ar/kg
- Fournisseur 2 : 1800 Ar/kg
- Fournisseur 3 : 3000 Ar/kg
→ Le système sélectionne automatiquement le Fournisseur 1.

3) Validation Finance (engagement budgétaire)
- Une fois le pro-forma sélectionné, le dossier est présenté à la Finance.
- La Finance vérifie :
  - la disponibilité des fonds
  - la conformité budgétaire
- La Finance valide ou rejette l’engagement.

Règles :
- Sans validation Finance, aucun Bon de Commande (BC) ne peut être généré.
- La validation Finance réserve le budget correspondant.

4) Bon de Commande (BC) — acte irréversible
- Le Service Achats génère le Bon de Commande à partir du pro-forma validé.
- Le BC porte une référence unique générée par le système.
- Le BC est juridiquement engageant et considéré comme un déclenchement d’achat.

Règles critiques :
- Un BC validé est un acte irréversible.
- Envoyer un BC sans honorer l’achat peut entraîner des poursuites.
- Toute modification après validation est interdite ou nécessite annulation formelle
  avec justification et double validation.

5) Signatures et engagement
- Le BC doit être signé par deux signataires habilités :
  - DG ou
  - DG adjoint / DAF (selon règles internes).
- La signature déclenche officiellement l’achat.

6) Livraison et réception
- Le fournisseur livre les marchandises avec un Bon de Livraison (BL).
- Le Magasinier :
  - contrôle les quantités et la qualité
  - enregistre un Bon de Réception (BR) dans le système.

Règles réception :
- La réception peut être partielle.
- Le BR est le document de référence principal (plus fort que le BL).
- BL et BR peuvent différer → écart à tracer obligatoirement.
- BL est généralement joint à la facture fournisseur.

7) Facture fournisseur et rapprochement
- La facture fournisseur est enregistrée dans le système.
- Le système effectue un rapprochement automatique :
  - Bon de Commande
  - Bon de Réception
  - Facture fournisseur (3-way match).

Règles :
- Tout écart bloque la facture.
- Le déblocage nécessite une validation Finance.
- L’utilisateur ayant réceptionné ne peut pas valider la facture.

8) Paiement fournisseur (fin du cycle achat)
- Le paiement est autorisé uniquement si :
  - facture validée
  - rapprochement conforme
- Le paiement clôture le cycle d’achat.

9) Lien avec Stock
- Chaque achat impacte le stock à la réception.
- Avant tout achat, le système doit vérifier le stock existant.
- KPI de contrôle : achats inutiles alors que stock disponible.

Contraintes générales obligatoires :
- Multi-sites / multi-dépôts / multi-entités
- Forte volumétrie
- RBAC + ABAC
- Principe du moindre privilège
- Séparation stricte des tâches :
  * Création DA ≠ Approbation DA
  * Création BC ≠ Approbation BC
  * Réception ≠ Validation facture
  * Achat ≠ Paiement
- Journalisation complète et non modifiable
- Numérotation unique et séquentielle de tous les documents

Livrables attendus :
- Modèle de données détaillé (DA, Pro-forma, BC, BR, BL, Facture)
- Workflows d’état pour chaque document
- Règles de gestion métier explicites
- Règles de sécurité et d’habilitation
- API backend (endpoints clés)
- Cas d’erreurs métier (écarts, blocages, validations)
- KPI spécifiques au module Achats
- Bonnes pratiques pour audit et contrôle interne

Adopte une approche réaliste, industrielle et auditable,
adaptée à une grande entreprise.
Explique clairement chaque décision fonctionnelle et technique.
