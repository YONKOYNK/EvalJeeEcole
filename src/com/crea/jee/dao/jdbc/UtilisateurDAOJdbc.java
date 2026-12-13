package com.crea.jee.dao.jdbc;

import com.crea.jee.dao.DAOException;
import com.crea.jee.dao.UtilisateurDAO;
import com.crea.jee.models.Utilisateur;
import com.crea.jee.utils.DBAction;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Implémentation JDBC de {@link UtilisateurDAO} ({@code PreparedStatement} sur la connexion de {@code DBAction}).
 * La documentation des méthodes est dans l'interface.
 */
public class UtilisateurDAOJdbc implements UtilisateurDAO {
    // Connexion récupérée depuis DBAction (DBAction.DBConnexion() doit avoir été appelée avant)
    private Connection conn;
    public UtilisateurDAOJdbc() { this.conn = DBAction.getCon(); }

    @Override
    public Utilisateur getUtilisateurByLogin(String login) {
        try (PreparedStatement ps = conn.prepareStatement("SELECT login, motdepasse, role FROM utilisateur WHERE login = ?")) {
            ps.setString(1, login);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return extraire(rs, true);
            }
        } catch (SQLException ex) { throw new DAOException(ex); }
        return null;
    }

    @Override
    public List<Utilisateur> getAllUtilisateurs() {
        List<Utilisateur> list = new ArrayList<>();
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT login, role FROM utilisateur ORDER BY role, login")) {
            while (rs.next()) list.add(extraire(rs, false));
        } catch (SQLException ex) { throw new DAOException(ex); }
        return list;
    }

    @Override
    public int countAdmins() {
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM utilisateur WHERE role = 'ADMIN'")) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException ex) { throw new DAOException(ex); }
        return 0;
    }

    @Override
    public void addUtilisateur(Utilisateur u) {
        try (PreparedStatement ps = conn.prepareStatement("INSERT INTO utilisateur (login, motdepasse, role) VALUES (?, ?, ?)")) {
            ps.setString(1, u.getLogin()); ps.setString(2, u.getMotDePasse()); ps.setString(3, u.getRole().name());
            ps.executeUpdate();
        } catch (SQLException ex) { throw new DAOException(ex); }
    }

    @Override
    public void updateRole(String login, Utilisateur.Role role) {
        try (PreparedStatement ps = conn.prepareStatement("UPDATE utilisateur SET role = ? WHERE login = ?")) {
            ps.setString(1, role.name()); ps.setString(2, login); ps.executeUpdate();
        } catch (SQLException ex) { throw new DAOException(ex); }
    }

    @Override
    public void updateMotDePasse(String login, String empreinte) {
        try (PreparedStatement ps = conn.prepareStatement("UPDATE utilisateur SET motdepasse = ? WHERE login = ?")) {
            ps.setString(1, empreinte); ps.setString(2, login); ps.executeUpdate();
        } catch (SQLException ex) { throw new DAOException(ex); }
    }

    @Override
    public void deleteUtilisateur(String login) {
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM utilisateur WHERE login = ?")) {
            ps.setString(1, login); ps.executeUpdate();
        } catch (SQLException ex) { throw new DAOException(ex); }
    }

    // construit un Utilisateur à partir de la ligne courante (avec ou sans l'empreinte du mot de passe)
    private Utilisateur extraire(ResultSet rs, boolean avecMotDePasse) throws SQLException {
        return new Utilisateur(rs.getString("login"), avecMotDePasse ? rs.getString("motdepasse") : null,
                Utilisateur.Role.valueOf(rs.getString("role")));
    }
}
