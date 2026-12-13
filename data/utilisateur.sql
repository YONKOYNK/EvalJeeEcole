-- Table des comptes de connexion de l'application EcoleJEE, pour une base ecole3 DÉJÀ EXISTANTE.
-- (Nouvelle installation : inutile, data/ecole3.sql crée déjà cette table et ces comptes.)
-- Ce script NE TOUCHE PAS aux autres tables : il peut être exécuté sur une base ecole3 déjà remplie.
-- Utilisation :  mysql -u root -p ecole3 < data/utilisateur.sql   (ou phpMyAdmin > Importer)
--
-- Comptes de démonstration (à changer avant une vraie mise en production) :
--   admin / admin123  -> rôle ADMIN
--   user  / user123   -> rôle UTILISATEUR
--
-- Les mots de passe ne sont jamais stockés en clair : la colonne contient une empreinte PBKDF2
-- au format  pbkdf2$<itérations>$<sel en Base64>$<empreinte en Base64>  (voir utils/MotDePasse.java).

SET NAMES utf8mb4;
USE `ecole3`;

CREATE TABLE IF NOT EXISTS `utilisateur` (
  `login` varchar(50) NOT NULL COMMENT 'Identifiant de connexion',
  `motdepasse` varchar(255) NOT NULL COMMENT 'Empreinte PBKDF2 du mot de passe (jamais le mot de passe en clair)',
  `role` enum('ADMIN','UTILISATEUR') NOT NULL DEFAULT 'UTILISATEUR' COMMENT 'Droits : ADMIN = gestion complète, UTILISATEUR = consultation',
  PRIMARY KEY (`login`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Comptes autorisés à se connecter à l''application';

INSERT IGNORE INTO `utilisateur` (`login`, `motdepasse`, `role`) VALUES
('admin', 'pbkdf2$120000$fi+x8lQIv1yHUiedRiVInw==$HHcN1kXJwXgQ8krWiF8CSTSGjNEOVb6Zyi9rkH7pZTE=', 'ADMIN'),
('user', 'pbkdf2$120000$wD8aVlOU/IunVlVO0zPb9Q==$Lflg/xWC014+x9q7DCXRRnsAcn3rNCWycuHRaJbrQuA=', 'UTILISATEUR');
