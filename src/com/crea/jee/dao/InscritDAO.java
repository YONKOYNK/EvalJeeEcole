package com.crea.jee.dao;
import com.crea.jee.models.Inscrit;
import com.crea.jee.utils.DBAction;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO (Data Access Object) de la table "inscrit".
 * Gère les inscriptions des élèves aux UV et leurs notes.
 */
public class InscritDAO {
    // Connexion récupérée depuis DBAction (DBAction.DBConnexion() doit avoir été appelée avant)
    private Connection conn;
    public InscritDAO() { this.conn = DBAction.getCon(); }

    /**
     * Inscrit un élève à une UV.
     * @param i l'inscription à insérer (la note peut être null si l'élève n'est pas encore noté)
     */
    public void addInscription(Inscrit i) {
        try (PreparedStatement ps = conn.prepareStatement("INSERT INTO inscrit (code, num, note) VALUES (?, ?, ?)")) {
            ps.setString(1, i.getCode());
            ps.setString(2, i.getNum());
            // setFloat n'accepte pas null : on utilise setNull si l'élève n'a pas encore de note
            if (i.getNote() != null) ps.setFloat(3, i.getNote()); else ps.setNull(3, Types.FLOAT);
            ps.executeUpdate();
        } catch (SQLException ex) { throw new DAOException(ex); }
    }

    /**
     * Supprime l'inscription d'un élève à une UV.
     * @param num numéro de l'élève
     * @param code code de l'UV
     */
    public void deleteInscription(String num, String code) {
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM inscrit WHERE num = ? AND code = ?")) {
            ps.setString(1, num); ps.setString(2, code); ps.executeUpdate();
        } catch (SQLException ex) { throw new DAOException(ex); }
    }

    /** @return la liste de toutes les inscriptions */
    public List<Inscrit> getAllInscriptions() {
        List<Inscrit> list = new ArrayList<>();
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery("SELECT * FROM inscrit")) {
            while (rs.next()) {
                // getFloat renvoie 0 si la note est NULL : wasNull() permet de garder null
                Float note = rs.getFloat("note");
                if (rs.wasNull()) note = null;
                list.add(new Inscrit(rs.getString("code"), rs.getString("num"), note));
            }
        } catch (SQLException ex) { throw new DAOException(ex); }
        return list;
    }

    /**
     * Modifie la note d'un élève dans une UV.
     * @param num numéro de l'élève
     * @param code code de l'UV
     * @param note nouvelle note
     */
    public void updateNote(String num, String code, float note) {
        try (PreparedStatement ps = conn.prepareStatement("UPDATE inscrit SET note = ? WHERE num = ? AND code = ?")) {
            ps.setFloat(1, note); ps.setString(2, num); ps.setString(3, code); ps.executeUpdate();
        } catch (SQLException ex) { throw new DAOException(ex); }
    }

    // --- Méthodes ajoutées pour la version web ---

    /**
     * Recherche une inscription précise (un élève dans une UV).
     * @param num numéro de l'élève
     * @param code code de l'UV
     * @return l'inscription, ou null si elle n'existe pas
     */
    public Inscrit getInscription(String num, String code) {
        try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM inscrit WHERE num = ? AND code = ?")) {
            ps.setString(1, num); ps.setString(2, code);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return extractInscrit(rs);
        } catch (SQLException ex) { throw new DAOException(ex); }
        return null;
    }

    /**
     * Liste les inscriptions d'un élève.
     * @param num numéro de l'élève
     * @return ses inscriptions (liste vide s'il n'en a pas)
     */
    public List<Inscrit> getInscriptionsByEleve(String num) {
        List<Inscrit> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM inscrit WHERE num = ?")) {
            ps.setString(1, num);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(extractInscrit(rs));
        } catch (SQLException ex) { throw new DAOException(ex); }
        return list;
    }

    /**
     * Liste les inscriptions d'une UV.
     * @param code code de l'UV
     * @return les inscriptions de cette UV (liste vide s'il n'y en a pas)
     */
    public List<Inscrit> getInscriptionsByUv(String code) {
        List<Inscrit> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM inscrit WHERE code = ?")) {
            ps.setString(1, code);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(extractInscrit(rs));
        } catch (SQLException ex) { throw new DAOException(ex); }
        return list;
    }

    // getFloat renvoie 0 si la note est NULL : wasNull() permet de garder null
    private Inscrit extractInscrit(ResultSet rs) throws SQLException {
        Float note = rs.getFloat("note");
        if (rs.wasNull()) note = null;
        return new Inscrit(rs.getString("code"), rs.getString("num"), note);
    }
}
