-- Démonstration des mises à jour et suppressions en cascade (pour la soutenance).
--   mysql -u root -p --table ecole3 < data/demo-cascade.sql     (ou phpMyAdmin > onglet SQL > coller le script)
--
-- Tout se passe dans une transaction annulée à la fin (ROLLBACK) : la base n'est PAS modifiée.
-- Les requêtes UPDATE et DELETE ne touchent QU'UNE table à chaque fois : tout le reste est fait par MySQL
-- (clés étrangères ON UPDATE / ON DELETE et déclencheurs).

SET NAMES utf8mb4;
USE `ecole3`;
START TRANSACTION;

-- 0. Jeu d'essai : une chambre double occupée par deux élèves ; DEMO-1 a un livre emprunté (et son historique)
--    et deux inscriptions
INSERT INTO `uv` (`code`, `nbh`, `coord`) VALUES ('DEMO-UV1', 30, 'Démo'), ('DEMO-UV2', 20, 'Démo');
INSERT INTO `chambre` (`no`, `prix`, `capacite`) VALUES (9999, 420, 2);
INSERT INTO `eleve` (`num`, `no`, `nom`, `age`, `adresse`) VALUES
  ('DEMO-1', 9999, 'Élève Démo', 20, 'Paris'),
  ('DEMO-COLOC', 9999, 'Colocataire Démo', 21, 'Lyon');
INSERT INTO `livre` (`cote`, `num`, `titre`, `datepret`) VALUES ('DEMO-LIVRE', 'DEMO-1', 'Livre de démo', NOW());
INSERT INTO `emprunt` (`cote`, `num`, `date_emprunt`) VALUES ('DEMO-LIVRE', 'DEMO-1', NOW());
INSERT INTO `inscrit` (`code`, `num`, `note`) VALUES ('DEMO-UV1', 'DEMO-1', 14), ('DEMO-UV2', 'DEMO-1', NULL);

SELECT '1. Avant' AS etape,
  (SELECT GROUP_CONCAT(`num` ORDER BY `num`) FROM `eleve` WHERE `no` = 9999) AS occupants_chambre_9999,
  (SELECT CONCAT(IFNULL(`num`, 'NULL'), ' / ', IFNULL(`datepret`, 'NULL')) FROM `livre` WHERE `cote` = 'DEMO-LIVRE') AS livre_emprunteur_date,
  (SELECT GROUP_CONCAT(CONCAT(IFNULL(`num`, 'NULL'), IF(`date_retour` IS NULL, ' en cours', ' rendu'))) FROM `emprunt` WHERE `cote` = 'DEMO-LIVRE') AS historique,
  (SELECT GROUP_CONCAT(CONCAT(`code`, '=', `num`)) FROM `inscrit` WHERE `code` LIKE 'DEMO-%') AS inscriptions;

-- 1. ON UPDATE CASCADE : on change SEULEMENT le numéro dans la table eleve
UPDATE `eleve` SET `num` = 'DEMO-2' WHERE `num` = 'DEMO-1';

SELECT '2. Après UPDATE eleve (DEMO-1 -> DEMO-2)' AS etape,
  (SELECT GROUP_CONCAT(`num` ORDER BY `num`) FROM `eleve` WHERE `no` = 9999) AS occupants_chambre_9999,
  (SELECT CONCAT(IFNULL(`num`, 'NULL'), ' / ', IFNULL(`datepret`, 'NULL')) FROM `livre` WHERE `cote` = 'DEMO-LIVRE') AS livre_emprunteur_date,
  (SELECT GROUP_CONCAT(CONCAT(IFNULL(`num`, 'NULL'), IF(`date_retour` IS NULL, ' en cours', ' rendu'))) FROM `emprunt` WHERE `cote` = 'DEMO-LIVRE') AS historique,
  (SELECT GROUP_CONCAT(CONCAT(`code`, '=', `num`)) FROM `inscrit` WHERE `code` LIKE 'DEMO-%') AS inscriptions;

-- 2. ON DELETE CASCADE / SET NULL + déclencheurs : on supprime SEULEMENT la ligne de la table eleve
DELETE FROM `eleve` WHERE `num` = 'DEMO-2';

SELECT '3. Après DELETE eleve DEMO-2' AS etape,
  (SELECT GROUP_CONCAT(`num` ORDER BY `num`) FROM `eleve` WHERE `no` = 9999) AS occupants_chambre_9999,
  (SELECT CONCAT(IFNULL(`num`, 'NULL'), ' / ', IFNULL(`datepret`, 'NULL')) FROM `livre` WHERE `cote` = 'DEMO-LIVRE') AS livre_emprunteur_date,
  (SELECT GROUP_CONCAT(CONCAT(IFNULL(`num`, 'NULL (élève supprimé)'), IF(`date_retour` IS NULL, ' en cours', ' rendu'))) FROM `emprunt` WHERE `cote` = 'DEMO-LIVRE') AS historique,
  (SELECT COUNT(*) FROM `inscrit` WHERE `code` LIKE 'DEMO-%') AS inscriptions_restantes;

-- 3. ON DELETE SET NULL sur eleve.no : on supprime SEULEMENT la chambre ; son occupant restant n'a plus de chambre
DELETE FROM `chambre` WHERE `no` = 9999;

SELECT '4. Après DELETE chambre 9999' AS etape,
  (SELECT IFNULL(`no`, 'NULL (sans chambre)') FROM `eleve` WHERE `num` = 'DEMO-COLOC') AS chambre_du_colocataire;

-- 4. ON DELETE CASCADE sur les UV : on réinscrit un élève puis on supprime l'UV
INSERT INTO `inscrit` (`code`, `num`, `note`) VALUES ('DEMO-UV1', 'DEMO-COLOC', 12);
DELETE FROM `uv` WHERE `code` = 'DEMO-UV1';

SELECT '5. Après DELETE uv DEMO-UV1' AS etape,
  (SELECT COUNT(*) FROM `inscrit` WHERE `code` = 'DEMO-UV1') AS inscriptions_a_DEMO_UV1;

-- 5. Intégrité référentielle : une inscription vers un élève inexistant est REFUSÉE par MySQL
--    (décommenter pour voir l'erreur 1452 « Cannot add or update a child row: a foreign key constraint fails ») :
-- INSERT INTO `inscrit` (`code`, `num`, `note`) VALUES ('DEMO-UV2', 'ELEVE-INEXISTANT', 10);

ROLLBACK;
SELECT 'Fin : ROLLBACK, la base est revenue à son état initial' AS etape,
  (SELECT COUNT(*) FROM `eleve` WHERE `num` LIKE 'DEMO-%') AS eleves_demo_restants;
