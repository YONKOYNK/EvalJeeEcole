package com.crea.jee.dao.jdbc;

import com.crea.jee.dao.DAOException;
import com.crea.jee.dao.StatistiquesDAO;
import com.crea.jee.utils.DBAction;
import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Implémentation JDBC de {@link StatistiquesDAO} ({@code PreparedStatement} sur la connexion de {@code DBAction}).
 * La documentation des méthodes est dans l'interface.
 */
public class StatistiquesDAOJdbc implements StatistiquesDAO {
    // Connexion récupérée depuis DBAction (DBAction.DBConnexion() doit avoir été appelée avant)
    private Connection conn;
    public StatistiquesDAOJdbc() { this.conn = DBAction.getCon(); }

    @Override
    public Map<String, Object> getChiffresCles() {
        String sql = "SELECT"
                + " (SELECT COUNT(*) FROM eleve) AS nbEleves,"
                + " (SELECT COUNT(*) FROM eleve WHERE no IS NULL) AS elevesSansChambre,"
                + " (SELECT COUNT(*) FROM chambre) AS nbChambres,"
                + " (SELECT COUNT(*) FROM chambre c WHERE EXISTS (SELECT 1 FROM eleve e WHERE e.no = c.no)) AS nbChambresOccupees,"
                + " (SELECT COALESCE(SUM(capacite), 0) FROM chambre) AS nbPlaces,"
                + " (SELECT COUNT(*) FROM eleve WHERE no IS NOT NULL) AS nbPlacesOccupees,"
                + " (SELECT COALESCE(SUM(prix), 0) FROM chambre c WHERE EXISTS (SELECT 1 FROM eleve e WHERE e.no = c.no)) AS loyersEncaisses,"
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

    @Override
    public List<Map<String, Object>> getResultatsParUv() {
        return lignes("SELECT u.code, u.coord, COUNT(i.num) AS nbInscrits, u.capacite,"
                + " ROUND(100 * COUNT(i.num) / u.capacite) AS remplissage, AVG(i.note) AS moyenne,"
                + " MIN(i.note) AS noteMin, MAX(i.note) AS noteMax"
                + " FROM uv u LEFT JOIN inscrit i ON i.code = u.code"
                + " GROUP BY u.code, u.coord, u.capacite ORDER BY u.code");
    }

    @Override
    public List<Map<String, Object>> getMeilleursEleves(int combien) {
        return lignes("SELECT e.num, e.nom, AVG(i.note) AS moyenne, COUNT(i.note) AS nbNotes"
                + " FROM eleve e JOIN inscrit i ON i.num = e.num WHERE i.note IS NOT NULL"
                + " GROUP BY e.num, e.nom ORDER BY moyenne DESC, e.nom LIMIT ?", combien);
    }

    @Override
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
    // Le pilote MySQL rend les DATETIME en java.time.LocalDateTime, que <fmt:formatDate> (JSTL) ne sait pas
    // afficher : on les convertit en java.sql.Timestamp (une java.util.Date), comme le fait ResultSet.getTimestamp.
    private static Object valeur(Object brute) {
        if (brute instanceof java.time.LocalDateTime) return Timestamp.valueOf((java.time.LocalDateTime) brute);
        if (brute instanceof java.time.LocalDate) return Date.valueOf((java.time.LocalDate) brute);
        return brute;
    }

    private List<Map<String, Object>> lignes(String sql, Object... parametres) {
        List<Map<String, Object>> resultat = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < parametres.length; i++) ps.setObject(i + 1, parametres[i]);
            try (ResultSet rs = ps.executeQuery()) {
                ResultSetMetaData meta = rs.getMetaData();
                while (rs.next()) {
                    Map<String, Object> ligne = new LinkedHashMap<>();
                    for (int c = 1; c <= meta.getColumnCount(); c++) ligne.put(meta.getColumnLabel(c), valeur(rs.getObject(c)));
                    resultat.add(ligne);
                }
            }
        } catch (SQLException ex) { throw new DAOException(ex); }
        return resultat;
    }
}
