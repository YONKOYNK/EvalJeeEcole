package com.crea.jee.dao;
import com.crea.jee.models.Eleve;
import com.crea.jee.utils.DBAction;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO (Data Access Object) de la table "eleve".
 * Regroupe toutes les requêtes SQL concernant les élèves.
 */
public class EleveDAO {
    // Connexion récupérée depuis DBAction (DBAction.DBConnexion() doit avoir été appelée avant)
    private Connection conn;
    public EleveDAO() { this.conn = DBAction.getCon(); }

    /**
     * Ajoute un nouvel élève en base.
     * @param e l'élève à insérer (no et age peuvent être null)
     */
    public void addEleve(Eleve e) {
        try (PreparedStatement ps = conn.prepareStatement("INSERT INTO eleve (num, no, nom, age, adresse) VALUES (?, ?, ?, ?, ?)")) {
            ps.setString(1, e.getNum());
            // setInt n'accepte pas null : on utilise setNull pour les champs facultatifs
            if (e.getNo() != null) ps.setInt(2, e.getNo()); else ps.setNull(2, Types.INTEGER);
            ps.setString(3, e.getNom());
            if (e.getAge() != null) ps.setInt(4, e.getAge()); else ps.setNull(4, Types.INTEGER);
            ps.setString(5, e.getAdresse());
            ps.executeUpdate();
        } catch (SQLException ex) { throw new DAOException(ex); }
    }

    /**
     * Recherche un élève par son numéro.
     * @param num numéro de l'élève
     * @return l'élève trouvé, ou null s'il n'existe pas
     */
    public Eleve getEleveByNum(String num) {
        try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM eleve WHERE num = ?")) {
            ps.setString(1, num);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return extractEleve(rs);
        } catch (SQLException ex) { throw new DAOException(ex); }
        return null;
    }

    /** @return la liste de tous les élèves */
    public List<Eleve> getAllEleves() {
        List<Eleve> list = new ArrayList<>();
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery("SELECT * FROM eleve")) {
            while (rs.next()) list.add(extractEleve(rs));
        } catch (SQLException ex) { throw new DAOException(ex); }
        return list;
    }

    /**
     * Supprime un élève.
     * @param num numéro de l'élève à supprimer
     */
    public void deleteEleve(String num) {
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM eleve WHERE num = ?")) {
            ps.setString(1, num); ps.executeUpdate();
        } catch (SQLException ex) { throw new DAOException(ex); }
    }

    /**
     * Modifie l'adresse d'un élève.
     * @param num numéro de l'élève
     * @param nouvelleAdresse nouvelle adresse
     */
    public void updateAdresse(String num, String nouvelleAdresse) {
        try (PreparedStatement ps = conn.prepareStatement("UPDATE eleve SET adresse = ? WHERE num = ?")) {
            ps.setString(1, nouvelleAdresse); ps.setString(2, num); ps.executeUpdate();
        } catch (SQLException ex) { throw new DAOException(ex); }
    }

    /**
     * Change le numéro d'un élève.
     * @param oldNum ancien numéro
     * @param newNum nouveau numéro
     */
    public void updateNum(String oldNum, String newNum) {
        try (PreparedStatement ps = conn.prepareStatement("UPDATE eleve SET num = ? WHERE num = ?")) {
            ps.setString(1, newNum); ps.setString(2, oldNum); ps.executeUpdate();
        } catch (SQLException ex) { throw new DAOException(ex); }
    }

    /**
     * Construit un objet Eleve à partir de la ligne courante du ResultSet.
     * getInt renvoie 0 quand la colonne vaut NULL : wasNull() permet de
     * distinguer ce cas et de remettre la valeur à null.
     */
    private Eleve extractEleve(ResultSet rs) throws SQLException {
        Integer no = rs.getInt("no"); if (rs.wasNull()) no = null;
        Integer age = rs.getInt("age"); if (rs.wasNull()) age = null;
        return new Eleve(rs.getString("num"), no, rs.getString("nom"), age, rs.getString("adresse"));
    }

    // --- Méthodes ajoutées pour la version web ---

    /**
     * Recherche les élèves portant un nom donné.
     * @param nom nom recherché
     * @return la liste des élèves trouvés (vide s'il n'y en a pas)
     */
    public List<Eleve> getElevesByNom(String nom) {
        List<Eleve> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM eleve WHERE nom = ?")) {
            ps.setString(1, nom);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(extractEleve(rs));
        } catch (SQLException ex) { throw new DAOException(ex); }
        return list;
    }

    /**
     * Modifie le nom, l'âge et l'adresse d'un élève (le numéro ne change pas).
     * @param e l'élève avec ses nouvelles valeurs (num identifie la ligne à modifier)
     */
    public void updateEleve(Eleve e) {
        try (PreparedStatement ps = conn.prepareStatement("UPDATE eleve SET nom = ?, age = ?, adresse = ? WHERE num = ?")) {
            ps.setString(1, e.getNom());
            if (e.getAge() != null) ps.setInt(2, e.getAge()); else ps.setNull(2, Types.INTEGER);
            ps.setString(3, e.getAdresse());
            ps.setString(4, e.getNum());
            ps.executeUpdate();
        } catch (SQLException ex) { throw new DAOException(ex); }
    }

    /**
     * Enregistre le numéro de chambre d'un élève (null si l'élève n'a plus de chambre).
     * @param num numéro de l'élève
     * @param no numéro de la chambre, ou null
     */
    public void updateChambre(String num, Integer no) {
        try (PreparedStatement ps = conn.prepareStatement("UPDATE eleve SET no = ? WHERE num = ?")) {
            if (no != null) ps.setInt(1, no); else ps.setNull(1, Types.INTEGER);
            ps.setString(2, num);
            ps.executeUpdate();
        } catch (SQLException ex) { throw new DAOException(ex); }
    }
}
