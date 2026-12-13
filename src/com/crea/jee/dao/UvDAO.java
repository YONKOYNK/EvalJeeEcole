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
    // requête commune : les colonnes de l'UV + le nombre d'élèves inscrits (sous-requête)
    private static final String SELECT = "SELECT uv.*, (SELECT COUNT(*) FROM inscrit i WHERE i.code = uv.code) AS nb_inscrits FROM uv";

    // Connexion récupérée depuis DBAction (DBAction.DBConnexion() doit avoir été appelée avant)
    private Connection conn;
    public UvDAO() { this.conn = DBAction.getCon(); }

    /**
     * Ajoute une nouvelle UV en base.
     * @param uv l'UV à insérer (coordinateur, intitulé, crédits et capacité peuvent être null)
     */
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

    /**
     * Modifie toutes les colonnes d'une UV (sauf son code).
     * @param uv l'UV avec ses nouvelles valeurs ; son code désigne la ligne à modifier
     */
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

    /**
     * Compte les inscrits d'une UV par une <b>lecture verrouillée</b> ({@code FOR SHARE}) : dans une transaction,
     * le résultat tient compte des inscriptions validées juste avant, même par une autre connexion.
     * @param code code de l'UV
     * @return le nombre d'élèves inscrits
     */
    public int compterInscrits(String code) {
        try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM inscrit WHERE code = ? FOR SHARE")) {
            ps.setString(1, code);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException ex) { throw new DAOException(ex); }
    }

    /**
     * Recherche une UV par son code.
     * @param code code de l'UV
     * @return l'UV trouvée, ou null si elle n'existe pas
     */
    public Uv getUvByCode(String code) {
        List<Uv> uvs = lister(SELECT + " WHERE uv.code = ?", code);
        return uvs.isEmpty() ? null : uvs.get(0);
    }

    /**
     * Lit une UV en <b>verrouillant</b> sa ligne jusqu'à la fin de la transaction ({@code SELECT ... FOR UPDATE}) :
     * les inscriptions simultanées à cette UV sont traitées l'une après l'autre (contrôle de capacité fiable).
     * Le nombre d'inscrits est ensuite recompté par {@link #compterInscrits(String)}, une fois le verrou obtenu.
     * @param code code de l'UV
     * @return l'UV (nombre d'inscrits à jour), ou null si elle n'existe pas
     */
    public Uv getUvByCodePourMiseAJour(String code) {
        List<Uv> uvs = lister("SELECT uv.*, 0 AS nb_inscrits FROM uv WHERE code = ? FOR UPDATE", code);
        if (uvs.isEmpty()) return null;
        Uv uv = uvs.get(0);
        uv.setNbInscrits(compterInscrits(code));
        return uv;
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
        return lister(SELECT + " ORDER BY uv.code");
    }

    /**
     * @param nbh seuil d'heures
     * @return la liste des UV dont le nombre d'heures est strictement supérieur à nbh
     */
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
