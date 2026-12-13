package com.crea.jee.dao;

import com.crea.jee.models.Utilisateur;
import java.util.List;

/**
 * DAO (Data Access Object) de la table "utilisateur" : comptes de connexion.
 * <p>
 * Interface : la couche métier ne dépend que de ce contrat. L'implémentation JDBC est
 * {@link com.crea.jee.dao.jdbc.UtilisateurDAOJdbc} ; on l'obtient par {@link DAOFactory#getUtilisateurDAO()}.
 * Toutes les méthodes lèvent une {@link DAOException} si la requête SQL échoue.
 */
public interface UtilisateurDAO {

    /**
     * Recherche un compte par son identifiant.
     * @param login identifiant de connexion
     * @return le compte (avec l'empreinte du mot de passe), ou null s'il n'existe pas
     */
    Utilisateur getUtilisateurByLogin(String login);

    /** @return tous les comptes, administrateurs d'abord (sans les empreintes de mot de passe) */
    List<Utilisateur> getAllUtilisateurs();

    /** @return le nombre de comptes administrateurs */
    int countAdmins();

    /**
     * Crée un compte.
     * @param u le compte ; son mot de passe doit déjà être haché (utils.MotDePasse)
     */
    void addUtilisateur(Utilisateur u);

    /**
     * Change le rôle d'un compte.
     * @param login identifiant du compte
     * @param role nouveau rôle
     */
    void updateRole(String login, Utilisateur.Role role);

    /**
     * Remplace le mot de passe d'un compte.
     * @param login identifiant du compte
     * @param empreinte nouveau mot de passe, déjà haché
     */
    void updateMotDePasse(String login, String empreinte);

    /**
     * Supprime un compte.
     * @param login identifiant du compte
     */
    void deleteUtilisateur(String login);
}
