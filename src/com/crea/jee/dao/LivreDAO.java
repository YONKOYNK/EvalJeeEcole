package com.crea.jee.dao;
import com.crea.jee.models.Livre;
import com.crea.jee.utils.DBAction;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO (Data Access Object) de la table "livre".
 * Gère les livres de la bibliothèque et leurs emprunts.
 */
public class LivreDAO {
    // Connexion récupérée depuis DBAction (DBAction.DBConnexion() doit avoir été appelée avant)
    private Connection conn;
    public LivreDAO() { this.conn = DBAction.getCon(); }

    /**
     * Ajoute un nouveau livre en base.
     * @param l le livre à insérer (num peut être null si le livre n'est pas emprunté)
     */
    public void addLivre(Livre l) {
        try (PreparedStatement ps = conn.prepareStatement("INSERT INTO livre (cote, num, titre, datepret) VALUES (?, ?, ?, ?)")) {
            ps.setString(1, l.getCote());
            // Si aucun emprunteur, on insère explicitement NULL en base
            if (l.getNum() != null) ps.setString(2, l.getNum()); else ps.setNull(2, Types.VARCHAR);
            ps.setString(3, l.getTitre());
            ps.setDate(4, l.getDatePret());
            ps.executeUpdate();
        } catch (SQLException ex) { throw new DAOException(ex); }
    }

    /**
     * Recherche un livre par sa cote.
     * @param cote cote du livre
     * @return le livre trouvé, ou null s'il n'existe pas
     */
    public Livre getLivreByCote(String cote) {
        try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM livre WHERE cote = ?")) {
            ps.setString(1, cote);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return extractLivre(rs);
        } catch (SQLException ex) { throw new DAOException(ex); }
        return null;
    }

    /**
     * @param num numéro de l'élève
     * @return la liste des livres empruntés par cet élève
     */
    public List<Livre> getLivresPretes(String num) {
        return getLivresList("SELECT * FROM livre WHERE num = ?", num);
    }

    /** @return la liste des livres disponibles (non empruntés) */
    public List<Livre> getLivresDisponibles() {
        return getLivresList("SELECT * FROM livre WHERE num IS NULL", null);
    }

    /** @return la liste de tous les livres */
    public List<Livre> getAllLivres() {
        return getLivresList("SELECT * FROM livre", null);
    }

    /**
     * Supprime un livre.
     * @param cote cote du livre à supprimer
     */
    public void deleteLivre(String cote) {
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM livre WHERE cote = ?")) {
            ps.setString(1, cote); ps.executeUpdate();
        } catch (SQLException ex) { throw new DAOException(ex); }
    }

    /**
     * Change l'emprunteur d'un livre.
     * @param cote cote du livre
     * @param num numéro du nouvel emprunteur (null pour rendre le livre disponible)
     */
    public void updateEmprunteur(String cote, String num) {
        try (PreparedStatement ps = conn.prepareStatement("UPDATE livre SET num = ? WHERE cote = ?")) {
            ps.setString(1, num); ps.setString(2, cote); ps.executeUpdate();
        } catch (SQLException ex) { throw new DAOException(ex); }
    }

    /**
     * Modifie le titre d'un livre.
     * @param cote cote du livre
     * @param titre nouveau titre
     */
    public void updateTitre(String cote, String titre) {
        try (PreparedStatement ps = conn.prepareStatement("UPDATE livre SET titre = ? WHERE cote = ?")) {
            ps.setString(1, titre); ps.setString(2, cote); ps.executeUpdate();
        } catch (SQLException ex) { throw new DAOException(ex); }
    }

    /**
     * Méthode utilitaire : exécute une requête SELECT avec au plus un paramètre
     * de type String et convertit chaque ligne du résultat en objet Livre.
     * @param query requête SQL (avec un "?" si param n'est pas null)
     * @param param valeur du paramètre, ou null si la requête n'en a pas
     */
    private List<Livre> getLivresList(String query, String param) {
        List<Livre> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(query)) {
            if (param != null) ps.setString(1, param);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(extractLivre(rs));
        } catch (SQLException ex) { throw new DAOException(ex); }
        return list;
    }

    /**
     * Lit un livre en <b>verrouillant</b> sa ligne jusqu'à la fin de la transaction ({@code SELECT ... FOR UPDATE}).
     * Deux emprunts simultanés du même livre sont ainsi traités l'un après l'autre : le second voit que
     * le livre est déjà emprunté. À appeler dans une transaction (Metier.enTransaction).
     * @param cote cote du livre
     * @return le livre, ou null s'il n'existe pas
     */
    public Livre getLivreByCotePourMiseAJour(String cote) {
        List<Livre> livres = getLivresList("SELECT * FROM livre WHERE cote = ? FOR UPDATE", cote);
        return livres.isEmpty() ? null : livres.get(0);
    }

    /** Construit un objet Livre à partir de la ligne courante du ResultSet. */
    private Livre extractLivre(ResultSet rs) throws SQLException {
        return new Livre(rs.getString("cote"), rs.getString("num"), rs.getString("titre"), rs.getDate("datepret"));
    }

    // --- Méthode ajoutée pour la version web ---

    /**
     * Enregistre un emprunt ou un retour : l'emprunteur et la date de prêt changent ensemble.
     * @param cote cote du livre
     * @param num numéro de l'élève emprunteur, ou null pour un retour
     * @param datePret date du prêt, ou null pour un retour
     */
    public void updatePret(String cote, String num, Date datePret) {
        try (PreparedStatement ps = conn.prepareStatement("UPDATE livre SET num = ?, datepret = ? WHERE cote = ?")) {
            if (num != null) ps.setString(1, num); else ps.setNull(1, Types.VARCHAR);
            ps.setDate(2, datePret);
            ps.setString(3, cote);
            ps.executeUpdate();
        } catch (SQLException ex) { throw new DAOException(ex); }
    }
}
