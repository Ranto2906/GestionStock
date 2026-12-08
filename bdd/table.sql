CREATE TABLE entite_legale(
   id_entite_legale SERIAL,
   code VARCHAR(20)  NOT NULL,
   nom VARCHAR(100)  NOT NULL,
   adresse TEXT,
   ville VARCHAR(50) ,
   code_postal VARCHAR(10) ,
   pays VARCHAR(50) ,
   active BOOLEAN DEFAULT true,
   created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
   PRIMARY KEY(id_entite_legale),
   UNIQUE(code)
);

CREATE TABLE fournisseur(
   id_fournisseur SERIAL,
   code_fournisseur VARCHAR(50)  NOT NULL,
   raison_sociale VARCHAR(200)  NOT NULL,
   type_fournisseur VARCHAR(50) ,
   adresse TEXT,
   ville VARCHAR(50) ,
   code_postal VARCHAR(10) ,
   pays VARCHAR(50) ,
   contact_nom VARCHAR(100) ,
   contact_email VARCHAR(100) ,
   contact_telephone VARCHAR(20) ,
   conditions_paiement VARCHAR(50) ,
   delai_livraison INTEGER,
   actif BOOLEAN DEFAULT true,
   PRIMARY KEY(id_fournisseur),
   UNIQUE(code_fournisseur)
);

CREATE TABLE type_site(
   id_type_site SERIAL,
   nom_type_site VARCHAR(50) ,
   code VARCHAR(50) ,
   PRIMARY KEY(id_type_site)
);

CREATE TABLE utilisateur(
   id_utilisateur SERIAL,
   username VARCHAR(50)  NOT NULL,
   actif BOOLEAN DEFAULT true,
   created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
   PRIMARY KEY(id_utilisateur),
   UNIQUE(username)
);

CREATE TABLE role(
   id_role SERIAL,
   code_role VARCHAR(50)  NOT NULL,
   nom VARCHAR(100)  NOT NULL,
   description TEXT,
   niveau_hierarchique INTEGER DEFAULT 1,
   PRIMARY KEY(id_role),
   UNIQUE(code_role)
);

CREATE TABLE regle_acces(
   id_regle_acces SERIAL,
   module_ VARCHAR(50) ,
   action VARCHAR(50) ,
   condition_type VARCHAR(20) ,
   condition_valeur TEXT,
   condition_operateur VARCHAR(10) ,
   actif BOOLEAN DEFAULT true,
   id_role INTEGER NOT NULL,
   PRIMARY KEY(id_regle_acces),
   FOREIGN KEY(id_role) REFERENCES role(id_role)
);

CREATE TABLE personnes(
   id_personne SERIAL,
   nom VARCHAR(50)  NOT NULL,
   prenom VARCHAR(50)  NOT NULL,
   date_naissance DATE NOT NULL,
   PRIMARY KEY(id_personne)
);

CREATE TABLE departements(
   id_departement SERIAL,
   nom_departement VARCHAR(50)  NOT NULL,
   created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
   PRIMARY KEY(id_departement)
);

CREATE TABLE type_client(
   id_type_client SERIAL,
   libelle VARCHAR(50)  NOT NULL,
   code VARCHAR(50) ,
   PRIMARY KEY(id_type_client)
);

CREATE TABLE client(
   id_client SERIAL,
   code_client VARCHAR(50)  NOT NULL,
   raison_sociale VARCHAR(200)  NOT NULL,
   adresse_facturation TEXT,
   adresse_livraison TEXT,
   ville VARCHAR(50) ,
   code_postal VARCHAR(10) ,
   pays VARCHAR(50) ,
   contact_nom VARCHAR(100) ,
   contact_email VARCHAR(100) ,
   contact_telephone VARCHAR(20) ,
   conditions_paiement VARCHAR(50) ,
   plafond_credit NUMERIC(15,2)  ,
   actif BOOLEAN DEFAULT true,
   id_type_client INTEGER NOT NULL,
   PRIMARY KEY(id_client),
   UNIQUE(code_client),
   FOREIGN KEY(id_type_client) REFERENCES type_client(id_type_client)
);
-- migration
CREATE TABLE devis_achat(
   id_devis_achat SERIAL,
   numero_devis VARCHAR(50)  NOT NULL,
   statut VARCHAR(30)  DEFAULT 'BROUILLON',
   date_devis DATE DEFAULT CURRENT_DATE,
   date_validite DATE,
   montant_ht NUMERIC(15,2)  ,
   montant_tva NUMERIC(15,2)  ,
   montant_ttc NUMERIC(15,2)  ,
   taux_remise NUMERIC(5,2)  ,
   conditions_paiement VARCHAR(50) ,
   commentaire TEXT,
   created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
   fournisseur_id INTEGER,
   PRIMARY KEY(id_devis_achat),--namboarina
   FOREIGN KEY (fournisseur_id) REFERENCES fournisseur(id_fournisseur),--namboarina
   UNIQUE(numero_devis)--namboarina
);

CREATE TABLE famille_article(
   id_famille_article SERIAL,
   code VARCHAR(20)  NOT NULL,
   nom VARCHAR(100)  NOT NULL,
   tracabilite_lot_obligatoire BOOLEAN DEFAULT false,
   methode_valorisation VARCHAR(10)  DEFAULT 'FIFO',
   dluo_obligatoire BOOLEAN DEFAULT false,
   dlc_obligatoire BOOLEAN DEFAULT false,
   parent_id INTEGER,
   PRIMARY KEY(id_famille_article),
   UNIQUE(code),
   FOREIGN KEY(parent_id) REFERENCES famille_article(id_famille_article)
);

CREATE TABLE journal_audit(
   id_journal_audit SERIAL,
   timestamp_ TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
   module_ VARCHAR(50) ,
   action VARCHAR(100) ,
   entite VARCHAR(50) ,
   entite_id INTEGER,
   ancienne_valeur JSONB,
   nouvelle_valeur JSONB,
   ip_address INET,
   user_agent TEXT,
   utilisateur_id INTEGER,
   PRIMARY KEY(id_journal_audit),
   FOREIGN KEY(utilisateur_id) REFERENCES utilisateur(id_utilisateur)
);

CREATE TABLE devis_clients(
   id_devis_client SERIAL,
   numero_devis VARCHAR(50)  NOT NULL,
   statut VARCHAR(30)  DEFAULT 'BROUILLON',
   date_devis DATE DEFAULT CURRENT_DATE,
   date_validite DATE,
   montant_ht NUMERIC(15,2)  ,
   montant_tva NUMERIC(15,2)  ,
   montant_ttc NUMERIC(15,2)  ,
   taux_remise NUMERIC(5,2)  ,
   commentaire TEXT,
   created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
   client_id INTEGER,
   PRIMARY KEY(id_devis_client),--namboarina
   FOREIGN KEY (client_id) REFERENCES client(id_client),--namboarina
   UNIQUE(numero_devis)--namboarina
);

CREATE Table ligne_devis_clients(
   id_ligne_devis_client SERIAL,
   quantite NUMERIC(15,4)   NOT NULL,
   prix_unitaire NUMERIC(15,4)   NOT NULL,
   remise_ligne NUMERIC(5,2)   DEFAULT 0,
   taux_tva NUMERIC(5,2)  ,
   article_id INTEGER,
   devis_client_id INTEGER,
   PRIMARY KEY(id_ligne_devis_client),
   FOREIGN KEY(article_id) REFERENCES article(id_article),
   FOREIGN KEY(devis_client_id) REFERENCES devis_clients(id_devis_client)
);

CREATE TABLE commande_client(
   id_commande_client SERIAL,
   numero_commande VARCHAR(50)  NOT NULL,
   statut VARCHAR(30)  DEFAULT 'BROUILLON',
   date_commande DATE DEFAULT CURRENT_DATE,
   date_livraison_souhaitee DATE,
   date_livraison_confirmee DATE,
   montant_ht NUMERIC(15,2)  ,
   montant_tva NUMERIC(15,2)  ,
   montant_ttc NUMERIC(15,2)  ,
   taux_remise NUMERIC(5,2)  ,
   motif_annulation TEXT,
   created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
   validateur_remise INTEGER,

CREATE TABLE  commercial_id INTEGER,--namboarina
   client_id INTEGER,
   devis_client_id INTEGER,
   PRIMARY KEY(id_commande_client),
   UNIQUE(numero_commande),
   FOREIGN KEY(validateur_remise) REFERENCES utilisateur(id_utilisateur),
   FOREIGN KEY(commercial_id) REFERENCES utilisateur(id_utilisateur),
   FOREIGN KEY(client_id) REFERENCES client(id_client),
   FOREIGN KEY(devis_client_id) REFERENCES devis_clients(id_devis_client)
);

CREATE TABLE site(
   id_site SERIAL,
   code VARCHAR(20)  NOT NULL,
   nom VARCHAR(100)  NOT NULL,
   adresse TEXT,
   active BOOLEAN DEFAULT true,
   responsable_id INTEGER,
   id_type_site INTEGER NOT NULL,
   id_entite_legale INTEGER NOT NULL,
   PRIMARY KEY(id_site),
   UNIQUE(code),
   FOREIGN KEY(responsable_id) REFERENCES utilisateur(id_utilisateur),
   FOREIGN KEY(id_type_site) REFERENCES type_site(id_type_site),
   FOREIGN KEY(id_entite_legale) REFERENCES entite_legale(id_entite_legale)
);

CREATE TABLE depot(
   id_depot SERIAL,
   code VARCHAR(20)  NOT NULL,
   nom VARCHAR(100)  NOT NULL,
   type_depot VARCHAR(50) ,
   capacite_max NUMERIC(15,2)  ,
   responsable_id INTEGER,
   site_id INTEGER,
   PRIMARY KEY(id_depot),
   UNIQUE(site_id, code),
   FOREIGN KEY(responsable_id) REFERENCES utilisateur(id_utilisateur),
   FOREIGN KEY(site_id) REFERENCES site(id_site)
);

CREATE TABLE emplacement(
   id_emplacement SERIAL,
   code_emplacement VARCHAR(50)  NOT NULL,
   zone VARCHAR(50) ,
   allee VARCHAR(10) ,
   etagere VARCHAR(10) ,
   niveau VARCHAR(10) ,
   capacite NUMERIC(15,2)  ,
   actif BOOLEAN DEFAULT true,
   id_depot INTEGER NOT NULL,
   PRIMARY KEY(id_emplacement),
   UNIQUE(code_emplacement),
   FOREIGN KEY(id_depot) REFERENCES depot(id_depot)
);

CREATE TABLE lot_article(
   id_lot_article SERIAL,
   numero_lot VARCHAR(50) ,
   numero_serie VARCHAR(50) ,
   date_fabrication DATE,
   date_reception DATE,
   dlc DATE,
   dluo DATE,
   ddm DATE,
   statut VARCHAR(50) ,
   created_at DATE DEFAULT CURRENT_DATE,
   created_by INTEGER,
   PRIMARY KEY(id_lot_article),
   FOREIGN KEY(created_by) REFERENCES utilisateur(id_utilisateur)
);


CREATE TABLE article(
   id_article SERIAL,
   code_article VARCHAR(50)  NOT NULL,
   code_interne VARCHAR(50) ,
   designation VARCHAR(200)  NOT NULL,
   unite_stock VARCHAR(20)  NOT NULL,
   unite_achat VARCHAR(20) ,
   unite_vente VARCHAR(20) ,
   coefficient_achat_stock NUMERIC(10,4)   DEFAULT 1,
   coefficient_stock_vente NUMERIC(10,4)   DEFAULT 1,
   poids NUMERIC(10,3)  ,
   volume NUMERIC(10,3)  ,
   actif BOOLEAN DEFAULT true,
   seuil_reappro NUMERIC(15,4)  ,
   stock_securite NUMERIC(15,4)  ,
   stock_max NUMERIC(15,4)  ,
   -- prix_unitaire NUMERIC(15,4)  ,
   created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
   id_famille_article INTEGER NOT NULL,
   PRIMARY KEY(id_article),
   UNIQUE(code_article),
   FOREIGN KEY(id_famille_article) REFERENCES famille_article(id_famille_article)
);

CREATE TABLE prix_article(
   id_prix_article SERIAL,
   type_prix VARCHAR(20) ,
   valeur NUMERIC(15,4)   NOT NULL,
   devise VARCHAR(3)  DEFAULT 'EUR',
   date_debut DATE NOT NULL,
   date_fin DATE,
   created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
   created_by INTEGER,
   id_article INTEGER NOT NULL,
   id_fournisseur INTEGER NOT NULL,
   PRIMARY KEY(id_prix_article),
   FOREIGN KEY(created_by) REFERENCES utilisateur(id_utilisateur),
   FOREIGN KEY(id_article) REFERENCES article(id_article),
   FOREIGN KEY(id_fournisseur) REFERENCES fournisseur(id_fournisseur)
);

CREATE TABLE utilisateur_role(
   id_utilisateur_role SERIAL,
   date_debut DATE NOT NULL,
   date_fin DATE,
   justification TEXT,
   delegue_par INTEGER,
   id_role INTEGER NOT NULL,
   id_utilisateur INTEGER NOT NULL,
   PRIMARY KEY(id_utilisateur_role),
   UNIQUE(id_utilisateur, id_role, date_debut),
   FOREIGN KEY(delegue_par) REFERENCES utilisateur(id_utilisateur),
   FOREIGN KEY(id_role) REFERENCES role(id_role),
   FOREIGN KEY(id_utilisateur) REFERENCES utilisateur(id_utilisateur)
);

CREATE TABLE employes(
   id_employe SERIAL,
   date_embauche DATE,
   date_fin_contrat DATE,
   id_personne INTEGER NOT NULL,
   id_departement INTEGER NOT NULL,
   id_site INTEGER NOT NULL,
   id_utilisateur INTEGER NOT NULL,
   PRIMARY KEY(id_employe),
   UNIQUE(id_personne),
   UNIQUE(id_utilisateur),
   FOREIGN KEY(id_personne) REFERENCES personnes(id_personne),
   FOREIGN KEY(id_departement) REFERENCES departements(id_departement),
   FOREIGN KEY(id_site) REFERENCES site(id_site),
   FOREIGN KEY(id_utilisateur) REFERENCES utilisateur(id_utilisateur)
);

CREATE TABLE demande_achat(
   id_demande_achat SERIAL,
   numero_da VARCHAR(50)  NOT NULL,
   priorite VARCHAR(20) DEFAULT 'NORMALE', -- BASSE, NORMALE, HAUTE, URGENTE
   motif TEXT NOT NULL, -- Justification obligatoire
   date_demande DATE DEFAULT CURRENT_DATE,
   date_besoin DATE NOT NULL,
   montant_estime NUMERIC(15,2),
   statut VARCHAR(30) DEFAULT 'BROUILLON', -- BROUILLON, SOUMISE, EN_APPROBATION, APPROUVEE, REJETEE, EN_CONSULTATION, BC_GENERE, ANNULEE
   niveau_approbation_courant INTEGER DEFAULT 0,
   date_soumission TIMESTAMP,
   date_approbation TIMESTAMP,
   date_rejet TIMESTAMP,
   motif_rejet TEXT,
   piece_jointe_url TEXT, -- Justificatif obligatoire
   verification_stock_faite BOOLEAN DEFAULT false,
   stock_disponible_verifie NUMERIC(15,4),
   achat_justifie BOOLEAN, -- true si stock insuffisant ou justification validée
   created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
   updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
   id_departement INTEGER NOT NULL,
   id_site INTEGER NOT NULL,
   id_depot INTEGER NOT NULL,
   demandeur_id INTEGER NOT NULL,
   valide_par INTEGER,
   id_entite_legale INTEGER,
   PRIMARY KEY(id_demande_achat),
   UNIQUE(numero_da),
   FOREIGN KEY(id_departement) REFERENCES departements(id_departement),
   FOREIGN KEY(id_site) REFERENCES site(id_site),
   FOREIGN KEY(id_depot) REFERENCES depot(id_depot),
   FOREIGN KEY(demandeur_id) REFERENCES utilisateur(id_utilisateur),
   FOREIGN KEY(valide_par) REFERENCES utilisateur(id_utilisateur),
   FOREIGN KEY(id_entite_legale) REFERENCES entite_legale(id_entite_legale)
);

CREATE TABLE ligne_demande_achat(
   id_ligne_demande_achat SERIAL,
   quantite_demandee NUMERIC(15,4)   NOT NULL,
   quantite_commandee NUMERIC(15,4)   DEFAULT 0,
   quantite_recue NUMERIC(15,4)   DEFAULT 0,
   prix_estime NUMERIC(15,4)  ,
   unite VARCHAR(20) ,
   commentaire TEXT,
   created_at DATE DEFAULT CURRENT_DATE,
   updated_at DATE,
   id_demande_achat INTEGER NOT NULL,
   id_article INTEGER NOT NULL,
   PRIMARY KEY(id_ligne_demande_achat),
   FOREIGN KEY(id_demande_achat) REFERENCES demande_achat(id_demande_achat),
   FOREIGN KEY(id_article) REFERENCES article(id_article)
);

CREATE TABLE bon_commande(
   id_bon_commande SERIAL,
   numero_bc VARCHAR(50)  NOT NULL,
   statut VARCHAR(30) DEFAULT 'BROUILLON', -- BROUILLON, EN_APPROBATION, APPROUVE, EN_SIGNATURE, SIGNE, ENVOYE, PARTIELLEMENT_LIVRE, LIVRE, FACTURE, CLOTURE, ANNULE
   date_commande DATE DEFAULT CURRENT_DATE,
   date_livraison_prevue DATE,
   conditions_paiement VARCHAR(50),
   incoterm VARCHAR(20),
   montant_ht NUMERIC(15,2),
   montant_tva NUMERIC(15,2),
   montant_ttc NUMERIC(15,2),
   devise VARCHAR(3) DEFAULT 'MGA',
   -- Workflow
   date_creation TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
   date_soumission TIMESTAMP,
   date_approbation TIMESTAMP,
   date_signature_1 TIMESTAMP,
   date_signature_2 TIMESTAMP,
   date_envoi_fournisseur TIMESTAMP,
   date_cloture TIMESTAMP,
   -- Signataires
   signataire_1_id INTEGER,
   signataire_2_id INTEGER,
   nb_signatures_requises INTEGER DEFAULT 2,
   -- Annulation
   est_irrevocable BOOLEAN DEFAULT false, -- true après signatures complètes
   motif_annulation TEXT,
   date_annulation TIMESTAMP,
   annule_par INTEGER,
   -- Liens
   created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
   updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
   id_demande_achat INTEGER NOT NULL,
   id_proforma INTEGER, -- Lien vers pro-forma sélectionné
   id_engagement INTEGER, -- Lien vers engagement budgétaire
   id_fournisseur INTEGER NOT NULL,
   createur_id INTEGER NOT NULL,
   valide_par INTEGER,
   PRIMARY KEY(id_bon_commande),
   UNIQUE(numero_bc),
   FOREIGN KEY(id_demande_achat) REFERENCES demande_achat(id_demande_achat),
   FOREIGN KEY(id_fournisseur) REFERENCES fournisseur(id_fournisseur),
   FOREIGN KEY(createur_id) REFERENCES utilisateur(id_utilisateur),
   FOREIGN KEY(valide_par) REFERENCES utilisateur(id_utilisateur),
   FOREIGN KEY(signataire_1_id) REFERENCES utilisateur(id_utilisateur),
   FOREIGN KEY(signataire_2_id) REFERENCES utilisateur(id_utilisateur),
   FOREIGN KEY(annule_par) REFERENCES utilisateur(id_utilisateur)
);

CREATE TABLE ligne_devis_achat(
   id_ligne_devis_achat SERIAL,
   quantite NUMERIC(15,4)   NOT NULL,
   prix_unitaire NUMERIC(15,4)   NOT NULL,
   remise_ligne NUMERIC(5,2)   DEFAULT 0,
   taux_tva NUMERIC(5,2)  ,
   stock_reserve NUMERIC(15,4)   DEFAULT 0,
   article_id INTEGER,
   devis_achat_id INTEGER,
   PRIMARY KEY(id_ligne_devis_achat),
   FOREIGN KEY(article_id) REFERENCES article(id_article),
   FOREIGN KEY(devis_achat_id) REFERENCES devis_achat(id_devis_achat)
);

CREATE TABLE ligne_commande_client(
   id_ligne_commande_client SERIAL,
   quantite_commandee NUMERIC(15,4)   NOT NULL,
   quantite_livree NUMERIC(15,4)   DEFAULT 0,
   quantite_facturee NUMERIC(15,4)   DEFAULT 0,
   prix_unitaire NUMERIC(15,4)   NOT NULL,
   remise_ligne NUMERIC(5,2)   DEFAULT 0,
   taux_tva NUMERIC(5,2)  ,
   ligne_devis_id INTEGER,
   article_id INTEGER,
   commande_id INTEGER,
   PRIMARY KEY(id_ligne_commande_client),
   FOREIGN KEY(ligne_devis_id) REFERENCES ligne_devis(id_ligne_devis),
   FOREIGN KEY(article_id) REFERENCES article(id_article),
   FOREIGN KEY(commande_id) REFERENCES commande_client(id_commande_client)
);

CREATE TABLE livraison(
   id_livraison SERIAL,
   numero_livraison VARCHAR(50)  NOT NULL,
   statut VARCHAR(30)  DEFAULT 'EN_PREPARATION',
   date_livraison DATE DEFAULT CURRENT_DATE,
   transporteur VARCHAR(100) ,
   numero_colis VARCHAR(100) ,
   adresse_livraison TEXT,
   commentaire TEXT,
   created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
   magasinier_id INTEGER,
   depot_id INTEGER,
   client_id INTEGER,
   commande_id INTEGER,
   PRIMARY KEY(id_livraison),
   UNIQUE(numero_livraison),
   FOREIGN KEY(magasinier_id) REFERENCES utilisateur(id_utilisateur),
   FOREIGN KEY(depot_id) REFERENCES depot(id_depot),
   FOREIGN KEY(client_id) REFERENCES client(id_client),
   FOREIGN KEY(commande_id) REFERENCES commande_client(id_commande_client)
);

CREATE TABLE facture_client(
   id_facture_client SERIAL,
   numero_facture VARCHAR(50)  NOT NULL,
   date_facture DATE DEFAULT CURRENT_DATE,
   date_echeance DATE,
   montant_ht NUMERIC(15,2)  ,
   montant_tva NUMERIC(15,2)  ,
   montant_ttc NUMERIC(15,2)  ,
   statut VARCHAR(30)  DEFAULT 'EMISE',
   created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
   comptable_id INTEGER,
   client_id INTEGER,
   livraison_id INTEGER,
   commande_id INTEGER,
   PRIMARY KEY(id_facture_client),
   UNIQUE(numero_facture),
   FOREIGN KEY(comptable_id) REFERENCES utilisateur(id_utilisateur),
   FOREIGN KEY(client_id) REFERENCES client(id_client),
   FOREIGN KEY(livraison_id) REFERENCES livraison(id_livraison),
   FOREIGN KEY(commande_id) REFERENCES commande_client(id_commande_client)
);

CREATE TABLE avoir(
   id_avoir SERIAL,
   numero_avoir VARCHAR(50)  NOT NULL,
   motif VARCHAR(100) ,
   montant_ht NUMERIC(15,2)  ,
   montant_tva NUMERIC(15,2)  ,
   montant_ttc NUMERIC(15,2)  ,
   statut VARCHAR(30)  DEFAULT 'EMIS',
   created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
   created_by INTEGER,
   client_id INTEGER,
   facture_id INTEGER,
   PRIMARY KEY(id_avoir),
   UNIQUE(numero_avoir),
   FOREIGN KEY(created_by) REFERENCES utilisateur(id_utilisateur),
   FOREIGN KEY(client_id) REFERENCES client(id_client),
   FOREIGN KEY(facture_id) REFERENCES facture_client(id_facture_client)
);

CREATE TABLE kpi_stock(
   id_kpi_stock SERIAL,
   periode DATE NOT NULL,
   valeur_stock_total NUMERIC(15,2)  ,
   rotation_stock NUMERIC(10,2)  ,
   taux_precision NUMERIC(5,2)  ,
   valeur_obsolescence NUMERIC(15,2)  ,
   productivite_picking NUMERIC(10,2)  ,
   taux_erreurs_picking NUMERIC(5,2)  ,
   delai_reception NUMERIC(10,2)  ,
   created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
   depot_id INTEGER,
   PRIMARY KEY(id_kpi_stock),
   FOREIGN KEY(depot_id) REFERENCES depot(id_depot)
);

CREATE TABLE plan_inventaire(
   id_plan_inventaire SERIAL,
   type_inventaire VARCHAR(30) ,
   annee INTEGER,
   mois INTEGER,
   statut VARCHAR(30)  DEFAULT 'PLANIFIE',
   date_debut_prevue DATE,
   date_fin_prevue DATE,
   date_debut_reelle DATE,
   date_fin_reelle DATE,
   frequence_jours INTEGER,
   created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
   responsable_id INTEGER,
   depot_id INTEGER,
   PRIMARY KEY(id_plan_inventaire),
   FOREIGN KEY(responsable_id) REFERENCES utilisateur(id_utilisateur),
   FOREIGN KEY(depot_id) REFERENCES depot(id_depot)
);

CREATE TABLE snapshot_stock(
   id_snapshot_stock SERIAL,
   date_snapshot DATE NOT NULL,
   quantite_disponible NUMERIC(15,4)  ,
   quantite_reservee NUMERIC(15,4)  ,
   valeur_stock NUMERIC(15,2)  ,
   cout_moyen NUMERIC(15,4)  ,
   created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
   article_id INTEGER,
   depot_id INTEGER,
   PRIMARY KEY(id_snapshot_stock),
   UNIQUE(date_snapshot, depot_id, article_id),
   FOREIGN KEY(article_id) REFERENCES article(id_article),
   FOREIGN KEY(depot_id) REFERENCES depot(id_depot)
);

CREATE TABLE ajustement_stock(
   id_ajustement_stock SERIAL,
   numero_ajustement VARCHAR(50)  NOT NULL,
   type_ajustement VARCHAR(30) ,
   statut VARCHAR(30)  DEFAULT 'DEMANDE',
   date_demande DATE DEFAULT CURRENT_DATE,
   date_validation DATE,
   montant_total NUMERIC(15,2)  ,
   commentaire TEXT,
   created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
   validateur_id INTEGER,
   demandeur_id INTEGER,
   depot_id INTEGER,
   PRIMARY KEY(id_ajustement_stock),
   UNIQUE(numero_ajustement),
   FOREIGN KEY(validateur_id) REFERENCES utilisateur(id_utilisateur),
   FOREIGN KEY(demandeur_id) REFERENCES utilisateur(id_utilisateur),
   FOREIGN KEY(depot_id) REFERENCES depot(id_depot)
);

CREATE TABLE ligne_ajustement(
   id_ligne_ajustement SERIAL,
   lot_numero VARCHAR(100) ,
   quantite_theorique NUMERIC(15,4)  ,
   quantite_physique NUMERIC(15,4)  ,
   ecart NUMERIC(15,4)  ,
   cout_unitaire NUMERIC(15,4)  ,
   valeur_ecart NUMERIC(15,2)  ,
   commentaire TEXT,
   emplacement_id INTEGER,
   article_id INTEGER,
   ajustement_id INTEGER,
   PRIMARY KEY(id_ligne_ajustement),
   FOREIGN KEY(emplacement_id) REFERENCES emplacement(id_emplacement),
   FOREIGN KEY(article_id) REFERENCES article(id_article),
   FOREIGN KEY(ajustement_id) REFERENCES ajustement_stock(id_ajustement_stock)
);

CREATE TABLE kpi_achats(
   id_kpi_achats SERIAL,
   periode DATE NOT NULL,
   nb_demandes INTEGER,
   nb_commandes INTEGER,
   delai_moyen_da_bc NUMERIC(10,2)  ,
   taux_conformite_reception NUMERIC(5,2)  ,
   taux_litiges_facture NUMERIC(5,2)  ,
   montant_achats NUMERIC(15,2)  ,
   created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
   acheteur_id INTEGER,
   fournisseur_id INTEGER,
   site_id INTEGER,
   PRIMARY KEY(id_kpi_achats),
   FOREIGN KEY(acheteur_id) REFERENCES utilisateur(id_utilisateur),
   FOREIGN KEY(fournisseur_id) REFERENCES fournisseur(id_fournisseur),
   FOREIGN KEY(site_id) REFERENCES site(id_site)
);

CREATE TABLE kpi_ventes(
   id_kpi_ventes SERIAL,
   periode DATE NOT NULL,
   ca_ht NUMERIC(15,2)  ,
   ca_ttc NUMERIC(15,2)  ,
   marge_brute NUMERIC(15,2)  ,
   taux_marge NUMERIC(5,2)  ,
   nb_commandes INTEGER,
   taux_annulation NUMERIC(5,2)  ,
   montant_remises NUMERIC(15,2)  ,
   created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
   client_id INTEGER,
   commercial_id INTEGER,
   site_id INTEGER,
   PRIMARY KEY(id_kpi_ventes),
   FOREIGN KEY(client_id) REFERENCES client(id_client),
   FOREIGN KEY(commercial_id) REFERENCES utilisateur(id_utilisateur),
   FOREIGN KEY(site_id) REFERENCES site(id_site)
);

CREATE TABLE reservation_stock(
   id_reservation_stock SERIAL,
   quantite NUMERIC(15,4)   NOT NULL,
   date_reservation DATE DEFAULT CURRENT_DATE,
   date_expiration DATE,
   statut VARCHAR(20)  DEFAULT 'ACTIVE',
   created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
   depot_id INTEGER,
   article_id INTEGER,
   ligne_commande_id INTEGER,
   commande_id INTEGER,
   PRIMARY KEY(id_reservation_stock),
   FOREIGN KEY(depot_id) REFERENCES depot(id_depot),
   FOREIGN KEY(article_id) REFERENCES article(id_article),
   FOREIGN KEY(ligne_commande_id) REFERENCES ligne_commande_client(id_ligne_commande_client),
   FOREIGN KEY(commande_id) REFERENCES commande_client(id_commande_client)
);

CREATE TABLE transfert_stock(
   id_transfert_stock SERIAL,
   numero_transfert VARCHAR(50)  NOT NULL,
   statut VARCHAR(30)  DEFAULT 'DEMANDE',
   date_demande DATE DEFAULT CURRENT_DATE,
   date_validation DATE,
   date_expedition DATE,
   date_reception DATE,
   commentaire TEXT,
   created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
   validateur_id INTEGER,
   demandeur_id INTEGER,
   depot_destination_id INTEGER,
   depot_origine_id INTEGER,
   PRIMARY KEY(id_transfert_stock),
   UNIQUE(numero_transfert),
   FOREIGN KEY(validateur_id) REFERENCES utilisateur(id_utilisateur),
   FOREIGN KEY(demandeur_id) REFERENCES utilisateur(id_utilisateur),
   FOREIGN KEY(depot_destination_id) REFERENCES depot(id_depot),
   FOREIGN KEY(depot_origine_id) REFERENCES depot(id_depot)
);

CREATE TABLE ligne_transfert(
   id_ligne_transfert SERIAL,
   lot_numero VARCHAR(100) ,
   quantite NUMERIC(15,4)   NOT NULL,
   cout_unitaire NUMERIC(15,4)  ,
   emplacement_destination_id INTEGER,
   emplacement_origine_id INTEGER,
   article_id INTEGER,
   transfert_id INTEGER,
   PRIMARY KEY(id_ligne_transfert),
   FOREIGN KEY(emplacement_destination_id) REFERENCES emplacement(id_emplacement),
   FOREIGN KEY(emplacement_origine_id) REFERENCES emplacement(id_emplacement),
   FOREIGN KEY(article_id) REFERENCES article(id_article),
   FOREIGN KEY(transfert_id) REFERENCES transfert_stock(id_transfert_stock)
);

CREATE TABLE stock(
   id_stock SERIAL,
   date_peremption DATE,
   quantite_disponible NUMERIC(15,4)   NOT NULL DEFAULT 0,
   quantite_reservee NUMERIC(15,4)   NOT NULL DEFAULT 0,
   quantite_bloquee NUMERIC(15,4)   NOT NULL DEFAULT 0,
   cout_unitaire NUMERIC(15,4)  ,
   date_entree DATE DEFAULT CURRENT_DATE,
   created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
   id_emplacement INTEGER NOT NULL,
   id_depot INTEGER NOT NULL,
   id_article INTEGER NOT NULL,
   id_lot_article INTEGER NOT NULL,
   PRIMARY KEY(id_stock),
   FOREIGN KEY(id_emplacement) REFERENCES emplacement(id_emplacement),
   FOREIGN KEY(id_depot) REFERENCES depot(id_depot),
   FOREIGN KEY(id_article) REFERENCES article(id_article),
   FOREIGN KEY(id_lot_article) REFERENCES lot_article(id_lot_article)
);

CREATE TABLE mouvement_stock(
   id_mouvement_stock SERIAL,
   reference_document VARCHAR(100)  NOT NULL,
   type_mouvement VARCHAR(30) ,
   quantite NUMERIC(15,4)   NOT NULL,
   sens CHAR(1)  CHECK(sens IN('E', 'S')),
   cout_unitaire NUMERIC(15,4)  ,
   valeur NUMERIC(15,2)  ,
   date_mouvement TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
   commentaire TEXT,
   id_article INTEGER NOT NULL,
   id_depot INTEGER NOT NULL,
   id_emplacement INTEGER NOT NULL,
   id_lot_article INTEGER NOT NULL,
   PRIMARY KEY(id_mouvement_stock),
   FOREIGN KEY(id_article) REFERENCES article(id_article),
   FOREIGN KEY(id_depot) REFERENCES depot(id_depot),
   FOREIGN KEY(id_emplacement) REFERENCES emplacement(id_emplacement),
   FOREIGN KEY(id_lot_article) REFERENCES lot_article(id_lot_article)
);

CREATE TABLE ligne_bon_commande(
   id_ligne_bon_commande SERIAL,
   quantite_commandee NUMERIC(15,4)   NOT NULL,
   quantite_recue NUMERIC(15,4)   DEFAULT 0,
   prix_unitaire NUMERIC(15,4)   NOT NULL,
   remise NUMERIC(5,2)   DEFAULT 0,
   taux_tva NUMERIC(5,2)  ,
   ligne_da_id INTEGER NOT NULL,
   id_bon_commande INTEGER NOT NULL,
   PRIMARY KEY(id_ligne_bon_commande),
   FOREIGN KEY(ligne_da_id) REFERENCES ligne_demande_achat(id_ligne_demande_achat),
   FOREIGN KEY(id_bon_commande) REFERENCES bon_commande(id_bon_commande)
);

CREATE TABLE reception(
   id_reception SERIAL,
   numero_reception VARCHAR(50) NOT NULL, -- Bon de Réception (BR)
   statut VARCHAR(30) DEFAULT 'EN_COURS', -- EN_COURS, PARTIELLE, COMPLETE, ECART_DETECTE, VALIDEE
   type_reception VARCHAR(20) DEFAULT 'TOTALE', -- TOTALE, PARTIELLE
   date_reception DATE DEFAULT CURRENT_DATE,
   heure_reception TIME DEFAULT CURRENT_TIME,
   -- Transporteur
   transporteur VARCHAR(100),
   numero_colis VARCHAR(100),
   numero_tracking VARCHAR(100),
   -- Contrôle
   controle_quantite_ok BOOLEAN,
   controle_qualite_ok BOOLEAN,
   commentaire_controle TEXT,
   -- Écarts
   ecart_detecte BOOLEAN DEFAULT false,
   type_ecart VARCHAR(50), -- QUANTITE, QUALITE, ARTICLE_MANQUANT
   description_ecart TEXT,
   -- Référence BL
   numero_bl_fournisseur VARCHAR(100), -- Référence du BL reçu
   date_bl DATE,
   -- Validation
   date_validation TIMESTAMP,
   commentaire TEXT,
   created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
   updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
   id_bon_commande INTEGER NOT NULL,
   id_fournisseur INTEGER NOT NULL,
   id_depot INTEGER NOT NULL,
   id_bl_fournisseur INTEGER, -- Lien vers BL enregistré
   magasinier_id INTEGER NOT NULL, -- Qui a réceptionné
   valide_par INTEGER,
   PRIMARY KEY(id_reception),
   UNIQUE(numero_reception),
   FOREIGN KEY(id_bon_commande) REFERENCES bon_commande(id_bon_commande),
   FOREIGN KEY(id_fournisseur) REFERENCES fournisseur(id_fournisseur),
   FOREIGN KEY(id_depot) REFERENCES depot(id_depot),
   FOREIGN KEY(magasinier_id) REFERENCES utilisateur(id_utilisateur),
   FOREIGN KEY(valide_par) REFERENCES utilisateur(id_utilisateur)
);

CREATE TABLE facture_fournisseur(
   id_facture_fournisseur SERIAL,
   numero_facture VARCHAR(100) NOT NULL, -- Numéro fournisseur
   reference_interne VARCHAR(50) NOT NULL, -- Numéro interne système
   date_facture DATE NOT NULL,
   date_reception_facture DATE DEFAULT CURRENT_DATE,
   date_echeance DATE,
   montant_ht NUMERIC(15,2) NOT NULL,
   montant_tva NUMERIC(15,2),
   montant_ttc NUMERIC(15,2) NOT NULL,
   devise VARCHAR(3) DEFAULT 'MGA',
   -- Statuts
   statut VARCHAR(30) DEFAULT 'RECUE', -- RECUE, EN_RAPPROCHEMENT, BLOQUEE, VALIDEE, EN_PAIEMENT, PAYEE, LITIGE
   statut_3way_match VARCHAR(30) DEFAULT 'EN_ATTENTE', -- EN_ATTENTE, EN_COURS, CONFORME, ECART_DETECTE, VALIDE_MANUELLEMENT
   -- 3-way match
   date_rapprochement TIMESTAMP,
   ecart_quantite_detecte BOOLEAN DEFAULT false,
   ecart_prix_detecte BOOLEAN DEFAULT false,
   montant_ecart NUMERIC(15,2),
   commentaire_ecart TEXT,
   -- Validation
   date_validation TIMESTAMP,
   motif_blocage TEXT,
   date_deblocage TIMESTAMP,
   commentaire_deblocage TEXT,
   -- Pièces jointes
   piece_jointe_url TEXT, -- Scan facture
   bl_joint BOOLEAN DEFAULT false, -- BL généralement joint à la facture
   -- Audit séparation tâches
   created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
   updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
   id_bon_commande INTEGER NOT NULL,
   id_fournisseur INTEGER NOT NULL,
   reception_id INTEGER,
   id_bl_fournisseur INTEGER,
   saisi_par INTEGER NOT NULL,
   valide_par INTEGER,
   debloque_par INTEGER,
   PRIMARY KEY(id_facture_fournisseur),
   UNIQUE(reference_interne),
   UNIQUE(numero_facture, id_fournisseur),
   FOREIGN KEY(id_bon_commande) REFERENCES bon_commande(id_bon_commande),
   FOREIGN KEY(id_fournisseur) REFERENCES fournisseur(id_fournisseur),
   FOREIGN KEY(reception_id) REFERENCES reception(id_reception),
   FOREIGN KEY(saisi_par) REFERENCES utilisateur(id_utilisateur),
   FOREIGN KEY(valide_par) REFERENCES utilisateur(id_utilisateur),
   FOREIGN KEY(debloque_par) REFERENCES utilisateur(id_utilisateur)
);

CREATE TABLE ligne_livraison(
   id_ligne_livraison SERIAL,
   quantite NUMERIC(15,4)   NOT NULL,
   lot_numero VARCHAR(100) ,
   commentaire TEXT,
   emplacement_id INTEGER,
   article_id INTEGER,
   ligne_commande_id INTEGER,
   livraison_id INTEGER,
   PRIMARY KEY(id_ligne_livraison),
   FOREIGN KEY(emplacement_id) REFERENCES emplacement(id_emplacement),
   FOREIGN KEY(article_id) REFERENCES article(id_article),
   FOREIGN KEY(ligne_commande_id) REFERENCES ligne_commande_client(id_ligne_commande_client),
   FOREIGN KEY(livraison_id) REFERENCES livraison(id_livraison)
);

CREATE TABLE detail_plan_inventaire(
   id_detail_plan_inventaire SERIAL,
   date_prevue DATE,
   date_realisee DATE,
   statut VARCHAR(30)  DEFAULT 'A_REALISER',
   compteur_id INTEGER,
   emplacement_id INTEGER,
   famille_id INTEGER,
   article_id INTEGER,
   plan_id INTEGER,
   PRIMARY KEY(id_detail_plan_inventaire),
   FOREIGN KEY(compteur_id) REFERENCES utilisateur(id_utilisateur),
   FOREIGN KEY(emplacement_id) REFERENCES emplacement(id_emplacement),
   FOREIGN KEY(famille_id) REFERENCES famille_article(id_famille_article),
   FOREIGN KEY(article_id) REFERENCES article(id_article),
   FOREIGN KEY(plan_id) REFERENCES plan_inventaire(id_plan_inventaire)
);

CREATE TABLE comptage_inventaire(
   id_comptage_inventaire SERIAL,
   lot_numero VARCHAR(100) ,
   quantite_theorique NUMERIC(15,4)  ,
   quantite_comptee NUMERIC(15,4)  ,
   date_comptage DATE DEFAULT CURRENT_DATE,
   heure_comptage TIME DEFAULT CURRENT_TIME,
   appareil VARCHAR(50) ,
   commentaire TEXT,
   controleur_id INTEGER,
   compteur_id INTEGER,
   emplacement_id INTEGER,
   article_id INTEGER,
   detail_plan_id INTEGER,
   plan_id INTEGER,
   PRIMARY KEY(id_comptage_inventaire),
   UNIQUE(detail_plan_id, article_id, lot_numero, compteur_id),
   FOREIGN KEY(controleur_id) REFERENCES utilisateur(id_utilisateur),
   FOREIGN KEY(compteur_id) REFERENCES utilisateur(id_utilisateur),
   FOREIGN KEY(emplacement_id) REFERENCES emplacement(id_emplacement),
   FOREIGN KEY(article_id) REFERENCES article(id_article),
   FOREIGN KEY(detail_plan_id) REFERENCES detail_plan_inventaire(id_detail_plan_inventaire),
   FOREIGN KEY(plan_id) REFERENCES plan_inventaire(id_plan_inventaire)
);

CREATE TABLE ecart_inventaire(
   id_ecart_inventaire SERIAL,
   quantite_theorique NUMERIC(15,4)  ,
   quantite_physique NUMERIC(15,4)  ,
   ecart_quantite NUMERIC(15,4)  ,
   cout_unitaire NUMERIC(15,4)  ,
   valeur_ecart NUMERIC(15,2)  ,
   taux_ecart NUMERIC(5,2)  ,
   classe_ecart VARCHAR(30) ,
   cause_ecart VARCHAR(100) ,
   action_corrective TEXT,
   date_cloture DATE,
   created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
   responsable_action INTEGER,
   depot_id INTEGER,
   article_id INTEGER,
   comptage_id INTEGER,
   PRIMARY KEY(id_ecart_inventaire),
   FOREIGN KEY(responsable_action) REFERENCES utilisateur(id_utilisateur),
   FOREIGN KEY(depot_id) REFERENCES depot(id_depot),
   FOREIGN KEY(article_id) REFERENCES article(id_article),
   FOREIGN KEY(comptage_id) REFERENCES comptage_inventaire(id_comptage_inventaire)
);

CREATE TABLE ligne_reception(
   id_ligne_reception SERIAL,
   quantite_recue NUMERIC(15,4)   NOT NULL,
   quantite_conforme NUMERIC(15,4)  ,
   quantite_rebut NUMERIC(15,4)   DEFAULT 0,
   cout_unitaire NUMERIC(15,4)  ,
   lot_numero VARCHAR(100) ,
   date_peremption DATE,
   commentaire TEXT,
   id_reception INTEGER NOT NULL,
   id_ligne_bon_commande INTEGER NOT NULL,
   id_article INTEGER NOT NULL,
   id_emplacement INTEGER NOT NULL,
   PRIMARY KEY(id_ligne_reception),
   FOREIGN KEY(id_reception) REFERENCES reception(id_reception),
   FOREIGN KEY(id_ligne_bon_commande) REFERENCES ligne_bon_commande(id_ligne_bon_commande),
   FOREIGN KEY(id_article) REFERENCES article(id_article),
   FOREIGN KEY(id_emplacement) REFERENCES emplacement(id_emplacement)
);

CREATE TABLE caisse(
   id_caisse SERIAL,
   code_caisse VARCHAR(50)  NOT NULL,
   libelle VARCHAR(100)  NOT NULL,
   solde_actuel NUMERIC(15,2)   DEFAULT 0,
   solde_initial NUMERIC(15,2)   DEFAULT 0,
   date_ouverture DATE,
   date_fermeture DATE,
   statut VARCHAR(30)  DEFAULT 'OUVERTE',
   id_site INTEGER,
   responsable_id INTEGER,
   PRIMARY KEY(id_caisse),
   UNIQUE(code_caisse),
   FOREIGN KEY(id_site) REFERENCES site(id_site),
   FOREIGN KEY(responsable_id) REFERENCES utilisateur(id_utilisateur)
);

CREATE TABLE paiement_client(
   id_paiement_client SERIAL,
   numero_paiement VARCHAR(50)  NOT NULL,
   date_paiement DATE DEFAULT CURRENT_DATE,
   montant NUMERIC(15,2)   NOT NULL,
   mode_paiement VARCHAR(30) ,
   reference_paiement VARCHAR(100) ,
   statut VARCHAR(30)  DEFAULT 'VALIDE',
   commentaire TEXT,
   created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
   id_facture_client INTEGER NOT NULL,
   id_caisse INTEGER,
   PRIMARY KEY(id_paiement_client),
   UNIQUE(numero_paiement),
   FOREIGN KEY(id_facture_client) REFERENCES facture_client(id_facture_client),
   FOREIGN KEY(id_caisse) REFERENCES caisse(id_caisse)
);

CREATE TABLE paiement_fournisseur(
   id_paiement_fournisseur SERIAL,
   numero_paiement VARCHAR(50)  NOT NULL,
   date_paiement DATE DEFAULT CURRENT_DATE,
   montant NUMERIC(15,2)   NOT NULL,
   mode_paiement VARCHAR(30) ,
   reference_paiement VARCHAR(100) ,
   statut VARCHAR(30)  DEFAULT 'VALIDE',
   commentaire TEXT,
   created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
   id_facture_fournisseur INTEGER NOT NULL,
   id_caisse INTEGER,
   PRIMARY KEY(id_paiement_fournisseur),
   UNIQUE(numero_paiement),
   FOREIGN KEY(id_facture_fournisseur) REFERENCES facture_fournisseur(id_facture_fournisseur),
   FOREIGN KEY(id_caisse) REFERENCES caisse(id_caisse)
);

CREATE TABLE mouvement_caisse(
   id_mouvement_caisse SERIAL,
   numero_mouvement VARCHAR(50)  NOT NULL,
   type_mouvement VARCHAR(30) ,
   montant NUMERIC(15,2)   NOT NULL,
   sens CHAR(1)  CHECK(sens IN('E', 'S')),
   date_mouvement TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
   reference_document VARCHAR(100) ,
   motif TEXT,
   id_caisse INTEGER NOT NULL,
   id_utilisateur INTEGER,
   id_paiement_client INTEGER,
   id_paiement_fournisseur INTEGER,
   PRIMARY KEY(id_mouvement_caisse),
   UNIQUE(numero_mouvement),
   FOREIGN KEY(id_caisse) REFERENCES caisse(id_caisse),
   FOREIGN KEY(id_utilisateur) REFERENCES utilisateur(id_utilisateur),
   FOREIGN KEY(id_paiement_client) REFERENCES paiement_client(id_paiement_client),
   FOREIGN KEY(id_paiement_fournisseur) REFERENCES paiement_fournisseur(id_paiement_fournisseur)
);

-- ============================================================================
-- MODULE ACHATS - TABLES COMPLEMENTAIRES
-- Architecture ERP - Séparation stricte des tâches & Contrôle interne
-- ============================================================================

-- ============================================================================
-- 1. GESTION BUDGETAIRE ET ENGAGEMENT FINANCE
-- ============================================================================

-- Budget par entité/département/période
CREATE TABLE budget(
   id_budget SERIAL,
   code_budget VARCHAR(50) NOT NULL,
   libelle VARCHAR(200) NOT NULL,
   annee INTEGER NOT NULL,
   mois INTEGER, -- NULL = budget annuel
   montant_alloue NUMERIC(15,2) NOT NULL,
   montant_consomme NUMERIC(15,2) DEFAULT 0,
   montant_engage NUMERIC(15,2) DEFAULT 0, -- Réservations en cours
   montant_disponible NUMERIC(15,2) GENERATED ALWAYS AS (montant_alloue - montant_consomme - montant_engage) STORED,
   statut VARCHAR(30) DEFAULT 'ACTIF',
   date_debut DATE,
   date_fin DATE,
   created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
   updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
   id_entite_legale INTEGER,
   id_departement INTEGER,
   id_site INTEGER,
   responsable_id INTEGER,
   PRIMARY KEY(id_budget),
   UNIQUE(code_budget, annee, mois),
   FOREIGN KEY(id_entite_legale) REFERENCES entite_legale(id_entite_legale),
   FOREIGN KEY(id_departement) REFERENCES departements(id_departement),
   FOREIGN KEY(id_site) REFERENCES site(id_site),
   FOREIGN KEY(responsable_id) REFERENCES utilisateur(id_utilisateur)
);

-- Engagement budgétaire (réservation Finance)
CREATE TABLE engagement_budgetaire(
   id_engagement SERIAL,
   numero_engagement VARCHAR(50) NOT NULL,
   montant_engage NUMERIC(15,2) NOT NULL,
   montant_consomme NUMERIC(15,2) DEFAULT 0,
   montant_restant NUMERIC(15,2) GENERATED ALWAYS AS (montant_engage - montant_consomme) STORED,
   statut VARCHAR(30) DEFAULT 'EN_ATTENTE', -- EN_ATTENTE, VALIDE, REJETE, ANNULE, CLOTURE
   motif_rejet TEXT,
   date_engagement DATE DEFAULT CURRENT_DATE,
   date_validation DATE,
   date_cloture DATE,
   commentaire TEXT,
   created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
   id_budget INTEGER NOT NULL,
   id_demande_achat INTEGER NOT NULL,
   demandeur_id INTEGER NOT NULL,
   validateur_finance_id INTEGER,
   PRIMARY KEY(id_engagement),
   UNIQUE(numero_engagement),
   FOREIGN KEY(id_budget) REFERENCES budget(id_budget),
   FOREIGN KEY(id_demande_achat) REFERENCES demande_achat(id_demande_achat),
   FOREIGN KEY(demandeur_id) REFERENCES utilisateur(id_utilisateur),
   FOREIGN KEY(validateur_finance_id) REFERENCES utilisateur(id_utilisateur)
);

-- ============================================================================
-- 2. HISTORIQUE DES APPROBATIONS (Audit Trail)
-- Note: La logique d'approbation est gérée dans le code via les tables
-- role et utilisateur existantes. Cette table ne sert qu'à la traçabilité.
-- ============================================================================

-- Historique des approbations (audit trail - traçabilité obligatoire)
CREATE TABLE historique_approbation(
   id_historique SERIAL,
   type_document VARCHAR(30) NOT NULL, -- DA, BC, PROFORMA, FACTURE, ENGAGEMENT
   document_id INTEGER NOT NULL,
   numero_document VARCHAR(50), -- Numéro du document pour référence rapide
   niveau_validation INTEGER DEFAULT 1, -- 1=N1, 2=N2, 3=N3
   decision VARCHAR(20) NOT NULL, -- APPROUVE, REJETE, RETOURNE, ANNULE
   commentaire TEXT,
   motif_rejet TEXT,
   montant_document NUMERIC(15,2), -- Pour audit des seuils
   date_decision TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
   ip_address INET,
   user_agent TEXT,
   approbateur_id INTEGER NOT NULL,
   id_role_approbateur INTEGER NOT NULL, -- Role au moment de l'approbation
   delegue_par INTEGER, -- Si approbation par délégation
   PRIMARY KEY(id_historique),
   FOREIGN KEY(approbateur_id) REFERENCES utilisateur(id_utilisateur),
   FOREIGN KEY(id_role_approbateur) REFERENCES role(id_role),
   FOREIGN KEY(delegue_par) REFERENCES utilisateur(id_utilisateur)
);

-- Index pour recherche rapide dans l'historique
CREATE INDEX idx_historique_appro_doc ON historique_approbation(type_document, document_id);
CREATE INDEX idx_historique_appro_date ON historique_approbation(date_decision);
CREATE INDEX idx_historique_appro_user ON historique_approbation(approbateur_id);

-- ============================================================================
-- 3. PRO-FORMA FOURNISSEUR (Consultation multi-fournisseurs)
-- ============================================================================

-- Demande de pro-forma (consultation)
CREATE TABLE consultation_proforma(
   id_consultation SERIAL,
   numero_consultation VARCHAR(50) NOT NULL,
   objet VARCHAR(200) NOT NULL,
   date_consultation DATE DEFAULT CURRENT_DATE,
   date_limite_reponse DATE NOT NULL,
   statut VARCHAR(30) DEFAULT 'EN_COURS', -- EN_COURS, CLOTUREE, ANNULEE
   critere_selection VARCHAR(50) DEFAULT 'MOINS_DISANT', -- MOINS_DISANT, MIEUX_DISANT, AUTRE
   selection_justification TEXT, -- Obligatoire si != MOINS_DISANT
   nb_fournisseurs_consultes INTEGER DEFAULT 0,
   nb_reponses_recues INTEGER DEFAULT 0,
   created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
   closed_at TIMESTAMP,
   id_demande_achat INTEGER NOT NULL,
   createur_id INTEGER NOT NULL,
   validateur_selection_id INTEGER, -- Responsable Achats si sélection != moins-disant
   PRIMARY KEY(id_consultation),
   UNIQUE(numero_consultation),
   FOREIGN KEY(id_demande_achat) REFERENCES demande_achat(id_demande_achat),
   FOREIGN KEY(createur_id) REFERENCES utilisateur(id_utilisateur),
   FOREIGN KEY(validateur_selection_id) REFERENCES utilisateur(id_utilisateur)
);

-- Pro-forma reçus (un par fournisseur consulté)
CREATE TABLE proforma_fournisseur(
   id_proforma SERIAL,
   numero_proforma VARCHAR(100), -- Numéro du fournisseur
   reference_interne VARCHAR(50) NOT NULL, -- Numéro interne système
   date_proforma DATE DEFAULT CURRENT_DATE,
   date_validite DATE,
   delai_livraison_jours INTEGER,
   conditions_paiement VARCHAR(100),
   incoterm VARCHAR(20),
   montant_ht NUMERIC(15,2),
   montant_tva NUMERIC(15,2),
   montant_ttc NUMERIC(15,2),
   devise VARCHAR(3) DEFAULT 'MGA',
   taux_change NUMERIC(15,6) DEFAULT 1,
   montant_converti NUMERIC(15,2), -- Montant en devise de référence
   statut VARCHAR(30) DEFAULT 'RECU', -- RECU, SELECTIONNE, REJETE
   rang_prix INTEGER, -- 1 = moins cher, 2, 3...
   est_moins_disant BOOLEAN DEFAULT false,
   est_selectionne BOOLEAN DEFAULT false,
   motif_selection TEXT, -- Obligatoire si sélectionné et non moins-disant
   motif_rejet TEXT,
   piece_jointe_url TEXT,
   commentaire TEXT,
   created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
   id_consultation INTEGER NOT NULL,
   id_fournisseur INTEGER NOT NULL,
   saisi_par INTEGER NOT NULL,
   PRIMARY KEY(id_proforma),
   UNIQUE(reference_interne),
   UNIQUE(id_consultation, id_fournisseur),
   FOREIGN KEY(id_consultation) REFERENCES consultation_proforma(id_consultation),
   FOREIGN KEY(id_fournisseur) REFERENCES fournisseur(id_fournisseur),
   FOREIGN KEY(saisi_par) REFERENCES utilisateur(id_utilisateur)
);

-- Lignes de pro-forma
CREATE TABLE ligne_proforma(
   id_ligne_proforma SERIAL,
   quantite NUMERIC(15,4) NOT NULL,
   prix_unitaire NUMERIC(15,4) NOT NULL,
   remise_ligne NUMERIC(5,2) DEFAULT 0,
   taux_tva NUMERIC(5,2),
   montant_ligne NUMERIC(15,2),
   delai_specifique_jours INTEGER,
   commentaire TEXT,
   id_proforma INTEGER NOT NULL,
   id_article INTEGER NOT NULL,
   id_ligne_da INTEGER, -- Lien vers ligne DA d'origine
   PRIMARY KEY(id_ligne_proforma),
   FOREIGN KEY(id_proforma) REFERENCES proforma_fournisseur(id_proforma),
   FOREIGN KEY(id_article) REFERENCES article(id_article),
   FOREIGN KEY(id_ligne_da) REFERENCES ligne_demande_achat(id_ligne_demande_achat)
);

-- Comparatif des pro-forma (snapshot pour audit)
CREATE TABLE comparatif_proforma(
   id_comparatif SERIAL,
   date_comparaison TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
   criteres_utilises JSONB, -- Prix, délai, conditions...
   resultat_comparaison JSONB, -- Classement détaillé
   fournisseur_recommande_id INTEGER,
   fournisseur_selectionne_id INTEGER,
   ecart_prix_pourcentage NUMERIC(5,2), -- Écart vs moins-disant
   justification_ecart TEXT,
   id_consultation INTEGER NOT NULL,
   genere_par INTEGER NOT NULL,
   PRIMARY KEY(id_comparatif),
   FOREIGN KEY(fournisseur_recommande_id) REFERENCES fournisseur(id_fournisseur),
   FOREIGN KEY(fournisseur_selectionne_id) REFERENCES fournisseur(id_fournisseur),
   FOREIGN KEY(id_consultation) REFERENCES consultation_proforma(id_consultation),
   FOREIGN KEY(genere_par) REFERENCES utilisateur(id_utilisateur)
);

-- ============================================================================
-- 4. SIGNATAIRES ET HABILITATIONS BC
-- ============================================================================

-- Habilitations de signature (DG, DAF, etc.)
CREATE TABLE habilitation_signature(
   id_habilitation SERIAL,
   type_document VARCHAR(30) NOT NULL, -- BC, DA, CHEQUE, VIREMENT
   montant_min NUMERIC(15,2) DEFAULT 0,
   montant_max NUMERIC(15,2),
   signature_obligatoire BOOLEAN DEFAULT true,
   ordre_signature INTEGER DEFAULT 1, -- 1 = première signature, 2 = co-signature
   date_debut DATE NOT NULL,
   date_fin DATE,
   actif BOOLEAN DEFAULT true,
   created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
   id_utilisateur INTEGER NOT NULL,
   id_role INTEGER NOT NULL,
   id_entite_legale INTEGER,
   accorde_par INTEGER NOT NULL,
   PRIMARY KEY(id_habilitation),
   FOREIGN KEY(id_utilisateur) REFERENCES utilisateur(id_utilisateur),
   FOREIGN KEY(id_role) REFERENCES role(id_role),
   FOREIGN KEY(id_entite_legale) REFERENCES entite_legale(id_entite_legale),
   FOREIGN KEY(accorde_par) REFERENCES utilisateur(id_utilisateur)
);

-- Signatures apposées sur BC
CREATE TABLE signature_bon_commande(
   id_signature SERIAL,
   type_signature VARCHAR(30) NOT NULL, -- APPROBATION, CO_SIGNATURE, VALIDATION_FINALE
   ordre_signature INTEGER NOT NULL,
   date_signature TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
   commentaire TEXT,
   signature_electronique TEXT, -- Hash ou référence signature
   ip_address INET,
   id_bon_commande INTEGER NOT NULL,
   signataire_id INTEGER NOT NULL,
   id_habilitation INTEGER,
   PRIMARY KEY(id_signature),
   UNIQUE(id_bon_commande, signataire_id, type_signature),
   FOREIGN KEY(id_bon_commande) REFERENCES bon_commande(id_bon_commande),
   FOREIGN KEY(signataire_id) REFERENCES utilisateur(id_utilisateur),
   FOREIGN KEY(id_habilitation) REFERENCES habilitation_signature(id_habilitation)
);

-- ============================================================================
-- 5. BON DE LIVRAISON FOURNISSEUR (BL)
-- ============================================================================

-- Bon de livraison fournisseur (document externe)
CREATE TABLE bon_livraison_fournisseur(
   id_bl_fournisseur SERIAL,
   numero_bl_fournisseur VARCHAR(100) NOT NULL, -- Numéro du fournisseur
   reference_interne VARCHAR(50) NOT NULL, -- Numéro interne
   date_bl DATE NOT NULL,
   date_reception_bl DATE DEFAULT CURRENT_DATE,
   transporteur VARCHAR(100),
   numero_tracking VARCHAR(100),
   poids_total NUMERIC(10,3),
   nombre_colis INTEGER,
   commentaire TEXT,
   piece_jointe_url TEXT,
   statut VARCHAR(30) DEFAULT 'RECU', -- RECU, CONTROLE, ECART_DETECTE, VALIDE
   created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
   id_bon_commande INTEGER NOT NULL,
   id_fournisseur INTEGER NOT NULL,
   recu_par INTEGER NOT NULL,
   PRIMARY KEY(id_bl_fournisseur),
   UNIQUE(reference_interne),
   UNIQUE(numero_bl_fournisseur, id_fournisseur),
   FOREIGN KEY(id_bon_commande) REFERENCES bon_commande(id_bon_commande),
   FOREIGN KEY(id_fournisseur) REFERENCES fournisseur(id_fournisseur),
   FOREIGN KEY(recu_par) REFERENCES utilisateur(id_utilisateur)
);

-- Lignes BL fournisseur
CREATE TABLE ligne_bl_fournisseur(
   id_ligne_bl SERIAL,
   quantite_bl NUMERIC(15,4) NOT NULL,
   lot_numero VARCHAR(100),
   date_peremption DATE,
   commentaire TEXT,
   id_bl_fournisseur INTEGER NOT NULL,
   id_article INTEGER NOT NULL,
   id_ligne_bc INTEGER,
   PRIMARY KEY(id_ligne_bl),
   FOREIGN KEY(id_bl_fournisseur) REFERENCES bon_livraison_fournisseur(id_bl_fournisseur),
   FOREIGN KEY(id_article) REFERENCES article(id_article),
   FOREIGN KEY(id_ligne_bc) REFERENCES ligne_bon_commande(id_ligne_bon_commande)
);

-- Écarts BL vs BR (traçabilité obligatoire)
CREATE TABLE ecart_bl_br(
   id_ecart SERIAL,
   type_ecart VARCHAR(30) NOT NULL, -- QUANTITE, QUALITE, ARTICLE_MANQUANT, ARTICLE_NON_COMMANDE
   quantite_bl NUMERIC(15,4),
   quantite_br NUMERIC(15,4),
   ecart_quantite NUMERIC(15,4),
   motif_ecart TEXT NOT NULL,
   action_corrective TEXT,
   statut VARCHAR(30) DEFAULT 'OUVERT', -- OUVERT, EN_TRAITEMENT, RESOLU, CLOTURE
   date_resolution DATE,
   created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
   id_ligne_bl INTEGER,
   id_ligne_reception INTEGER,
   id_article INTEGER NOT NULL,
   constate_par INTEGER NOT NULL,
   resolu_par INTEGER,
   PRIMARY KEY(id_ecart),
   FOREIGN KEY(id_ligne_bl) REFERENCES ligne_bl_fournisseur(id_ligne_bl),
   FOREIGN KEY(id_ligne_reception) REFERENCES ligne_reception(id_ligne_reception),
   FOREIGN KEY(id_article) REFERENCES article(id_article),
   FOREIGN KEY(constate_par) REFERENCES utilisateur(id_utilisateur),
   FOREIGN KEY(resolu_par) REFERENCES utilisateur(id_utilisateur)
);

-- ============================================================================
-- 6. VERIFICATION STOCK PREALABLE
-- ============================================================================
-- NOTE: La vérification du stock est gérée par une règle de gestion dans le code
-- qui consulte directement la table 'stock' lors de la soumission d'une DA.
-- Pas de table dédiée nécessaire.

-- ============================================================================
-- 7. LIGNES FACTURE FOURNISSEUR (pour 3-way match)
-- ============================================================================

-- Lignes facture fournisseur
CREATE TABLE ligne_facture_fournisseur(
   id_ligne_facture SERIAL,
   quantite_facturee NUMERIC(15,4) NOT NULL,
   prix_unitaire NUMERIC(15,4) NOT NULL,
   remise_ligne NUMERIC(5,2) DEFAULT 0,
   taux_tva NUMERIC(5,2),
   montant_ht NUMERIC(15,2),
   montant_tva NUMERIC(15,2),
   montant_ttc NUMERIC(15,2),
   commentaire TEXT,
   id_facture_fournisseur INTEGER NOT NULL,
   id_article INTEGER NOT NULL,
   id_ligne_bc INTEGER,
   id_ligne_reception INTEGER,
   PRIMARY KEY(id_ligne_facture),
   FOREIGN KEY(id_facture_fournisseur) REFERENCES facture_fournisseur(id_facture_fournisseur),
   FOREIGN KEY(id_article) REFERENCES article(id_article),
   FOREIGN KEY(id_ligne_bc) REFERENCES ligne_bon_commande(id_ligne_bon_commande),
   FOREIGN KEY(id_ligne_reception) REFERENCES ligne_reception(id_ligne_reception)
);

-- Détail du 3-way match (BC/BR/Facture)
CREATE TABLE three_way_match(
   id_match SERIAL,
   date_rapprochement TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
   statut_match VARCHAR(30) DEFAULT 'EN_COURS', -- EN_COURS, CONFORME, ECART_DETECTE, VALIDE_MANUELLEMENT
   -- Quantités
   quantite_commandee NUMERIC(15,4),
   quantite_recue NUMERIC(15,4),
   quantite_facturee NUMERIC(15,4),
   ecart_quantite_bc_br NUMERIC(15,4),
   ecart_quantite_br_facture NUMERIC(15,4),
   -- Prix
   prix_commande NUMERIC(15,4),
   prix_facture NUMERIC(15,4),
   ecart_prix NUMERIC(15,4),
   ecart_prix_pourcentage NUMERIC(5,2),
   -- Montants
   montant_commande NUMERIC(15,2),
   montant_reception NUMERIC(15,2),
   montant_facture NUMERIC(15,2),
   ecart_montant NUMERIC(15,2),
   -- Validation
   tolerance_prix_depassee BOOLEAN DEFAULT false,
   tolerance_quantite_depassee BOOLEAN DEFAULT false,
   validation_requise BOOLEAN DEFAULT false,
   motif_ecart TEXT,
   commentaire_validation TEXT,
   date_validation TIMESTAMP,
   id_ligne_bc INTEGER NOT NULL,
   id_ligne_reception INTEGER,
   id_ligne_facture INTEGER,
   valide_par INTEGER,
   PRIMARY KEY(id_match),
   FOREIGN KEY(id_ligne_bc) REFERENCES ligne_bon_commande(id_ligne_bon_commande),
   FOREIGN KEY(id_ligne_reception) REFERENCES ligne_reception(id_ligne_reception),
   FOREIGN KEY(id_ligne_facture) REFERENCES ligne_facture_fournisseur(id_ligne_facture),
   FOREIGN KEY(valide_par) REFERENCES utilisateur(id_utilisateur)
);

-- ============================================================================
-- 8. BLOCAGES ET CONTROLES
-- ============================================================================

-- Blocages factures (séparation des tâches)
CREATE TABLE blocage_facture(
   id_blocage SERIAL,
   type_blocage VARCHAR(50) NOT NULL, -- ECART_PRIX, ECART_QUANTITE, RECEPTION_INCOMPLETE, SEPARATIONS_TACHES
   motif TEXT NOT NULL,
   montant_ecart NUMERIC(15,2),
   statut VARCHAR(30) DEFAULT 'ACTIF', -- ACTIF, LEVE, FORCE
   date_blocage TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
   date_levee TIMESTAMP,
   commentaire_levee TEXT,
   id_facture_fournisseur INTEGER NOT NULL,
   bloque_par_systeme BOOLEAN DEFAULT true,
   leve_par INTEGER,
   PRIMARY KEY(id_blocage),
   FOREIGN KEY(id_facture_fournisseur) REFERENCES facture_fournisseur(id_facture_fournisseur),
   FOREIGN KEY(leve_par) REFERENCES utilisateur(id_utilisateur)
);

-- Contrôle séparation des tâches (audit)
CREATE TABLE controle_separation_taches(
   id_controle SERIAL,
   type_controle VARCHAR(50) NOT NULL, -- DA_APPROBATION, BC_APPROBATION, RECEPTION_FACTURE, ACHAT_PAIEMENT
   document_type VARCHAR(30) NOT NULL,
   document_id INTEGER NOT NULL,
   utilisateur_action1 INTEGER NOT NULL,
   action1 VARCHAR(50) NOT NULL,
   date_action1 TIMESTAMP NOT NULL,
   utilisateur_action2 INTEGER,
   action2 VARCHAR(50),
   date_action2 TIMESTAMP,
   conflit_detecte BOOLEAN DEFAULT false,
   description_conflit TEXT,
   action_corrective TEXT,
   statut VARCHAR(30) DEFAULT 'EN_COURS', -- EN_COURS, CONFORME, VIOLATION, EXCEPTION_VALIDEE
   date_controle TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
   valide_exception_par INTEGER,
   PRIMARY KEY(id_controle),
   FOREIGN KEY(utilisateur_action1) REFERENCES utilisateur(id_utilisateur),
   FOREIGN KEY(utilisateur_action2) REFERENCES utilisateur(id_utilisateur),
   FOREIGN KEY(valide_exception_par) REFERENCES utilisateur(id_utilisateur)
);

-- ============================================================================
-- 9. NOTIFICATIONS ET ALERTES
-- ============================================================================

-- Notifications système
CREATE TABLE notification_achat(
   id_notification SERIAL,
   type_notification VARCHAR(50) NOT NULL, -- DA_SOUMISE, BC_A_SIGNER, STOCK_VERIFIE, BUDGET_INSUFFISANT
   titre VARCHAR(200) NOT NULL,
   message TEXT,
   priorite VARCHAR(20) DEFAULT 'NORMALE', -- BASSE, NORMALE, HAUTE, URGENTE
   lue BOOLEAN DEFAULT false,
   date_lecture TIMESTAMP,
   document_type VARCHAR(30),
   document_id INTEGER,
   lien_action VARCHAR(500),
   created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
   expire_at TIMESTAMP,
   destinataire_id INTEGER NOT NULL,
   emetteur_id INTEGER,
   PRIMARY KEY(id_notification),
   FOREIGN KEY(destinataire_id) REFERENCES utilisateur(id_utilisateur),
   FOREIGN KEY(emetteur_id) REFERENCES utilisateur(id_utilisateur)
);

-- ============================================================================
-- 10. PARAMETRAGE TOLERANCES ET SEUILS
-- ============================================================================

-- Paramètres système achats
CREATE TABLE parametre_achat(
   id_parametre SERIAL,
   code_parametre VARCHAR(50) NOT NULL,
   libelle VARCHAR(200) NOT NULL,
   valeur VARCHAR(500) NOT NULL,
   type_valeur VARCHAR(20) DEFAULT 'TEXT', -- TEXT, NUMBER, BOOLEAN, JSON
   categorie VARCHAR(50), -- TOLERANCE, SEUIL, WORKFLOW, GENERAL
   description TEXT,
   modifiable BOOLEAN DEFAULT true,
   actif BOOLEAN DEFAULT true,
   created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
   updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
   id_entite_legale INTEGER, -- NULL = global
   modifie_par INTEGER,
   PRIMARY KEY(id_parametre),
   UNIQUE(code_parametre, id_entite_legale),
   FOREIGN KEY(id_entite_legale) REFERENCES entite_legale(id_entite_legale),
   FOREIGN KEY(modifie_par) REFERENCES utilisateur(id_utilisateur)
);

-- ============================================================================
-- 11. KPI ACHATS DETAILLES
-- ============================================================================

-- KPI détaillés achats (extension de kpi_achats existant)
CREATE TABLE kpi_achats_detail(
   id_kpi_detail SERIAL,
   periode DATE NOT NULL,
   -- Cycle times
   delai_moyen_da_approbation NUMERIC(10,2), -- jours
   delai_moyen_consultation_proforma NUMERIC(10,2),
   delai_moyen_validation_finance NUMERIC(10,2),
   delai_moyen_signature_bc NUMERIC(10,2),
   delai_moyen_livraison NUMERIC(10,2),
   -- Taux
   taux_da_rejetees NUMERIC(5,2),
   taux_commandes_urgentes NUMERIC(5,2),
   taux_selection_non_moins_disant NUMERIC(5,2),
   taux_ecart_bl_br NUMERIC(5,2),
   taux_blocage_facture NUMERIC(5,2),
   taux_respect_budget NUMERIC(5,2),
   -- Volumes
   nb_da_creees INTEGER,
   nb_da_approuvees INTEGER,
   nb_consultations INTEGER,
   nb_bc_emis INTEGER,
   nb_receptions INTEGER,
   nb_factures_traitees INTEGER,
   -- Montants
   montant_total_engage NUMERIC(15,2),
   montant_total_commande NUMERIC(15,2),
   montant_total_facture NUMERIC(15,2),
   montant_ecarts_detectes NUMERIC(15,2),
   -- Fournisseurs
   nb_fournisseurs_actifs INTEGER,
   top5_fournisseurs_pourcentage NUMERIC(5,2), -- Concentration
   created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
   id_entite_legale INTEGER,
   id_site INTEGER,
   PRIMARY KEY(id_kpi_detail),
   UNIQUE(periode, id_entite_legale, id_site),
   FOREIGN KEY(id_entite_legale) REFERENCES entite_legale(id_entite_legale),
   FOREIGN KEY(id_site) REFERENCES site(id_site)
);

-- ============================================================================
-- INDEX POUR PERFORMANCES
-- ============================================================================

CREATE INDEX idx_budget_entite_annee ON budget(id_entite_legale, annee);
CREATE INDEX idx_engagement_statut ON engagement_budgetaire(statut);
CREATE INDEX idx_engagement_da ON engagement_budgetaire(id_demande_achat);
CREATE INDEX idx_proforma_consultation ON proforma_fournisseur(id_consultation);
CREATE INDEX idx_proforma_fournisseur ON proforma_fournisseur(id_fournisseur);
CREATE INDEX idx_signature_bc ON signature_bon_commande(id_bon_commande);
CREATE INDEX idx_bl_bc ON bon_livraison_fournisseur(id_bon_commande);
CREATE INDEX idx_3way_bc ON three_way_match(id_ligne_bc);
CREATE INDEX idx_blocage_facture ON blocage_facture(id_facture_fournisseur, statut);
CREATE INDEX idx_notification_dest ON notification_achat(destinataire_id, lue);