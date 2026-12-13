-- =============================================================================================
-- Base de données COMPLÈTE du projet EcoleJEE : ecole3 (MySQL 5.7 / 8.x)
-- =============================================================================================
-- Un seul fichier crée tout : les 7 tables, les clés étrangères (cascade), les déclencheurs,
-- les comptes de connexion et des données de démonstration cohérentes.
--
-- Utilisation :
--   terminal    : mysql -u root -p < data/ecole3.sql
--   phpMyAdmin  : onglet « Importer » (au niveau du serveur, pas besoin de choisir une base) > ce fichier > Exécuter
--   Docker      : automatique au premier lancement (docker compose up)
--
-- ATTENTION : ce script SUPPRIME puis recrée les tables de la base ecole3 (les données présentes sont perdues).
-- Pour mettre à jour une base existante SANS perdre ses données : data/cascade.sql puis data/evolutions.sql.
--
-- Comptes de connexion (à changer avant une vraie mise en production) :
--   admin / admin123  -> rôle ADMIN        (gestion complète, espace administrateur)
--   user  / user123   -> rôle UTILISATEUR  (consultation seulement)
--
-- Les dates des emprunts sont calculées à partir d'aujourd'hui (NOW() - INTERVAL n DAY) :
-- la démonstration reste valable quel que soit le jour de l'import (un livre est toujours en retard).
-- =============================================================================================

SET NAMES utf8mb4;
CREATE DATABASE IF NOT EXISTS `ecole3` DEFAULT CHARACTER SET utf8mb4;
USE `ecole3`;

-- chambre et eleve se référencent mutuellement : on coupe la vérification des clés pour tout supprimer
SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS `emprunt`;
DROP TABLE IF EXISTS `inscrit`;
DROP TABLE IF EXISTS `livre`;
DROP TABLE IF EXISTS `chambre`;
DROP TABLE IF EXISTS `eleve`;
DROP TABLE IF EXISTS `uv`;
DROP TABLE IF EXISTS `utilisateur`;
SET FOREIGN_KEY_CHECKS = 1;

-- =============================================================================================
-- 1. Structure des tables
-- =============================================================================================

CREATE TABLE `eleve` (
  `num` varchar(100) NOT NULL COMMENT 'Numéro identifiant l''élève',
  `no` int DEFAULT NULL COMMENT 'Numéro de la chambre de l''élève (NULL = sans chambre)',
  `nom` varchar(50) DEFAULT NULL COMMENT 'Nom de l''élève',
  `age` tinyint DEFAULT NULL COMMENT 'Âge de l''élève',
  `adresse` varchar(200) DEFAULT NULL COMMENT 'Adresse de l''élève',
  PRIMARY KEY (`num`),
  KEY `Eleve_index_Chambre` (`no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Table contenant l''ensemble des élèves';

CREATE TABLE `chambre` (
  `no` int NOT NULL COMMENT 'Numéro identifiant la chambre',
  `num` varchar(100) DEFAULT NULL COMMENT 'Élève qui occupe la chambre (NULL = libre)',
  `prix` float NOT NULL COMMENT 'Prix de location de la chambre',
  PRIMARY KEY (`no`),
  KEY `Chambre_index_Eleve` (`num`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Table des chambres éventuellement associées aux élèves';

CREATE TABLE `livre` (
  `cote` varchar(100) NOT NULL COMMENT 'Numéro identifiant le livre',
  `num` varchar(100) DEFAULT NULL COMMENT 'Élève qui a emprunté le livre (NULL = disponible)',
  `titre` varchar(100) NOT NULL COMMENT 'Titre du livre',
  `datepret` datetime DEFAULT NULL COMMENT 'Date et heure du prêt en cours',
  PRIMARY KEY (`cote`),
  KEY `Livre_index_Eleve` (`num`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Livres de la bibliothèque (emprunt en cours)';

-- Historique : livre.num / livre.datepret ne gardent que l'emprunt en cours ; ici, chaque prêt et son retour.
-- date_retour NULL = emprunt en cours. Élève supprimé : num passe à NULL, la ligne reste dans l'historique du livre.
CREATE TABLE `emprunt` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT 'Identifiant de l''emprunt',
  `cote` varchar(100) NOT NULL COMMENT 'Livre emprunté',
  `num` varchar(100) DEFAULT NULL COMMENT 'Élève emprunteur (NULL si l''élève a été supprimé)',
  `date_emprunt` datetime NOT NULL COMMENT 'Date et heure du prêt',
  `date_retour` datetime DEFAULT NULL COMMENT 'Date et heure du retour (NULL = en cours)',
  PRIMARY KEY (`id`),
  KEY `emprunt_cote` (`cote`, `date_retour`),
  KEY `emprunt_num` (`num`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Historique des emprunts de livres';

CREATE TABLE `uv` (
  `code` varchar(100) NOT NULL COMMENT 'Code de l''UV',
  `nbh` tinyint NOT NULL COMMENT 'Nombre d''heures de cours',
  `coord` varchar(255) DEFAULT NULL COMMENT 'Coordinateur (responsable) de l''UV',
  `intitule` varchar(150) DEFAULT NULL COMMENT 'Intitulé (nom complet) de l''UV',
  `credits` tinyint UNSIGNED DEFAULT NULL COMMENT 'Crédits ECTS obtenus en validant l''UV',
  `capacite` smallint UNSIGNED DEFAULT NULL COMMENT 'Nombre maximum d''inscrits (NULL = pas de limite)',
  PRIMARY KEY (`code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Unités de valeur (cours)';

-- Relation N-N entre eleve et uv, avec la note
CREATE TABLE `inscrit` (
  `code` varchar(100) NOT NULL COMMENT 'Code de l''UV',
  `num` varchar(100) NOT NULL COMMENT 'Numéro de l''élève',
  `note` float DEFAULT NULL COMMENT 'Note sur 20 (NULL = pas encore notée)',
  PRIMARY KEY (`code`, `num`),
  KEY `inscrit_index_Eleve` (`num`),
  KEY `inscrit_index_Uv` (`code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Inscriptions des élèves aux UV';

-- Comptes de connexion : le mot de passe n'est jamais stocké en clair, seulement une empreinte PBKDF2
-- au format  pbkdf2$<itérations>$<sel en Base64>$<empreinte en Base64>  (voir utils/MotDePasse.java)
CREATE TABLE `utilisateur` (
  `login` varchar(50) NOT NULL COMMENT 'Identifiant de connexion',
  `motdepasse` varchar(255) NOT NULL COMMENT 'Empreinte PBKDF2 du mot de passe (jamais le mot de passe en clair)',
  `role` enum('ADMIN','UTILISATEUR') NOT NULL DEFAULT 'UTILISATEUR' COMMENT 'ADMIN = gestion complète, UTILISATEUR = consultation',
  PRIMARY KEY (`login`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Comptes autorisés à se connecter à l''application';

-- =============================================================================================
-- 2. Données de démonstration (les clés étrangères sont ajoutées après, et vérifient ces données)
-- =============================================================================================

START TRANSACTION;

INSERT INTO `utilisateur` (`login`, `motdepasse`, `role`) VALUES
('admin', 'pbkdf2$120000$fi+x8lQIv1yHUiedRiVInw==$HHcN1kXJwXgQ8krWiF8CSTSGjNEOVb6Zyi9rkH7pZTE=', 'ADMIN'),
('user', 'pbkdf2$120000$wD8aVlOU/IunVlVO0zPb9Q==$Lflg/xWC014+x9q7DCXRRnsAcn3rNCWycuHRaJbrQuA=', 'UTILISATEUR');

-- 8 élèves : 5 logés (chambres 1, 2, 3, 5, 6), 3 sans chambre
INSERT INTO `eleve` (`num`, `no`, `nom`, `age`, `adresse`) VALUES
('AGUE001', 1, 'AGUE MAX', 40, '18 Rue Labat 75018 Paris'),
('TAHAE002', 2, 'TAHA RIDENE', 30, '12 Rue des Chantiers 78000 Versailles'),
('TABIS003', 3, 'Ghislaine TABIS', 30, '12 Rue du Louvre 75001 Paris'),
('LAURENCY004', NULL, 'LAURENCY Patrick', 52, '79 Rue des Poules 75015 Paris'),
('KAMTO005', 5, 'KAMTO Diogène', 50, '54 Rue des Ebisoires 78300 Poissy'),
('MARTIN006', NULL, 'Éloïse MARTIN', 21, '3 Avenue Foch 75116 Paris'),
('DUPONT007', 6, 'Lucas DUPONT', 23, '8 Place Bellecour 69002 Lyon'),
('BENALI008', NULL, 'Yasmine BENALI', 22, '25 Rue Nationale 59000 Lille');

-- 7 chambres : l'occupant est le même que eleve.no (les deux côtés de la relation sont cohérents) ; 4 et 7 libres
INSERT INTO `chambre` (`no`, `num`, `prix`) VALUES
(1, 'AGUE001', 350.25),
(2, 'TAHAE002', 400.55),
(3, 'TABIS003', 350.25),
(4, NULL, 400.55),
(5, 'KAMTO005', 250.45),
(6, 'DUPONT007', 150.75),
(7, NULL, 200.25);

-- 7 livres : 3 empruntés (dont ISBN10000 depuis 45 jours : en retard dans le tableau de bord), 4 disponibles
INSERT INTO `livre` (`cote`, `num`, `titre`, `datepret`) VALUES
('ISBN10000', 'AGUE001', 'Un vase d''honneur', NOW() - INTERVAL 45 DAY),
('ISBN10001', NULL, 'Seul au monde', NULL),
('ISBN10002', 'TABIS003', 'Meurtre à la Maison-Blanche', NOW() - INTERVAL 5 DAY),
('ISBN10003', NULL, 'Double Impact', NULL),
('ISBN10004', NULL, 'Le Petit Prince', NULL),
('ISBN10005', 'MARTIN006', 'Les Misérables', NOW() - INTERVAL 12 DAY),
('ISBN10006', NULL, 'Vingt mille lieues sous les mers', NULL);

-- Historique : les 3 emprunts en cours (mêmes dates que la table livre) + des emprunts terminés
INSERT INTO `emprunt` (`cote`, `num`, `date_emprunt`, `date_retour`) VALUES
('ISBN10000', 'DUPONT007', NOW() - INTERVAL 120 DAY, NOW() - INTERVAL 100 DAY),
('ISBN10005', 'AGUE001', NOW() - INTERVAL 90 DAY, NOW() - INTERVAL 70 DAY),
('ISBN10001', 'TAHAE002', NOW() - INTERVAL 60 DAY, NOW() - INTERVAL 50 DAY),
('ISBN10000', 'AGUE001', NOW() - INTERVAL 45 DAY, NULL),
('ISBN10004', 'KAMTO005', NOW() - INTERVAL 30 DAY, NOW() - INTERVAL 20 DAY),
('ISBN10001', 'BENALI008', NOW() - INTERVAL 25 DAY, NOW() - INTERVAL 15 DAY),
('ISBN10005', 'MARTIN006', NOW() - INTERVAL 12 DAY, NULL),
('ISBN10002', 'TABIS003', NOW() - INTERVAL 5 DAY, NULL);

-- 5 UV : BDD_Grp1 a 3 places et 3 inscrits (complète : une 4e inscription est refusée) ; Anglais sans limite
INSERT INTO `uv` (`code`, `nbh`, `coord`, `intitule`, `credits`, `capacite`) VALUES
('JAVA_Grp1', 30, 'Mr RIDENE', 'Programmation Java et JEE', 6, 30),
('maths_info_Grp1', 26, 'Mme ASSELAH', 'Mathématiques pour l''informatique', 5, 25),
('Web_Service_Grp1', 10, 'Mr PLASSE', 'Services web REST et SOAP', 3, 15),
('BDD_Grp1', 20, 'Mme NGUYEN', 'Bases de données relationnelles', 4, 3),
('Anglais_Grp1', 15, 'Mr SMITH', 'Anglais technique', 2, NULL);

-- Inscriptions (note NULL = pas encore notée)
INSERT INTO `inscrit` (`code`, `num`, `note`) VALUES
('JAVA_Grp1', 'AGUE001', 14.5),
('JAVA_Grp1', 'TAHAE002', 12),
('JAVA_Grp1', 'TABIS003', 16),
('JAVA_Grp1', 'KAMTO005', NULL),
('JAVA_Grp1', 'MARTIN006', 17.5),
('maths_info_Grp1', 'AGUE001', 11),
('maths_info_Grp1', 'LAURENCY004', 9.5),
('maths_info_Grp1', 'DUPONT007', 13),
('Web_Service_Grp1', 'TAHAE002', 15),
('Web_Service_Grp1', 'BENALI008', NULL),
('BDD_Grp1', 'TABIS003', 18),
('BDD_Grp1', 'DUPONT007', 10.5),
('BDD_Grp1', 'BENALI008', 14),
('Anglais_Grp1', 'LAURENCY004', NULL),
('Anglais_Grp1', 'MARTIN006', 16);

COMMIT;

-- =============================================================================================
-- 3. Clés étrangères et règles de cascade (équivalent des CascadeType de JPA, mais dans la base)
-- =============================================================================================
-- ┌───────────────┬────────────┬───────────┬──────────────────────────────────────────────────────┐
-- │ Clé           │ Vers       │ ON UPDATE │ ON DELETE                                            │
-- ├───────────────┼────────────┼───────────┼──────────────────────────────────────────────────────┤
-- │ inscrit.num   │ eleve.num  │ CASCADE   │ CASCADE  : élève supprimé → ses inscriptions aussi   │
-- │ inscrit.code  │ uv.code    │ CASCADE   │ CASCADE  : UV supprimée → ses inscriptions aussi     │
-- │ livre.num     │ eleve.num  │ CASCADE   │ SET NULL : élève supprimé → livre rendu              │
-- │ chambre.num   │ eleve.num  │ CASCADE   │ SET NULL : élève supprimé → chambre libérée          │
-- │ eleve.no      │ chambre.no │ CASCADE   │ SET NULL : chambre supprimée → élève sans chambre    │
-- │ emprunt.cote  │ livre.cote │ CASCADE   │ CASCADE  : livre supprimé → son historique aussi     │
-- │ emprunt.num   │ eleve.num  │ CASCADE   │ SET NULL : élève supprimé → historique gardé         │
-- └───────────────┴────────────┴───────────┴──────────────────────────────────────────────────────┘
-- ON UPDATE CASCADE : changer le numéro d'un élève met à jour sa chambre, ses livres, ses inscriptions et son historique.

ALTER TABLE `inscrit`
  ADD CONSTRAINT `inscrit_fk1` FOREIGN KEY (`num`) REFERENCES `eleve` (`num`) ON DELETE CASCADE ON UPDATE CASCADE,
  ADD CONSTRAINT `inscrit_fk2` FOREIGN KEY (`code`) REFERENCES `uv` (`code`) ON DELETE CASCADE ON UPDATE CASCADE;

ALTER TABLE `livre`
  ADD CONSTRAINT `livre_fk1` FOREIGN KEY (`num`) REFERENCES `eleve` (`num`) ON DELETE SET NULL ON UPDATE CASCADE;

ALTER TABLE `chambre`
  ADD CONSTRAINT `chambre_fk1` FOREIGN KEY (`num`) REFERENCES `eleve` (`num`) ON DELETE SET NULL ON UPDATE CASCADE;

ALTER TABLE `eleve`
  ADD CONSTRAINT `Eleve_fk1` FOREIGN KEY (`no`) REFERENCES `chambre` (`no`) ON DELETE SET NULL ON UPDATE CASCADE;

ALTER TABLE `emprunt`
  ADD CONSTRAINT `emprunt_fk1` FOREIGN KEY (`cote`) REFERENCES `livre` (`cote`) ON DELETE CASCADE ON UPDATE CASCADE,
  ADD CONSTRAINT `emprunt_fk2` FOREIGN KEY (`num`) REFERENCES `eleve` (`num`) ON DELETE SET NULL ON UPDATE CASCADE;

-- =============================================================================================
-- 4. Déclencheurs : ce qu'une clé étrangère ne sait pas faire seule
-- =============================================================================================
-- Une clé étrangère ne met à NULL que sa propre colonne : à la suppression d'un élève, ses livres sont rendus
-- (num ET datepret à NULL) et ses emprunts en cours sont clôturés dans l'historique, même si la suppression
-- est faite directement en SQL, sans passer par l'application.

DROP TRIGGER IF EXISTS `eleve_avant_suppression`;
CREATE TRIGGER `eleve_avant_suppression` BEFORE DELETE ON `eleve` FOR EACH ROW
  UPDATE `livre` SET `num` = NULL, `datepret` = NULL WHERE `num` = OLD.`num`;

DROP TRIGGER IF EXISTS `eleve_avant_suppression_emprunts`;
CREATE TRIGGER `eleve_avant_suppression_emprunts` BEFORE DELETE ON `eleve` FOR EACH ROW
  UPDATE `emprunt` SET `date_retour` = NOW() WHERE `num` = OLD.`num` AND `date_retour` IS NULL;
