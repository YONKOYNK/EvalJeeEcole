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
    // requête commune : les colonnes de la chambre + le nombre d'élèves qui l'occupent (sous-requête)
    private static final String SELECT = "SELECT c.*, (SELECT COUNT(*) FROM eleve e WHERE e.no = c.no) AS nb_occupants FROM chambre c";

    // Connexion récupérée depuis DBAction (DBAction.DBConnexion() doit avoir été appelée avant)
    private Connection conn;
    public ChambreDAOJdbc() { this.conn = DBAction.getCon(); }

    @Override
    public void addChambre(Chambre c) {
        try (PreparedStatement ps = conn.prepareStatement("INSERT INTO chambre (no, prix, capacite) VALUES (?, ?, ?)")) {
            ps.setInt(1, c.getNo());
            ps.setFloat(2, c.getPrix());
            ps.setInt(3, c.getCapacite());
            ps.executeUpdate();
        } catch (SQLException ex) { throw new DAOException(ex); }
    }

    @Override
    public Chambre getChambreByNo(int no) {
        return premiere(lister(SELECT + " WHERE c.no = ?", no));
    }

    @Override
    public Chambre getChambreByOccupant(String num) {
        return premiere(lister(SELECT + " WHERE c.no = (SELECT e.no FROM eleve e WHERE e.num = ?)", num));
    }

    @Override
    public void deleteChambre(int no) {
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM chambre WHERE no = ?")) {
            ps.setInt(1, no); ps.executeUpdate();
        } catch (SQLException ex) { throw new DAOException(ex); }
    }

    @Override
    public void updatePrix(int no, float prix) {
        try (PreparedStatement ps = conn.prepareStatement("UPDATE chambre SET prix = ? WHERE no = ?")) {
            ps.setFloat(1, prix); ps.setInt(2, no); ps.executeUpdate();
        } catch (SQLException ex) { throw new DAOException(ex); }
    }

    @Override
    public void updateChambre(Chambre c) {
        try (PreparedStatement ps = conn.prepareStatement("UPDATE chambre SET prix = ?, capacite = ? WHERE no = ?")) {
            ps.setFloat(1, c.getPrix()); ps.setInt(2, c.getCapacite()); ps.setInt(3, c.getNo()); ps.executeUpdate();
        } catch (SQLException ex) { throw new DAOException(ex); }
    }

    @Override
    public List<Chambre> getAllChambres() {
        return lister(SELECT + " ORDER BY c.no");
    }

    @Override
    public List<Chambre> getChambresAvecPlaceLibre() {
        return lister("SELECT * FROM (" + SELECT + ") t WHERE t.nb_occupants < t.capacite ORDER BY t.no");
    }

    @Override
    public Chambre getChambreByNoPourMiseAJour(int no) {
        Chambre c = premiere(lister("SELECT c.*, 0 AS nb_occupants FROM chambre c WHERE c.no = ? FOR UPDATE", no));
        if (c != null) c.setNbOccupants(compterOccupants(no));
        return c;
    }

    @Override
    public int compterOccupants(int no) {
        try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM eleve WHERE no = ? LOCK IN SHARE MODE")) {
            ps.setInt(1, no);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException ex) { throw new DAOException(ex); }
    }

    // exécute une requête (paramètres dans l'ordre des ?) et construit la liste des chambres trouvées
    private List<Chambre> lister(String sql, Object... parametres) {
        List<Chambre> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < parametres.length; i++) ps.setObject(i + 1, parametres[i]);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Chambre c = new Chambre(rs.getInt("no"), rs.getFloat("prix"), rs.getInt("capacite"));
                    c.setNbOccupants(rs.getInt("nb_occupants"));
                    list.add(c);
                }
            }
        } catch (SQLException ex) { throw new DAOException(ex); }
        return list;
    }

    private static Chambre premiere(List<Chambre> chambres) {
        return chambres.isEmpty() ? null : chambres.get(0);
    }
}
