-- Base de données du projet EcoleJEE : ecole3 (export phpMyAdmin de Sofiane, MySQL 8)
-- Utilisation :  mysql -u root -p < data/ecole3.sql   (ou phpMyAdmin > Importer)
-- Attention : ce script SUPPRIME puis recrée les 6 tables de la base ecole3.
-- Base déjà existante (avec des données) : exécuter plutôt data/cascade.sql puis data/evolutions.sql
-- (règles de cascade, historique des emprunts) : les données sont conservées.

SET NAMES utf8mb4;
CREATE DATABASE IF NOT EXISTS `ecole3` DEFAULT CHARACTER SET utf8mb3;
USE `ecole3`;

-- chambre et eleve se référencent mutuellement (clés étrangères) : on coupe la vérification pour les supprimer
SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS `emprunt`;
DROP TABLE IF EXISTS `inscrit`;
DROP TABLE IF EXISTS `livre`;
DROP TABLE IF EXISTS `chambre`;
DROP TABLE IF EXISTS `eleve`;
DROP TABLE IF EXISTS `uv`;
SET FOREIGN_KEY_CHECKS = 1;

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Base de données : `ecole3`
--

-- --------------------------------------------------------

--
-- Structure de la table `chambre`
--

CREATE TABLE `chambre` (
  `no` int NOT NULL COMMENT 'Numéro identifiant de la chambre de l''élève',
  `num` varchar(100) DEFAULT NULL COMMENT 'Numéro identifiant de l''élève',
  `prix` float NOT NULL COMMENT 'Prix de location de la chambre'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3 COMMENT='Table des chambres éventuellement associées aux élèves.';

--
-- Déchargement des données de la table `chambre`
--

INSERT INTO `chambre` (`no`, `num`, `prix`) VALUES
(1, NULL, 350.25),
(2, NULL, 400.55),
(3, NULL, 350.25),
(4, NULL, 400.55),
(5, NULL, 250.45),
(6, NULL, 150.75),
(7, NULL, 200.25);

-- --------------------------------------------------------

--
-- Structure de la table `eleve`
--

CREATE TABLE `eleve` (
  `num` varchar(100) NOT NULL COMMENT 'Numéro identifiant l''elève',
  `no` int DEFAULT NULL COMMENT 'Numéro de la chambre de l''élève',
  `nom` varchar(50) DEFAULT NULL COMMENT 'Nom de l''élève',
  `age` tinyint DEFAULT NULL COMMENT 'Age de l''élève',
  `adresse` varchar(200) DEFAULT NULL COMMENT 'Adresse de l''élève'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3 COMMENT='Table contenant l''ensemble des élèves';

--
-- Déchargement des données de la table `eleve`
--

INSERT INTO `eleve` (`num`, `no`, `nom`, `age`, `adresse`) VALUES
('AGUE001', NULL, 'AGUE MAX', 40, '18 Rue Labat 75018 Paris'),
('KAMTO005', NULL, 'KAMTO Diogène', 50, '54 Rue des Ebisoires 78300 Poissy'),
('LAURENCY004', NULL, 'LAURENCY Patrick', 52, '79 Rue des Poules 75015 Paris'),
('TABIS003', NULL, 'Ghislaine TABIS', 30, '12 Rue du louvre 75013 Paris'),
('TAHAE002', NULL, 'TAHA RIDENE', 30, '12 Rue des Chantiers 78000 Versailles');

-- --------------------------------------------------------

--
-- Structure de la table `inscrit`
--

CREATE TABLE `inscrit` (
  `code` varchar(100) NOT NULL COMMENT 'Id Code de l''uv',
  `num` varchar(100) NOT NULL COMMENT 'Numéro identifiant de l''élève',
  `note` float DEFAULT NULL COMMENT 'Note accordée à un élève sur une matière ou UV'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3 COMMENT='Table recapitulant les élèves inscrit aux différents UV';

-- --------------------------------------------------------

--
-- Structure de la table `livre`
--

CREATE TABLE `livre` (
  `cote` varchar(100) NOT NULL COMMENT 'Numéro identifiant du livre',
  `num` varchar(100) DEFAULT NULL COMMENT 'Numéro identifiant de l''élève qui a emprunté le livre',
  `titre` varchar(100) NOT NULL COMMENT 'Titre du livre',
  `datepret` datetime DEFAULT NULL COMMENT 'Date et heure du pret du livre par l''élève'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3 COMMENT='Table contenant les livres éventuellement associés aux élèves.';

--
-- Déchargement des données de la table `livre`
--

INSERT INTO `livre` (`cote`, `num`, `titre`, `datepret`) VALUES
('ISBN10000', NULL, 'Un vase d\'honneur', NULL),
('ISBN10001', NULL, 'Seul au monde', NULL),
('ISBN10002', NULL, 'Meutre à la maison blanche', NULL),
('ISBN10003', NULL, 'Double Impact', NULL);

-- --------------------------------------------------------

--
-- Structure de la table `emprunt` : historique des emprunts de livres
-- (livre.num / livre.datepret ne gardent que l'emprunt en cours ; ici, chaque prêt et son retour).
-- date_retour NULL = emprunt en cours. Élève supprimé : num passe à NULL, la ligne reste dans l'historique du livre.
--

CREATE TABLE `emprunt` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT 'Identifiant de l''emprunt',
  `cote` varchar(100) NOT NULL COMMENT 'Livre emprunté',
  `num` varchar(100) DEFAULT NULL COMMENT 'Élève emprunteur (NULL si l''élève a été supprimé)',
  `date_emprunt` datetime NOT NULL COMMENT 'Date et heure du prêt',
  `date_retour` datetime DEFAULT NULL COMMENT 'Date et heure du retour (NULL = en cours)',
  PRIMARY KEY (`id`),
  KEY `emprunt_cote` (`cote`, `date_retour`),
  KEY `emprunt_num` (`num`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3 COMMENT='Historique des emprunts de livres';

-- --------------------------------------------------------

--
-- Structure de la table `uv`
--

CREATE TABLE `uv` (
  `code` varchar(100) NOT NULL COMMENT 'Id Code de l''uv',
  `nbh` tinyint NOT NULL COMMENT 'Nombre d''heure de cour',
  `coord` varchar(255) DEFAULT NULL COMMENT 'COORD',
  `intitule` varchar(150) DEFAULT NULL COMMENT 'Intitulé (nom complet) de l''UV',
  `credits` tinyint UNSIGNED DEFAULT NULL COMMENT 'Crédits ECTS obtenus en validant l''UV',
  `capacite` smallint UNSIGNED DEFAULT NULL COMMENT 'Nombre maximum d''inscrits (NULL = pas de limite)'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3 COMMENT='Table des unités de valeurs ou d''enseignement';

--
-- Déchargement des données de la table `uv`
--

INSERT INTO `uv` (`code`, `nbh`, `coord`, `intitule`, `credits`, `capacite`) VALUES
('JAVA_Grp1', 30, 'Mr RIDENE', 'Programmation Java et JEE', 6, 30),
('maths_info_Grp1', 26, 'Mme ASSELAH', 'Mathématiques pour l''informatique', 5, 25),
('Web_Service_Grp1', 10, 'Mr PLASSE', 'Services web REST et SOAP', 3, 15);

--
-- Index pour les tables déchargées
--

--
-- Index pour la table `chambre`
--
ALTER TABLE `chambre`
  ADD PRIMARY KEY (`no`),
  ADD KEY `Chambre_index_Eleve` (`num`);

--
-- Index pour la table `eleve`
--
ALTER TABLE `eleve`
  ADD PRIMARY KEY (`num`),
  ADD KEY `Eleve_index_Chambre` (`no`);

--
-- Index pour la table `inscrit`
--
ALTER TABLE `inscrit`
  ADD PRIMARY KEY (`code`,`num`),
  ADD KEY `inscrit_index_Eleve` (`num`),
  ADD KEY `inscrit_index_Uv` (`code`);

--
-- Index pour la table `livre`
--
ALTER TABLE `livre`
  ADD PRIMARY KEY (`cote`),
  ADD KEY `Livre_index_Eleve` (`num`);

--
-- Index pour la table `uv`
--
ALTER TABLE `uv`
  ADD PRIMARY KEY (`code`);

--
-- Contraintes pour les tables déchargées
-- (règles de cascade : voir data/cascade.sql pour le détail et pour une base déjà existante)
--

--
-- Contraintes pour la table `chambre`
--
ALTER TABLE `chambre`
  ADD CONSTRAINT `chambre_fk1` FOREIGN KEY (`num`) REFERENCES `eleve` (`num`) ON DELETE SET NULL ON UPDATE CASCADE;

--
-- Contraintes pour la table `eleve`
--
ALTER TABLE `eleve`
  ADD CONSTRAINT `Eleve_fk1` FOREIGN KEY (`no`) REFERENCES `chambre` (`no`) ON DELETE SET NULL ON UPDATE CASCADE;

--
-- Contraintes pour la table `inscrit`
--
ALTER TABLE `inscrit`
  ADD CONSTRAINT `inscrit_fk1` FOREIGN KEY (`num`) REFERENCES `eleve` (`num`) ON DELETE CASCADE ON UPDATE CASCADE,
  ADD CONSTRAINT `inscrit_fk2` FOREIGN KEY (`code`) REFERENCES `uv` (`code`) ON DELETE CASCADE ON UPDATE CASCADE;

--
-- Contraintes pour la table `livre`
--
ALTER TABLE `livre`
  ADD CONSTRAINT `livre_fk1` FOREIGN KEY (`num`) REFERENCES `eleve` (`num`) ON DELETE SET NULL ON UPDATE CASCADE;

--
-- Contraintes pour la table `emprunt`
-- (livre supprimé : son historique aussi ; élève supprimé : l'emprunt reste, sans élève)
--
ALTER TABLE `emprunt`
  ADD CONSTRAINT `emprunt_fk1` FOREIGN KEY (`cote`) REFERENCES `livre` (`cote`) ON DELETE CASCADE ON UPDATE CASCADE,
  ADD CONSTRAINT `emprunt_fk2` FOREIGN KEY (`num`) REFERENCES `eleve` (`num`) ON DELETE SET NULL ON UPDATE CASCADE;
COMMIT;

--
-- Déclencheur : un livre rendu ne garde pas de date de prêt.
-- À la suppression d'un élève, ses livres sont rendus (num ET datepret à NULL). Une clé étrangère ne peut mettre
-- à NULL que sa propre colonne (num) : la date est donc remise à NULL par ce déclencheur.
--
DROP TRIGGER IF EXISTS `eleve_avant_suppression`;
CREATE TRIGGER `eleve_avant_suppression` BEFORE DELETE ON `eleve` FOR EACH ROW
  UPDATE `livre` SET `num` = NULL, `datepret` = NULL WHERE `num` = OLD.`num`;

-- et ses emprunts en cours sont clôturés dans l'historique (date de retour = maintenant)
DROP TRIGGER IF EXISTS `eleve_avant_suppression_emprunts`;
CREATE TRIGGER `eleve_avant_suppression_emprunts` BEFORE DELETE ON `eleve` FOR EACH ROW
  UPDATE `emprunt` SET `date_retour` = NOW() WHERE `num` = OLD.`num` AND `date_retour` IS NULL;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
