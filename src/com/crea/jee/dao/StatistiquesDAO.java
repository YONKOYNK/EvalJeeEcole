package com.crea.jee.dao;
import com.crea.jee.utils.DBAction;
import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * DAO en lecture seule du tableau de bord administrateur : requêtes d'agrégation (COUNT, SUM, AVG…)
 * sur l'ensemble des tables.
 * <p>
 * Chaque ligne de résultat est rendue sous forme de {@code Map} (nom de colonne → valeur) :
 * les JSP y accèdent simplement en EL, par exemple {@code ${chiffres.nbEleves}}.
 */
public class StatistiquesDAO {
    // Connexion récupérée depuis DBAction (DBAction.DBConnexion() doit avoir été appelée avant)
    private Connection conn;
    public StatistiquesDAO() { this.conn = DBAction.getCon(); }

    /** Durée d'emprunt au-delà de laquelle un livre est considéré en retard. */
    public static final int JOURS_AVANT_RETARD = 30;

    /**
     * Chiffres clés de l'école, calculés en une seule requête.
     * @return nbEleves, elevesSansChambre, nbChambres, nbChambresOccupees, loyersEncaisses, nbLivres,
     *         nbLivresEmpruntes, nbUvs, nbInscriptions, notesManquantes, moyenneGenerale, nbComptes, nbAdmins
     */
    public Map<String, Object> getChiffresCles() {
        String sql = "SELECT"
                + " (SELECT COUNT(*) FROM eleve) AS nbEleves,"
                + " (SELECT COUNT(*) FROM eleve WHERE no IS NULL) AS elevesSansChambre,"
                + " (SELECT COUNT(*) FROM chambre) AS nbChambres,"
                + " (SELECT COUNT(*) FROM chambre WHERE num IS NOT NULL) AS nbChambresOccupees,"
                + " (SELECT COALESCE(SUM(prix), 0) FROM chambre WHERE num IS NOT NULL) AS loyersEncaisses,"
                + " (SELECT COUNT(*) FROM livre) AS nbLivres,"
                + " (SELECT COUNT(*) FROM livre WHERE num IS NOT NULL) AS nbLivresEmpruntes,"
                + " (SELECT COUNT(*) FROM uv) AS nbUvs,"
                + " (SELECT COUNT(*) FROM inscrit) AS nbInscriptions,"
                + " (SELECT COUNT(*) FROM inscrit WHERE note IS NULL) AS notesManquantes,"
                + " (SELECT AVG(note) FROM inscrit) AS moyenneGenerale,"
                + " (SELECT COUNT(*) FROM utilisateur) AS nbComptes,"
                + " (SELECT COUNT(*) FROM utilisateur WHERE role = 'ADMIN') AS nbAdmins";
        List<Map<String, Object>> lignes = lignes(sql);
        return lignes.isEmpty() ? new LinkedHashMap<>() : lignes.get(0);
    }

    /**
     * Résultats par UV : nombre d'inscrits, capacité et taux de remplissage, moyenne, note minimale et maximale.
     * @return une ligne par UV (code, coord, nbInscrits, capacite, remplissage en %, moyenne, noteMin, noteMax),
     *         y compris les UV sans inscrit ; capacite et remplissage sont null si l'UV n'a pas de limite
     */
    public List<Map<String, Object>> getResultatsParUv() {
        return lignes("SELECT u.code, u.coord, COUNT(i.num) AS nbInscrits, u.capacite,"
                + " ROUND(100 * COUNT(i.num) / u.capacite) AS remplissage, AVG(i.note) AS moyenne,"
                + " MIN(i.note) AS noteMin, MAX(i.note) AS noteMax"
                + " FROM uv u LEFT JOIN inscrit i ON i.code = u.code"
                + " GROUP BY u.code, u.coord, u.capacite ORDER BY u.code");
    }

    /**
     * Les élèves qui ont la meilleure moyenne (seules les notes saisies comptent).
     * @param combien nombre d'élèves à renvoyer
     * @return num, nom, moyenne, nbNotes
     */
    public List<Map<String, Object>> getMeilleursEleves(int combien) {
        return lignes("SELECT e.num, e.nom, AVG(i.note) AS moyenne, COUNT(i.note) AS nbNotes"
                + " FROM eleve e JOIN inscrit i ON i.num = e.num WHERE i.note IS NOT NULL"
                + " GROUP BY e.num, e.nom ORDER BY moyenne DESC, e.nom LIMIT ?", combien);
    }

    /**
     * Livres empruntés depuis plus de {@link #JOURS_AVANT_RETARD} jours.
     * @return cote, titre, num, nom, datepret, jours (durée de l'emprunt), du plus ancien au plus récent
     */
    public List<Map<String, Object>> getEmpruntsEnRetard() {
        return lignes("SELECT l.cote, l.titre, l.num, e.nom, l.datepret, DATEDIFF(NOW(), l.datepret) AS jours"
                + " FROM livre l LEFT JOIN eleve e ON e.num = l.num"
                + " WHERE l.num IS NOT NULL AND l.datepret < NOW() - INTERVAL ? DAY"
                + " ORDER BY l.datepret", JOURS_AVANT_RETARD);
    }

    /**
     * Exécute une requête et renvoie chaque ligne sous forme de Map (libellé de colonne → valeur).
     * @param sql requête avec des paramètres « ? »
     * @param parametres valeurs des paramètres, dans l'ordre
     */
    private List<Map<String, Object>> lignes(String sql, Object... parametres) {
        List<Map<String, Object>> resultat = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < parametres.length; i++) ps.setObject(i + 1, parametres[i]);
            try (ResultSet rs = ps.executeQuery()) {
                ResultSetMetaData meta = rs.getMetaData();
                while (rs.next()) {
                    Map<String, Object> ligne = new LinkedHashMap<>();
                    for (int c = 1; c <= meta.getColumnCount(); c++) ligne.put(meta.getColumnLabel(c), rs.getObject(c));
                    resultat.add(ligne);
                }
            }
        } catch (SQLException ex) { throw new DAOException(ex); }
        return resultat;
    }
}
