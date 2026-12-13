package com.crea.jee.dao.jdbc;

import com.crea.jee.dao.DAOException;
import com.crea.jee.dao.ChambreDAO;
import com.crea.jee.models.Chambre;
import com.crea.jee.utils.DBAction;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Implémentation JDBC de {@link ChambreDAO} ({@code PreparedStatement} sur la connexion de {@code DBAction}).
 * La documentation des méthodes est dans l'interface.
 */
public class ChambreDAOJdbc implements ChambreDAO {
    // Connexion récupérée depuis DBAction (DBAction.DBConnexion() doit avoir été appelée avant)
    private Connection conn;
    public ChambreDAOJdbc() { this.conn = DBAction.getCon(); }

    @Override
    public void addChambre(Chambre c) {
        try (PreparedStatement ps = conn.prepareStatement("INSERT INTO chambre (no, num, prix) VALUES (?, ?, ?)")) {
            ps.setInt(1, c.getNo());
            // Si aucun occupant, on insère explicitement NULL en base
            if (c.getNum() != null) ps.setString(2, c.getNum()); else ps.setNull(2, Types.VARCHAR);
            ps.setFloat(3, c.getPrix());
            ps.executeUpdate();
        } catch (SQLException ex) { throw new DAOException(ex); }
    }

    @Override
    public Chambre getChambreByNo(int no) {
        try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM chambre WHERE no = ?")) {
            ps.setInt(1, no);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return extractChambre(rs);
        } catch (SQLException ex) { throw new DAOException(ex); }
        return null;
    }

    @Override
    public Chambre getChambreByOccupant(String num) {
        try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM chambre WHERE num = ?")) {
            ps.setString(1, num);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return extractChambre(rs);
        } catch (SQLException ex) { throw new DAOException(ex); }
        return null;
    }

    @Override
    public void deleteChambre(int no) {
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM chambre WHERE no = ?")) {
            ps.setInt(1, no); ps.executeUpdate();
        } catch (SQLException ex) { throw new DAOException(ex); }
    }

    @Override
    public void updateOccupant(int no, String num) {
        try (PreparedStatement ps = conn.prepareStatement("UPDATE chambre SET num = ? WHERE no = ?")) {
            ps.setString(1, num); ps.setInt(2, no); ps.executeUpdate();
        } catch (SQLException ex) { throw new DAOException(ex); }
    }

    @Override
    public void updatePrix(int no, float prix) {
        try (PreparedStatement ps = conn.prepareStatement("UPDATE chambre SET prix = ? WHERE no = ?")) {
            ps.setFloat(1, prix); ps.setInt(2, no); ps.executeUpdate();
        } catch (SQLException ex) { throw new DAOException(ex); }
    }

    @Override
    public List<Chambre> getAllChambres() {
        return getChambresList("SELECT * FROM chambre");
    }

    @Override
    public List<Chambre> getChambresNonOccupees() {
        return getChambresList("SELECT * FROM chambre WHERE num IS NULL");
    }

    @Override
    public Chambre getChambreByNoPourMiseAJour(int no) {
        try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM chambre WHERE no = ? FOR UPDATE")) {
            ps.setInt(1, no);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return extractChambre(rs);
            }
        } catch (SQLException ex) { throw new DAOException(ex); }
        return null;
    }

    /**
     * Méthode utilitaire : exécute une requête SELECT sans paramètre
     * et convertit chaque ligne du résultat en objet Chambre.
     */
    private List<Chambre> getChambresList(String query) {
        List<Chambre> list = new ArrayList<>();
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(query)) {
            while (rs.next()) list.add(extractChambre(rs));
        } catch (SQLException ex) { throw new DAOException(ex); }
        return list;
    }

    /** Construit un objet Chambre à partir de la ligne courante du ResultSet. */
    private Chambre extractChambre(ResultSet rs) throws SQLException {
        return new Chambre(rs.getInt("no"), rs.getString("num"), rs.getFloat("prix"));
    }
}
