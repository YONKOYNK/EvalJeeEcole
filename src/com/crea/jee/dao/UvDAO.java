package com.crea.jee.dao;
import com.crea.jee.models.Uv;
import com.crea.jee.utils.DBAction;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO (Data Access Object) de la table "uv".
 * Regroupe toutes les requêtes SQL concernant les UV.
 */
public class UvDAO {
    // Connexion récupérée depuis DBAction (DBAction.DBConnexion() doit avoir été appelée avant)
    private Connection conn;
    public UvDAO() { this.conn = DBAction.getCon(); }

    /**
     * Ajoute une nouvelle UV en base.
     * @param uv l'UV à insérer (coord peut être null)
     */
    public void addUv(Uv uv) {
        try (PreparedStatement ps = conn.prepareStatement("INSERT INTO uv (code, nbh, coord) VALUES (?, ?, ?)")) {
            ps.setString(1, uv.getCode());
            ps.setInt(2, uv.getNbh());
            ps.setString(3, uv.getCoord());
            ps.executeUpdate();
        } catch (SQLException ex) { throw new DAOException(ex); }
    }

    /**
     * Recherche une UV par son code.
     * @param code code de l'UV
     * @return l'UV trouvée, ou null si elle n'existe pas
     */
    public Uv getUvByCode(String code) {
        try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM uv WHERE code = ?")) {
            ps.setString(1, code);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return new Uv(rs.getString("code"), rs.getInt("nbh"), rs.getString("coord"));
        } catch (SQLException ex) { throw new DAOException(ex); }
        return null;
    }

    /**
     * Lit une UV en <b>verrouillant</b> sa ligne jusqu'à la fin de la transaction ({@code SELECT ... FOR UPDATE}) :
     * les inscriptions simultanées à cette UV sont traitées l'une après l'autre (contrôle de capacité fiable).
     * @param code code de l'UV
     * @return l'UV, ou null si elle n'existe pas
     */
    public Uv getUvByCodePourMiseAJour(String code) {
        try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM uv WHERE code = ? FOR UPDATE")) {
            ps.setString(1, code);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return new Uv(rs.getString("code"), rs.getInt("nbh"), rs.getString("coord"));
            }
        } catch (SQLException ex) { throw new DAOException(ex); }
        return null;
    }

    /**
     * Supprime une UV.
     * @param code code de l'UV à supprimer
     */
    public void deleteUv(String code) {
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM uv WHERE code = ?")) {
            ps.setString(1, code); ps.executeUpdate();
        } catch (SQLException ex) { throw new DAOException(ex); }
    }

    /**
     * Modifie le nombre d'heures d'une UV.
     * @param code code de l'UV
     * @param nbh nouveau nombre d'heures
     */
    public void updateNbh(String code, int nbh) {
        try (PreparedStatement ps = conn.prepareStatement("UPDATE uv SET nbh = ? WHERE code = ?")) {
            ps.setInt(1, nbh); ps.setString(2, code); ps.executeUpdate();
        } catch (SQLException ex) { throw new DAOException(ex); }
    }

    /**
     * Change le coordinateur d'une UV.
     * @param code code de l'UV
     * @param coord nouveau coordinateur
     */
    public void updateCoord(String code, String coord) {
        try (PreparedStatement ps = conn.prepareStatement("UPDATE uv SET coord = ? WHERE code = ?")) {
            ps.setString(1, coord); ps.setString(2, code); ps.executeUpdate();
        } catch (SQLException ex) { throw new DAOException(ex); }
    }

    /** @return la liste de toutes les UV */
    public List<Uv> getAllUv() {
        List<Uv> list = new ArrayList<>();
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery("SELECT * FROM uv")) {
            while (rs.next()) list.add(new Uv(rs.getString("code"), rs.getInt("nbh"), rs.getString("coord")));
        } catch (SQLException ex) { throw new DAOException(ex); }
        return list;
    }

    /**
     * @param nbh seuil d'heures
     * @return la liste des UV dont le nombre d'heures est strictement supérieur à nbh
     */
    public List<Uv> getUvByNbhSup(int nbh) {
        List<Uv> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM uv WHERE nbh > ?")) {
            ps.setInt(1, nbh);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(new Uv(rs.getString("code"), rs.getInt("nbh"), rs.getString("coord")));
        } catch (SQLException ex) { throw new DAOException(ex); }
        return list;
    }
}
