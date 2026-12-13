package com.crea.jee.dao;
import com.crea.jee.models.Emprunt;
import com.crea.jee.utils.DBAction;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO (Data Access Object) de la table "emprunt" : historique des emprunts de livres.
 * <p>
 * La table {@code livre} ne garde que l'emprunt en cours ; chaque emprunt (et son retour) est aussi
 * enregistré ici, ce qui permet d'afficher l'historique d'un livre ou d'un élève.
 */
public class EmpruntDAO {
    // Connexion récupérée depuis DBAction (DBAction.DBConnexion() doit avoir été appelée avant)
    private Connection conn;
    public EmpruntDAO() { this.conn = DBAction.getCon(); }

    // requête commune : l'emprunt + le titre du livre + le nom de l'élève (s'il existe encore)
    private static final String SELECT = "SELECT e.id, e.cote, l.titre, e.num, el.nom, e.date_emprunt, e.date_retour"
            + " FROM emprunt e JOIN livre l ON l.cote = e.cote LEFT JOIN eleve el ON el.num = e.num";

    /**
     * Enregistre le début d'un emprunt (date et heure actuelles).
     * @param cote cote du livre
     * @param num numéro de l'élève
     */
    public void ouvrirEmprunt(String cote, String num) {
        try (PreparedStatement ps = conn.prepareStatement("INSERT INTO emprunt (cote, num, date_emprunt) VALUES (?, ?, NOW())")) {
            ps.setString(1, cote); ps.setString(2, num); ps.executeUpdate();
        } catch (SQLException ex) { throw new DAOException(ex); }
    }

    /**
     * Enregistre le retour du livre : l'emprunt en cours reçoit la date et l'heure actuelles.
     * @param cote cote du livre
     */
    public void cloturerEmprunt(String cote) {
        try (PreparedStatement ps = conn.prepareStatement("UPDATE emprunt SET date_retour = NOW() WHERE cote = ? AND date_retour IS NULL")) {
            ps.setString(1, cote); ps.executeUpdate();
        } catch (SQLException ex) { throw new DAOException(ex); }
    }

    /**
     * @param cote cote du livre
     * @return tous les emprunts de ce livre, du plus récent au plus ancien
     */
    public List<Emprunt> getHistoriqueLivre(String cote) {
        return lister(SELECT + " WHERE e.cote = ? ORDER BY e.date_emprunt DESC, e.id DESC", cote);
    }

    /**
     * @param num numéro de l'élève
     * @return tous les emprunts de cet élève, du plus récent au plus ancien
     */
    public List<Emprunt> getHistoriqueEleve(String num) {
        return lister(SELECT + " WHERE e.num = ? ORDER BY e.date_emprunt DESC, e.id DESC", num);
    }

    // exécute une requête à un paramètre et convertit chaque ligne en Emprunt
    private List<Emprunt> lister(String sql, String parametre) {
        List<Emprunt> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, parametre);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Emprunt(rs.getInt("id"), rs.getString("cote"), rs.getString("titre"), rs.getString("num"),
                            rs.getString("nom"), rs.getTimestamp("date_emprunt"), rs.getTimestamp("date_retour")));
                }
            }
        } catch (SQLException ex) { throw new DAOException(ex); }
        return list;
    }
}
