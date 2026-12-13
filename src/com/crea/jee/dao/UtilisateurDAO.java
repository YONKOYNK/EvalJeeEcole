package com.crea.jee.dao;
import com.crea.jee.models.Utilisateur;
import com.crea.jee.utils.DBAction;
import java.sql.*;

/**
 * DAO (Data Access Object) de la table "utilisateur" : comptes de connexion.
 */
public class UtilisateurDAO {
    // Connexion récupérée depuis DBAction (DBAction.DBConnexion() doit avoir été appelée avant)
    private Connection conn;
    public UtilisateurDAO() { this.conn = DBAction.getCon(); }

    /**
     * Recherche un compte par son identifiant.
     * @param login identifiant de connexion
     * @return le compte (avec l'empreinte du mot de passe), ou null s'il n'existe pas
     */
    public Utilisateur getUtilisateurByLogin(String login) {
        try (PreparedStatement ps = conn.prepareStatement("SELECT login, motdepasse, role FROM utilisateur WHERE login = ?")) {
            ps.setString(1, login);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Utilisateur(rs.getString("login"), rs.getString("motdepasse"),
                            Utilisateur.Role.valueOf(rs.getString("role")));
                }
            }
        } catch (SQLException ex) { ex.printStackTrace(); }
        return null;
    }
}
