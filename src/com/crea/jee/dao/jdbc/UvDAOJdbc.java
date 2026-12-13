package com.crea.jee.dao.jdbc;

import com.crea.jee.dao.DAOException;
import com.crea.jee.dao.UvDAO;
import com.crea.jee.models.Uv;
import com.crea.jee.utils.DBAction;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Implémentation JDBC de {@link UvDAO} ({@code PreparedStatement} sur la connexion de {@code DBAction}).
 * La documentation des méthodes est dans l'interface.
 */
public class UvDAOJdbc implements UvDAO {
    // requête commune : les colonnes de l'UV + le nombre d'élèves inscrits (sous-requête)
    private static final String SELECT = "SELECT uv.*, (SELECT COUNT(*) FROM inscrit i WHERE i.code = uv.code) AS nb_inscrits FROM uv";

    // Connexion récupérée depuis DBAction (DBAction.DBConnexion() doit avoir été appelée avant)
    private Connection conn;
    public UvDAOJdbc() { this.conn = DBAction.getCon(); }

    @Override
    public void addUv(Uv uv) {
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO uv (code, nbh, coord, intitule, credits, capacite) VALUES (?, ?, ?, ?, ?, ?)")) {
            ps.setString(1, uv.getCode());
            ps.setInt(2, uv.getNbh());
            ps.setString(3, uv.getCoord());
            ps.setString(4, uv.getIntitule());
            ps.setObject(5, uv.getCredits(), Types.INTEGER);
            ps.setObject(6, uv.getCapacite(), Types.INTEGER);
            ps.executeUpdate();
        } catch (SQLException ex) { throw new DAOException(ex); }
    }

    @Override
    public void updateUv(Uv uv) {
        try (PreparedStatement ps = conn.prepareStatement(
                "UPDATE uv SET nbh = ?, coord = ?, intitule = ?, credits = ?, capacite = ? WHERE code = ?")) {
            ps.setInt(1, uv.getNbh());
            ps.setString(2, uv.getCoord());
            ps.setString(3, uv.getIntitule());
            ps.setObject(4, uv.getCredits(), Types.INTEGER);
            ps.setObject(5, uv.getCapacite(), Types.INTEGER);
            ps.setString(6, uv.getCode());
            ps.executeUpdate();
        } catch (SQLException ex) { throw new DAOException(ex); }
    }

    @Override
    public int compterInscrits(String code) {
        try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM inscrit WHERE code = ? LOCK IN SHARE MODE")) {
            ps.setString(1, code);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException ex) { throw new DAOException(ex); }
    }

    @Override
    public Uv getUvByCode(String code) {
        List<Uv> uvs = lister(SELECT + " WHERE uv.code = ?", code);
        return uvs.isEmpty() ? null : uvs.get(0);
    }

    @Override
    public Uv getUvByCodePourMiseAJour(String code) {
        List<Uv> uvs = lister("SELECT uv.*, 0 AS nb_inscrits FROM uv WHERE code = ? FOR UPDATE", code);
        if (uvs.isEmpty()) return null;
        Uv uv = uvs.get(0);
        uv.setNbInscrits(compterInscrits(code));
        return uv;
    }

    @Override
    public void deleteUv(String code) {
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM uv WHERE code = ?")) {
            ps.setString(1, code); ps.executeUpdate();
        } catch (SQLException ex) { throw new DAOException(ex); }
    }

    @Override
    public void updateNbh(String code, int nbh) {
        try (PreparedStatement ps = conn.prepareStatement("UPDATE uv SET nbh = ? WHERE code = ?")) {
            ps.setInt(1, nbh); ps.setString(2, code); ps.executeUpdate();
        } catch (SQLException ex) { throw new DAOException(ex); }
    }

    @Override
    public void updateCoord(String code, String coord) {
        try (PreparedStatement ps = conn.prepareStatement("UPDATE uv SET coord = ? WHERE code = ?")) {
            ps.setString(1, coord); ps.setString(2, code); ps.executeUpdate();
        } catch (SQLException ex) { throw new DAOException(ex); }
    }

    @Override
    public List<Uv> getAllUv() {
        return lister(SELECT + " ORDER BY uv.code");
    }

    @Override
    public List<Uv> getUvByNbhSup(int nbh) {
        return lister(SELECT + " WHERE uv.nbh > ? ORDER BY uv.code", nbh);
    }

    // exécute une requête (paramètres dans l'ordre des ?) et construit la liste des UV trouvées
    private List<Uv> lister(String sql, Object... parametres) {
        List<Uv> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < parametres.length; i++) ps.setObject(i + 1, parametres[i]);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Uv uv = new Uv(rs.getString("code"), rs.getInt("nbh"), rs.getString("coord"), rs.getString("intitule"),
                            rs.getObject("credits", Integer.class), rs.getObject("capacite", Integer.class));
                    uv.setNbInscrits(rs.getInt("nb_inscrits"));
                    list.add(uv);
                }
            }
        } catch (SQLException ex) { throw new DAOException(ex); }
        return list;
    }
}
