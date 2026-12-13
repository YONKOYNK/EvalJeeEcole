-- Règles de mise à jour et de suppression en cascade de la base ecole3.
--
-- À exécuter sur une base ecole3 DÉJÀ EXISTANTE (les données sont conservées) :
--   mysql -u root -p ecole3 < data/cascade.sql      (ou phpMyAdmin > base ecole3 > Importer)
-- Une nouvelle installation (data/ecole3.sql, Docker) contient déjà ces règles.
-- Le script peut être relancé sans risque : chaque clé étrangère est supprimée (si elle existe) puis recréée.
--
-- ┌───────────────────────┬────────────────────┬─────────────────────┬──────────────────────────────────────────────┐
-- │ Clé étrangère         │ Vers               │ ON UPDATE           │ ON DELETE                                    │
-- ├───────────────────────┼────────────────────┼─────────────────────┼──────────────────────────────────────────────┤
-- │ inscrit.num           │ eleve.num          │ CASCADE             │ CASCADE  : élève supprimé → inscriptions     │
-- │ inscrit.code          │ uv.code            │ CASCADE             │ CASCADE  : UV supprimée → inscriptions       │
-- │ livre.num             │ eleve.num          │ CASCADE             │ SET NULL : élève supprimé → livre rendu      │
-- │ chambre.num (*)       │ eleve.num          │ CASCADE             │ SET NULL : élève supprimé → chambre libérée  │
-- │ eleve.no              │ chambre.no         │ CASCADE             │ SET NULL : chambre supprimée → sans chambre  │
-- └───────────────────────┴────────────────────┴─────────────────────┴──────────────────────────────────────────────┘
-- ON UPDATE CASCADE : changer le numéro d'un élève met à jour sa chambre, ses livres et ses inscriptions.
-- Une inscription n'a pas de sens sans élève ou sans UV : CASCADE. Un livre ou une chambre existent sans élève : SET NULL.
-- + déclencheur eleve_avant_suppression : un livre rendu perd aussi sa date de prêt.
-- (*) ancienne colonne « un seul occupant par chambre » : data/evolutions.sql la remplace par la capacité des chambres
--     (plusieurs occupants, c'est eleve.no qui compte). Une fois la colonne supprimée, ce script l'ignore.
-- Ordre conseillé sur une base existante : data/cascade.sql, puis data/evolutions.sql.

SET NAMES utf8mb4;
USE `ecole3`;

-- 1. Remise en cohérence des données existantes (sinon l'ajout des clés étrangères serait refusé)
UPDATE `livre` SET `datepret` = NULL WHERE `num` IS NULL;
UPDATE `livre` SET `num` = NULL, `datepret` = NULL WHERE `num` IS NOT NULL AND `num` NOT IN (SELECT `num` FROM `eleve`);
SET @chambre_num = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE()
  AND TABLE_NAME = 'chambre' AND COLUMN_NAME = 'num');
SET @sql = IF(@chambre_num > 0,
  'UPDATE `chambre` SET `num` = NULL WHERE `num` IS NOT NULL AND `num` NOT IN (SELECT `num` FROM `eleve`)', 'DO 0');
PREPARE requete FROM @sql; EXECUTE requete; DEALLOCATE PREPARE requete;
UPDATE `eleve` SET `no` = NULL WHERE `no` IS NOT NULL AND `no` NOT IN (SELECT `no` FROM `chambre`);
DELETE FROM `inscrit` WHERE `num` NOT IN (SELECT `num` FROM `eleve`) OR `code` NOT IN (SELECT `code` FROM `uv`);

-- 2. Suppression des anciennes clés étrangères, si elles existent
--    (MySQL n'a pas de « DROP FOREIGN KEY IF EXISTS » : la requête est construite seulement si la clé existe)
SET @sql = IF((SELECT COUNT(*) FROM information_schema.TABLE_CONSTRAINTS WHERE CONSTRAINT_SCHEMA = DATABASE()
  AND TABLE_NAME = 'inscrit' AND CONSTRAINT_NAME = 'inscrit_fk1' AND CONSTRAINT_TYPE = 'FOREIGN KEY') > 0,
  'ALTER TABLE `inscrit` DROP FOREIGN KEY `inscrit_fk1`', 'DO 0');
PREPARE requete FROM @sql; EXECUTE requete; DEALLOCATE PREPARE requete;

SET @sql = IF((SELECT COUNT(*) FROM information_schema.TABLE_CONSTRAINTS WHERE CONSTRAINT_SCHEMA = DATABASE()
  AND TABLE_NAME = 'inscrit' AND CONSTRAINT_NAME = 'inscrit_fk2' AND CONSTRAINT_TYPE = 'FOREIGN KEY') > 0,
  'ALTER TABLE `inscrit` DROP FOREIGN KEY `inscrit_fk2`', 'DO 0');
PREPARE requete FROM @sql; EXECUTE requete; DEALLOCATE PREPARE requete;

SET @sql = IF((SELECT COUNT(*) FROM information_schema.TABLE_CONSTRAINTS WHERE CONSTRAINT_SCHEMA = DATABASE()
  AND TABLE_NAME = 'livre' AND CONSTRAINT_NAME = 'livre_fk1' AND CONSTRAINT_TYPE = 'FOREIGN KEY') > 0,
  'ALTER TABLE `livre` DROP FOREIGN KEY `livre_fk1`', 'DO 0');
PREPARE requete FROM @sql; EXECUTE requete; DEALLOCATE PREPARE requete;

SET @sql = IF((SELECT COUNT(*) FROM information_schema.TABLE_CONSTRAINTS WHERE CONSTRAINT_SCHEMA = DATABASE()
  AND TABLE_NAME = 'chambre' AND CONSTRAINT_NAME = 'chambre_fk1' AND CONSTRAINT_TYPE = 'FOREIGN KEY') > 0,
  'ALTER TABLE `chambre` DROP FOREIGN KEY `chambre_fk1`', 'DO 0');
PREPARE requete FROM @sql; EXECUTE requete; DEALLOCATE PREPARE requete;

SET @sql = IF((SELECT COUNT(*) FROM information_schema.TABLE_CONSTRAINTS WHERE CONSTRAINT_SCHEMA = DATABASE()
  AND TABLE_NAME = 'eleve' AND CONSTRAINT_NAME = 'Eleve_fk1' AND CONSTRAINT_TYPE = 'FOREIGN KEY') > 0,
  'ALTER TABLE `eleve` DROP FOREIGN KEY `Eleve_fk1`', 'DO 0');
PREPARE requete FROM @sql; EXECUTE requete; DEALLOCATE PREPARE requete;

-- 3. Nouvelles clés étrangères avec leurs règles de cascade
ALTER TABLE `inscrit`
  ADD CONSTRAINT `inscrit_fk1` FOREIGN KEY (`num`) REFERENCES `eleve` (`num`) ON DELETE CASCADE ON UPDATE CASCADE,
  ADD CONSTRAINT `inscrit_fk2` FOREIGN KEY (`code`) REFERENCES `uv` (`code`) ON DELETE CASCADE ON UPDATE CASCADE;
ALTER TABLE `livre`
  ADD CONSTRAINT `livre_fk1` FOREIGN KEY (`num`) REFERENCES `eleve` (`num`) ON DELETE SET NULL ON UPDATE CASCADE;
SET @sql = IF(@chambre_num > 0,
  'ALTER TABLE `chambre` ADD CONSTRAINT `chambre_fk1` FOREIGN KEY (`num`) REFERENCES `eleve` (`num`) ON DELETE SET NULL ON UPDATE CASCADE',
  'DO 0');
PREPARE requete FROM @sql; EXECUTE requete; DEALLOCATE PREPARE requete;
ALTER TABLE `eleve`
  ADD CONSTRAINT `Eleve_fk1` FOREIGN KEY (`no`) REFERENCES `chambre` (`no`) ON DELETE SET NULL ON UPDATE CASCADE;

-- 4. Déclencheur : à la suppression d'un élève, ses livres sont rendus SANS date de prêt
--    (une clé étrangère ne peut mettre à NULL que sa propre colonne, num ; la date est remise à NULL ici)
DROP TRIGGER IF EXISTS `eleve_avant_suppression`;
CREATE TRIGGER `eleve_avant_suppression` BEFORE DELETE ON `eleve` FOR EACH ROW
  UPDATE `livre` SET `num` = NULL, `datepret` = NULL WHERE `num` = OLD.`num`;

-- Vérification : les règles en place
SELECT TABLE_NAME AS `table`, CONSTRAINT_NAME AS `cle`, REFERENCED_TABLE_NAME AS `vers`,
       UPDATE_RULE AS `on_update`, DELETE_RULE AS `on_delete`
FROM information_schema.REFERENTIAL_CONSTRAINTS WHERE CONSTRAINT_SCHEMA = DATABASE() ORDER BY TABLE_NAME;
