package com.crea.jee.dao;

import com.crea.jee.models.Uv;
import java.util.List;

/**
 * DAO (Data Access Object) de la table "uv".
 * Regroupe toutes les requêtes SQL concernant les UV.
 * <p>
 * Interface : la couche métier ne dépend que de ce contrat. L'implémentation JDBC est
 * {@link com.crea.jee.dao.jdbc.UvDAOJdbc} ; on l'obtient par {@link DAOFactory#getUvDAO()}.
 * Toutes les méthodes lèvent une {@link DAOException} si la requête SQL échoue.
 */
public interface UvDAO {

    /**
     * Ajoute une nouvelle UV en base.
     * @param uv l'UV à insérer (coordinateur, intitulé, crédits et capacité peuvent être null)
     */
    void addUv(Uv uv);

    /**
     * Modifie toutes les colonnes d'une UV (sauf son code).
     * @param uv l'UV avec ses nouvelles valeurs ; son code désigne la ligne à modifier
     */
    void updateUv(Uv uv);

    /**
     * Compte les inscrits d'une UV par une <b>lecture verrouillée</b> ({@code LOCK IN SHARE MODE}, compatible MySQL 5.7 et 8) : dans une transaction,
     * le résultat tient compte des inscriptions validées juste avant, même par une autre connexion.
     * @param code code de l'UV
     * @return le nombre d'élèves inscrits
     */
    int compterInscrits(String code);

    /**
     * Recherche une UV par son code.
     * @param code code de l'UV
     * @return l'UV trouvée, ou null si elle n'existe pas
     */
    Uv getUvByCode(String code);

    /**
     * Lit une UV en <b>verrouillant</b> sa ligne jusqu'à la fin de la transaction ({@code SELECT ... FOR UPDATE}) :
     * les inscriptions simultanées à cette UV sont traitées l'une après l'autre (contrôle de capacité fiable).
     * Le nombre d'inscrits est ensuite recompté par {@link #compterInscrits(String)}, une fois le verrou obtenu.
     * @param code code de l'UV
     * @return l'UV (nombre d'inscrits à jour), ou null si elle n'existe pas
     */
    Uv getUvByCodePourMiseAJour(String code);

    /**
     * Supprime une UV.
     * @param code code de l'UV à supprimer
     */
    void deleteUv(String code);

    /**
     * Modifie le nombre d'heures d'une UV.
     * @param code code de l'UV
     * @param nbh nouveau nombre d'heures
     */
    void updateNbh(String code, int nbh);

    /**
     * Change le coordinateur d'une UV.
     * @param code code de l'UV
     * @param coord nouveau coordinateur
     */
    void updateCoord(String code, String coord);

    /** @return la liste de toutes les UV */
    List<Uv> getAllUv();

    /**
     * @param nbh seuil d'heures
     * @return la liste des UV dont le nombre d'heures est strictement supérieur à nbh
     */
    List<Uv> getUvByNbhSup(int nbh);
}
