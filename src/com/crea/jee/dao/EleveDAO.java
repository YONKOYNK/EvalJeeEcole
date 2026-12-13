package com.crea.jee.dao;
import com.crea.jee.models.Eleve;
import com.crea.jee.utils.DBAction;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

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
     * Colonnes autorisées pour le tri : nom affiché dans l'adresse de la page → colonne SQL.
     * Un ORDER BY ne peut pas recevoir de paramètre « ? » : seule une valeur de cette liste blanche
     * est recopiée dans la requête, ce qui empêche toute injection SQL par le paramètre de tri.
     */
    public static final Map<String, String> COLONNES_TRI = Map.of(
            "num", "num", "nom", "nom", "age", "age", "adresse", "adresse", "chambre", "no");

    /**
     * Recherche, filtre et trie les élèves.
     * @param texte texte cherché dans le numéro, le nom ou l'adresse (recherche partielle, sans tenir compte
     *              des majuscules ni des accents) ; null = pas de filtre
     * @param avecChambre true = seulement les élèves logés, false = seulement ceux sans chambre, null = tous
     * @param tri clé de {@link #COLONNES_TRI} (une valeur inconnue trie par nom)
     * @param decroissant true pour trier du plus grand au plus petit
     * @return les élèves trouvés ; les valeurs vides (âge, adresse, chambre) sont toujours en fin de liste
     */
    public List<Eleve> rechercherEleves(String texte, Boolean avecChambre, String tri, boolean decroissant) {
        StringBuilder sql = new StringBuilder("SELECT * FROM eleve WHERE 1 = 1");
        List<String> parametres = new ArrayList<>();
        if (texte != null) {
            sql.append(" AND (num LIKE ? ESCAPE '!' OR nom LIKE ? ESCAPE '!' OR adresse LIKE ? ESCAPE '!')");
            String motif = "%" + echapperLike(texte) + "%";
            parametres.add(motif); parametres.add(motif); parametres.add(motif);
        }
        if (avecChambre != null) sql.append(avecChambre ? " AND no IS NOT NULL" : " AND no IS NULL");
        String colonne = COLONNES_TRI.getOrDefault(tri, "nom");
        sql.append(" ORDER BY ").append(colonne).append(" IS NULL, ")      // valeurs vides à la fin
           .append(colonne).append(decroissant ? " DESC" : " ASC").append(", num ASC");

        List<Eleve> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < parametres.size(); i++) ps.setString(i + 1, parametres.get(i));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(extractEleve(rs));
            }
        } catch (SQLException ex) { throw new DAOException(ex); }
        return list;
    }

    // dans un LIKE, % et _ sont des jokers : on les protège pour chercher le caractère lui-même
    private static String echapperLike(String texte) {
        return texte.replace("!", "!!").replace("%", "!%").replace("_", "!_");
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
