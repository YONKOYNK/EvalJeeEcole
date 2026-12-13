-- Démonstration des mises à jour et suppressions en cascade (pour la soutenance).
--   mysql -u root -p --table ecole3 < data/demo-cascade.sql     (ou phpMyAdmin > onglet SQL > coller le script)
--
-- Tout se passe dans une transaction annulée à la fin (ROLLBACK) : la base n'est PAS modifiée.
-- Les requêtes UPDATE et DELETE ne touchent QUE la table eleve : tout le reste est fait par MySQL.

SET NAMES utf8mb4;
USE `ecole3`;
START TRANSACTION;

-- 0. Jeu d'essai : un élève avec une chambre, un livre emprunté et deux inscriptions
INSERT INTO `uv` (`code`, `nbh`, `coord`) VALUES ('DEMO-UV1', 30, 'Démo'), ('DEMO-UV2', 20, 'Démo');
INSERT INTO `eleve` (`num`, `no`, `nom`, `age`, `adresse`) VALUES ('DEMO-1', NULL, 'Élève Démo', 20, 'Paris');
INSERT INTO `chambre` (`no`, `num`, `prix`) VALUES (9999, 'DEMO-1', 420);
UPDATE `eleve` SET `no` = 9999 WHERE `num` = 'DEMO-1';
INSERT INTO `livre` (`cote`, `num`, `titre`, `datepret`) VALUES ('DEMO-LIVRE', 'DEMO-1', 'Livre de démo', NOW());
INSERT INTO `inscrit` (`code`, `num`, `note`) VALUES ('DEMO-UV1', 'DEMO-1', 14), ('DEMO-UV2', 'DEMO-1', NULL);

SELECT '1. Avant' AS etape,
  (SELECT `num` FROM `chambre` WHERE `no` = 9999) AS occupant_chambre_9999,
  (SELECT CONCAT(IFNULL(`num`, 'NULL'), ' / ', IFNULL(`datepret`, 'NULL')) FROM `livre` WHERE `cote` = 'DEMO-LIVRE') AS livre_emprunteur_date,
  (SELECT GROUP_CONCAT(CONCAT(`code`, '=', `num`)) FROM `inscrit` WHERE `code` LIKE 'DEMO-%') AS inscriptions;

-- 1. ON UPDATE CASCADE : on change SEULEMENT le numéro dans la table eleve
UPDATE `eleve` SET `num` = 'DEMO-2' WHERE `num` = 'DEMO-1';

SELECT '2. Après UPDATE eleve (DEMO-1 -> DEMO-2)' AS etape,
  (SELECT `num` FROM `chambre` WHERE `no` = 9999) AS occupant_chambre_9999,
  (SELECT CONCAT(IFNULL(`num`, 'NULL'), ' / ', IFNULL(`datepret`, 'NULL')) FROM `livre` WHERE `cote` = 'DEMO-LIVRE') AS livre_emprunteur_date,
  (SELECT GROUP_CONCAT(CONCAT(`code`, '=', `num`)) FROM `inscrit` WHERE `code` LIKE 'DEMO-%') AS inscriptions;

-- 2. ON DELETE CASCADE / SET NULL + déclencheur : on supprime SEULEMENT la ligne de la table eleve
DELETE FROM `eleve` WHERE `num` = 'DEMO-2';

SELECT '3. Après DELETE eleve DEMO-2' AS etape,
  (SELECT IFNULL(`num`, 'NULL (libérée)') FROM `chambre` WHERE `no` = 9999) AS occupant_chambre_9999,
  (SELECT CONCAT(IFNULL(`num`, 'NULL'), ' / ', IFNULL(`datepret`, 'NULL')) FROM `livre` WHERE `cote` = 'DEMO-LIVRE') AS livre_emprunteur_date,
  (SELECT COUNT(*) FROM `inscrit` WHERE `code` LIKE 'DEMO-%') AS inscriptions_restantes;

-- 3. ON DELETE CASCADE sur les UV : on réinscrit un élève puis on supprime l'UV
INSERT INTO `eleve` (`num`, `nom`) VALUES ('DEMO-3', 'Autre élève');
INSERT INTO `inscrit` (`code`, `num`, `note`) VALUES ('DEMO-UV1', 'DEMO-3', 12);
DELETE FROM `uv` WHERE `code` = 'DEMO-UV1';

SELECT '4. Après DELETE uv DEMO-UV1' AS etape,
  (SELECT COUNT(*) FROM `inscrit` WHERE `code` = 'DEMO-UV1') AS inscriptions_a_DEMO_UV1;

-- 4. Intégrité référentielle : une inscription vers un élève inexistant est REFUSÉE par MySQL
--    (décommenter pour voir l'erreur 1452 « Cannot add or update a child row: a foreign key constraint fails ») :
-- INSERT INTO `inscrit` (`code`, `num`, `note`) VALUES ('DEMO-UV2', 'ELEVE-INEXISTANT', 10);

ROLLBACK;
SELECT 'Fin : ROLLBACK, la base est revenue à son état initial' AS etape,
  (SELECT COUNT(*) FROM `eleve` WHERE `num` LIKE 'DEMO-%') AS eleves_demo_restants;
