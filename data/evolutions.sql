-- Évolutions du schéma de la base ecole3, pour une base DÉJÀ EXISTANTE (les données sont conservées) :
--   mysql -u root -p ecole3 < data/cascade.sql
--   mysql -u root -p ecole3 < data/evolutions.sql      (ou phpMyAdmin > base ecole3 > Importer)
-- Une nouvelle installation (data/ecole3.sql, Docker) contient déjà tout cela.
-- Le script peut être relancé sans risque : chaque modification n'est faite que si elle manque.
--
-- 1. Table emprunt : historique des emprunts de livres (prêt, retour), avec ses clés étrangères
--    et le déclencheur qui clôture les emprunts en cours d'un élève supprimé.
-- 2. Table uv : colonnes intitule, credits (ECTS) et capacite (places ; NULL = pas de limite).
-- 3. Chambres à plusieurs places : colonne chambre.capacite ; l'occupant n'est plus stocké dans la chambre
--    (chambre.num est supprimée) mais seulement dans l'élève (eleve.no), ce qui permet plusieurs occupants.
--    À exécuter APRÈS data/cascade.sql.

SET NAMES utf8mb4;
USE `ecole3`;

-- ---------------------------------------------------------------------------------------------
-- 1. Historique des emprunts
-- ---------------------------------------------------------------------------------------------

-- Les colonnes d'une clé étrangère doivent avoir le même jeu de caractères et la même collation que
-- celles qu'elles référencent : on reprend le type exact de livre.cote et de eleve.num.
SELECT CONCAT(COLUMN_TYPE, ' CHARACTER SET ', CHARACTER_SET_NAME, ' COLLATE ', COLLATION_NAME) INTO @type_cote
  FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'livre' AND COLUMN_NAME = 'cote';
SELECT CONCAT(COLUMN_TYPE, ' CHARACTER SET ', CHARACTER_SET_NAME, ' COLLATE ', COLLATION_NAME) INTO @type_num
  FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'eleve' AND COLUMN_NAME = 'num';

SET @sql = CONCAT('CREATE TABLE IF NOT EXISTS `emprunt` (',
  '`id` int NOT NULL AUTO_INCREMENT COMMENT ''Identifiant de l''''emprunt'',',
  '`cote` ', @type_cote, ' NOT NULL COMMENT ''Livre emprunté'',',
  '`num` ', @type_num, ' DEFAULT NULL COMMENT ''Élève emprunteur (NULL si l''''élève a été supprimé)'',',
  '`date_emprunt` datetime NOT NULL COMMENT ''Date et heure du prêt'',',
  '`date_retour` datetime DEFAULT NULL COMMENT ''Date et heure du retour (NULL = en cours)'',',
  'PRIMARY KEY (`id`), KEY `emprunt_cote` (`cote`, `date_retour`), KEY `emprunt_num` (`num`),',
  'CONSTRAINT `emprunt_fk1` FOREIGN KEY (`cote`) REFERENCES `livre` (`cote`) ON DELETE CASCADE ON UPDATE CASCADE,',
  'CONSTRAINT `emprunt_fk2` FOREIGN KEY (`num`) REFERENCES `eleve` (`num`) ON DELETE SET NULL ON UPDATE CASCADE',
  ') ENGINE=InnoDB COMMENT=''Historique des emprunts de livres''');
PREPARE requete FROM @sql; EXECUTE requete; DEALLOCATE PREPARE requete;

-- Les livres déjà empruntés deviennent des emprunts en cours (une seule fois : seulement s'il n'y en a pas déjà un)
INSERT INTO `emprunt` (`cote`, `num`, `date_emprunt`)
  SELECT l.`cote`, l.`num`, COALESCE(l.`datepret`, NOW()) FROM `livre` l
  WHERE l.`num` IS NOT NULL AND l.`num` IN (SELECT `num` FROM `eleve`)
    AND NOT EXISTS (SELECT 1 FROM `emprunt` e WHERE e.`cote` = l.`cote` AND e.`date_retour` IS NULL);

-- Élève supprimé : ses emprunts en cours sont clôturés (date de retour = maintenant)
DROP TRIGGER IF EXISTS `eleve_avant_suppression_emprunts`;
CREATE TRIGGER `eleve_avant_suppression_emprunts` BEFORE DELETE ON `eleve` FOR EACH ROW
  UPDATE `emprunt` SET `date_retour` = NOW() WHERE `num` = OLD.`num` AND `date_retour` IS NULL;

-- ---------------------------------------------------------------------------------------------
-- 2. UV : intitulé, crédits et capacité
-- ---------------------------------------------------------------------------------------------
-- (MySQL n'a pas de « ADD COLUMN IF NOT EXISTS » : la requête n'est construite que si la colonne manque)

SET @sql = IF((SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE()
  AND TABLE_NAME = 'uv' AND COLUMN_NAME = 'intitule') = 0,
  'ALTER TABLE `uv` ADD COLUMN `intitule` varchar(150) DEFAULT NULL COMMENT ''Intitulé (nom complet) de l''''UV''', 'DO 0');
PREPARE requete FROM @sql; EXECUTE requete; DEALLOCATE PREPARE requete;

SET @sql = IF((SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE()
  AND TABLE_NAME = 'uv' AND COLUMN_NAME = 'credits') = 0,
  'ALTER TABLE `uv` ADD COLUMN `credits` tinyint UNSIGNED DEFAULT NULL COMMENT ''Crédits ECTS obtenus en validant l''''UV''', 'DO 0');
PREPARE requete FROM @sql; EXECUTE requete; DEALLOCATE PREPARE requete;

SET @sql = IF((SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE()
  AND TABLE_NAME = 'uv' AND COLUMN_NAME = 'capacite') = 0,
  'ALTER TABLE `uv` ADD COLUMN `capacite` smallint UNSIGNED DEFAULT NULL COMMENT ''Nombre maximum d''''inscrits (NULL = pas de limite)''', 'DO 0');
PREPARE requete FROM @sql; EXECUTE requete; DEALLOCATE PREPARE requete;

-- Intitulés des UV de démonstration, seulement s'ils ne sont pas déjà renseignés (capacité laissée vide : pas de limite)
UPDATE `uv` SET `intitule` = 'Programmation Java et JEE', `credits` = 6 WHERE `code` = 'JAVA_Grp1' AND `intitule` IS NULL;
UPDATE `uv` SET `intitule` = 'Mathématiques pour l''informatique', `credits` = 5 WHERE `code` = 'maths_info_Grp1' AND `intitule` IS NULL;
UPDATE `uv` SET `intitule` = 'Services web REST et SOAP', `credits` = 3 WHERE `code` = 'Web_Service_Grp1' AND `intitule` IS NULL;

-- ---------------------------------------------------------------------------------------------
-- 3. Chambres : capacité et plusieurs occupants
-- ---------------------------------------------------------------------------------------------

SET @sql = IF((SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE()
  AND TABLE_NAME = 'chambre' AND COLUMN_NAME = 'capacite') = 0,
  'ALTER TABLE `chambre` ADD COLUMN `capacite` tinyint UNSIGNED NOT NULL DEFAULT 1 COMMENT ''Nombre de places (occupants maximum)''',
  'DO 0');
PREPARE requete FROM @sql; EXECUTE requete; DEALLOCATE PREPARE requete;

-- Ancien modèle (un occupant dans chambre.num) : l'occupant est recopié dans eleve.no, puis la colonne est supprimée
SET @chambre_num = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE()
  AND TABLE_NAME = 'chambre' AND COLUMN_NAME = 'num');

SET @sql = IF(@chambre_num > 0,
  'UPDATE `eleve` e JOIN `chambre` c ON c.`num` = e.`num` SET e.`no` = c.`no` WHERE e.`no` IS NULL', 'DO 0');
PREPARE requete FROM @sql; EXECUTE requete; DEALLOCATE PREPARE requete;

SET @sql = IF((SELECT COUNT(*) FROM information_schema.TABLE_CONSTRAINTS WHERE CONSTRAINT_SCHEMA = DATABASE()
  AND TABLE_NAME = 'chambre' AND CONSTRAINT_NAME = 'chambre_fk1' AND CONSTRAINT_TYPE = 'FOREIGN KEY') > 0,
  'ALTER TABLE `chambre` DROP FOREIGN KEY `chambre_fk1`', 'DO 0');
PREPARE requete FROM @sql; EXECUTE requete; DEALLOCATE PREPARE requete;

SET @sql = IF(@chambre_num > 0, 'ALTER TABLE `chambre` DROP COLUMN `num`', 'DO 0');
PREPARE requete FROM @sql; EXECUTE requete; DEALLOCATE PREPARE requete;

-- Une chambre ne peut pas avoir moins de places que d'occupants
UPDATE `chambre` c SET c.`capacite` = GREATEST(c.`capacite`, (SELECT COUNT(*) FROM `eleve` e WHERE e.`no` = c.`no`));
