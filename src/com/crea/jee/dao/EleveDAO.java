package com.crea.jee.dao;

import com.crea.jee.models.Eleve;
import java.util.List;
import java.util.Map;

/**
 * DAO (Data Access Object) de la table "eleve".
 * Regroupe toutes les requêtes SQL concernant les élèves.
 * <p>
 * Interface : la couche métier ne dépend que de ce contrat. L'implémentation JDBC est
 * {@link com.crea.jee.dao.jdbc.EleveDAOJdbc} ; on l'obtient par {@link DAOFactory#getEleveDAO()}.
 * Toutes les méthodes lèvent une {@link DAOException} si la requête SQL échoue.
 */
public interface EleveDAO {

    /**
     * Colonnes autorisées pour le tri : nom affiché dans l'adresse de la page → colonne SQL.
     * Un ORDER BY ne peut pas recevoir de paramètre « ? » : seule une valeur de cette liste blanche
     * est recopiée dans la requête, ce qui empêche toute injection SQL par le paramètre de tri.
     */
    Map<String, String> COLONNES_TRI = Map.of(
        "num", "num", "nom", "nom", "age", "age", "adresse", "adresse", "chambre", "no");

    /**
     * Ajoute un nouvel élève en base.
     * @param e l'élève à insérer (no et age peuvent être null)
     */
    void addEleve(Eleve e);

    /**
     * Recherche un élève par son numéro.
     * @param num numéro de l'élève
     * @return l'élève trouvé, ou null s'il n'existe pas
     */
    Eleve getEleveByNum(String num);

    /** @return la liste de tous les élèves */
    List<Eleve> getAllEleves();

    /**
     * Supprime un élève.
     * @param num numéro de l'élève à supprimer
     */
    void deleteEleve(String num);

    /**
     * Modifie l'adresse d'un élève.
     * @param num numéro de l'élève
     * @param nouvelleAdresse nouvelle adresse
     */
    void updateAdresse(String num, String nouvelleAdresse);

    /**
     * Change le numéro d'un élève.
     * @param oldNum ancien numéro
     * @param newNum nouveau numéro
     */
    void updateNum(String oldNum, String newNum);

    /**
     * Recherche, filtre et trie les élèves.
     * @param texte texte cherché dans le numéro, le nom ou l'adresse (recherche partielle, sans tenir compte
     *              des majuscules ni des accents) ; null = pas de filtre
     * @param avecChambre true = seulement les élèves logés, false = seulement ceux sans chambre, null = tous
     * @param tri clé de {@link #COLONNES_TRI} (une valeur inconnue trie par nom)
     * @param decroissant true pour trier du plus grand au plus petit
     * @return les élèves trouvés ; les valeurs vides (âge, adresse, chambre) sont toujours en fin de liste
     */
    List<Eleve> rechercherEleves(String texte, Boolean avecChambre, String tri, boolean decroissant);

    /**
     * Modifie le nom, l'âge et l'adresse d'un élève (le numéro ne change pas).
     * @param e l'élève avec ses nouvelles valeurs (num identifie la ligne à modifier)
     */
    void updateEleve(Eleve e);

    /**
     * Enregistre le numéro de chambre d'un élève (null si l'élève n'a plus de chambre).
     * @param num numéro de l'élève
     * @param no numéro de la chambre, ou null
     */
    void updateChambre(String num, Integer no);

    /**
     * Les occupants d'une chambre.
     * @param no numéro de la chambre
     * @return les élèves dont la chambre est {@code no}, par nom
     */
    List<Eleve> getElevesByChambre(int no);
}
