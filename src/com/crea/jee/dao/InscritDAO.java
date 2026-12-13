package com.crea.jee.dao;

import com.crea.jee.models.Inscrit;
import java.util.List;

/**
 * DAO (Data Access Object) de la table "inscrit".
 * Gère les inscriptions des élèves aux UV et leurs notes.
 * <p>
 * Interface : la couche métier ne dépend que de ce contrat. L'implémentation JDBC est
 * {@link com.crea.jee.dao.jdbc.InscritDAOJdbc} ; on l'obtient par {@link DAOFactory#getInscritDAO()}.
 * Toutes les méthodes lèvent une {@link DAOException} si la requête SQL échoue.
 */
public interface InscritDAO {

    /**
     * Inscrit un élève à une UV.
     * @param i l'inscription à insérer (la note peut être null si l'élève n'est pas encore noté)
     */
    void addInscription(Inscrit i);

    /**
     * Supprime l'inscription d'un élève à une UV.
     * @param num numéro de l'élève
     * @param code code de l'UV
     */
    void deleteInscription(String num, String code);

    /** @return la liste de toutes les inscriptions */
    List<Inscrit> getAllInscriptions();

    /**
     * Modifie la note d'un élève dans une UV.
     * @param num numéro de l'élève
     * @param code code de l'UV
     * @param note nouvelle note
     */
    void updateNote(String num, String code, float note);

    /**
     * Recherche une inscription précise (un élève dans une UV).
     * @param num numéro de l'élève
     * @param code code de l'UV
     * @return l'inscription, ou null si elle n'existe pas
     */
    Inscrit getInscription(String num, String code);

    /**
     * Liste les inscriptions d'un élève.
     * @param num numéro de l'élève
     * @return ses inscriptions (liste vide s'il n'en a pas)
     */
    List<Inscrit> getInscriptionsByEleve(String num);

    /**
     * Liste les inscriptions d'une UV.
     * @param code code de l'UV
     * @return les inscriptions de cette UV (liste vide s'il n'y en a pas)
     */
    List<Inscrit> getInscriptionsByUv(String code);
}
