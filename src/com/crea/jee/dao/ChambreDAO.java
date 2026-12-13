package com.crea.jee.dao;
import com.crea.jee.models.Chambre;
import com.crea.jee.utils.DBAction;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO (Data Access Object) de la table "chambre".
 * Regroupe toutes les requêtes SQL concernant les chambres.
 */
public class ChambreDAO {
    // Connexion récupérée depuis DBAction (DBAction.DBConnexion() doit avoir été appelée avant)
    private Connection conn;
    public ChambreDAO() { this.conn = DBAction.getCon(); }

    /**
     * Ajoute une nouvelle chambre en base.
     * @param c la chambre à insérer (num peut être null si la chambre est libre)
     */
    public void addChambre(Chambre c) {
        try (PreparedStatement ps = conn.prepareStatement("INSERT INTO chambre (no, num, prix) VALUES (?, ?, ?)")) {
            ps.setInt(1, c.getNo());
            // Si aucun occupant, on insère explicitement NULL en base
            if (c.getNum() != null) ps.setString(2, c.getNum()); else ps.setNull(2, Types.VARCHAR);
            ps.setFloat(3, c.getPrix());
            ps.executeUpdate();
        } catch (SQLException ex) { throw new DAOException(ex); }
    }

    /**
     * Recherche une chambre par son numéro.
     * @param no numéro de la chambre
     * @return la chambre trouvée, ou null si elle n'existe pas
     */
    public Chambre getChambreByNo(int no) {
        try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM chambre WHERE no = ?")) {
            ps.setInt(1, no);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return extractChambre(rs);
        } catch (SQLException ex) { throw new DAOException(ex); }
        return null;
    }

    /**
     * Recherche la chambre occupée par un élève.
     * @param num numéro de l'élève
     * @return la chambre de l'élève, ou null s'il n'en a pas
     */
    public Chambre getChambreByOccupant(String num) {
        try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM chambre WHERE num = ?")) {
            ps.setString(1, num);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return extractChambre(rs);
        } catch (SQLException ex) { throw new DAOException(ex); }
        return null;
    }

    /**
     * Supprime une chambre.
     * @param no numéro de la chambre à supprimer
     */
    public void deleteChambre(int no) {
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM chambre WHERE no = ?")) {
            ps.setInt(1, no); ps.executeUpdate();
        } catch (SQLException ex) { throw new DAOException(ex); }
    }

    /**
     * Change l'occupant d'une chambre.
     * @param no numéro de la chambre
     * @param num numéro du nouvel occupant (null pour libérer la chambre)
     */
    public void updateOccupant(int no, String num) {
        try (PreparedStatement ps = conn.prepareStatement("UPDATE chambre SET num = ? WHERE no = ?")) {
            ps.setString(1, num); ps.setInt(2, no); ps.executeUpdate();
        } catch (SQLException ex) { throw new DAOException(ex); }
    }

    /**
     * Modifie le prix d'une chambre.
     * @param no numéro de la chambre
     * @param prix nouveau prix
     */
    public void updatePrix(int no, float prix) {
        try (PreparedStatement ps = conn.prepareStatement("UPDATE chambre SET prix = ? WHERE no = ?")) {
            ps.setFloat(1, prix); ps.setInt(2, no); ps.executeUpdate();
        } catch (SQLException ex) { throw new DAOException(ex); }
    }

    /** @return la liste de toutes les chambres */
    public List<Chambre> getAllChambres() {
        return getChambresList("SELECT * FROM chambre");
    }

    /** @return la liste des chambres libres (sans occupant) */
    public List<Chambre> getChambresNonOccupees() {
        return getChambresList("SELECT * FROM chambre WHERE num IS NULL");
    }

    /**
     * Lit une chambre en <b>verrouillant</b> sa ligne jusqu'à la fin de la transaction ({@code SELECT ... FOR UPDATE}) :
     * deux élèves ne peuvent pas obtenir la même chambre en même temps. À appeler dans une transaction.
     * @param no numéro de la chambre
     * @return la chambre, ou null si elle n'existe pas
     */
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
