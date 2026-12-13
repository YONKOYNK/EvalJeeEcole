package com.crea.jee.dao;

import java.util.List;
import java.util.Map;

/**
 * DAO en lecture seule du tableau de bord administrateur : requêtes d'agrégation (COUNT, SUM, AVG…)
 * sur l'ensemble des tables.
 * <p>
 * Chaque ligne de résultat est rendue sous forme de {@code Map} (nom de colonne → valeur) :
 * les JSP y accèdent simplement en EL, par exemple {@code ${chiffres.nbEleves}}.
 * <p>
 * Interface : la couche métier ne dépend que de ce contrat. L'implémentation JDBC est
 * {@link com.crea.jee.dao.jdbc.StatistiquesDAOJdbc} ; on l'obtient par {@link DAOFactory#getStatistiquesDAO()}.
 * Toutes les méthodes lèvent une {@link DAOException} si la requête SQL échoue.
 */
public interface StatistiquesDAO {

    /** Durée d'emprunt au-delà de laquelle un livre est considéré en retard. */
    int JOURS_AVANT_RETARD = 30;

    /**
     * Chiffres clés de l'école, calculés en une seule requête.
     * @return nbEleves, elevesSansChambre, nbChambres, nbChambresOccupees (au moins un occupant),
     *         nbPlaces (somme des capacités), nbPlacesOccupees, loyersEncaisses, nbLivres,
     *         nbLivresEmpruntes, nbUvs, nbInscriptions, notesManquantes, moyenneGenerale, nbComptes, nbAdmins
     */
    Map<String, Object> getChiffresCles();

    /**
     * Résultats par UV : nombre d'inscrits, capacité et taux de remplissage, moyenne, note minimale et maximale.
     * @return une ligne par UV (code, coord, nbInscrits, capacite, remplissage en %, moyenne, noteMin, noteMax),
     *         y compris les UV sans inscrit ; capacite et remplissage sont null si l'UV n'a pas de limite
     */
    List<Map<String, Object>> getResultatsParUv();

    /**
     * Les élèves qui ont la meilleure moyenne (seules les notes saisies comptent).
     * @param combien nombre d'élèves à renvoyer
     * @return num, nom, moyenne, nbNotes
     */
    List<Map<String, Object>> getMeilleursEleves(int combien);

    /**
     * Livres empruntés depuis plus de {@link #JOURS_AVANT_RETARD} jours.
     * @return cote, titre, num, nom, datepret, jours (durée de l'emprunt), du plus ancien au plus récent
     */
    List<Map<String, Object>> getEmpruntsEnRetard();
}
