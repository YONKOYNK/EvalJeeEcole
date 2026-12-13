package com.crea.jee.dao;

import com.crea.jee.models.Chambre;
import java.util.List;

/**
 * DAO (Data Access Object) de la table "chambre".
 * Regroupe toutes les requêtes SQL concernant les chambres.
 * <p>
 * Les occupants ne sont pas stockés dans la chambre : chaque élève porte le numéro de sa chambre
 * ({@code eleve.no}, voir {@link EleveDAO#updateChambre(String, Integer)}). Chaque chambre lue est renvoyée
 * avec son nombre d'occupants ({@link Chambre#getNbOccupants()}).
 * <p>
 * Interface : la couche métier ne dépend que de ce contrat. L'implémentation JDBC est
 * {@link com.crea.jee.dao.jdbc.ChambreDAOJdbc} ; on l'obtient par {@link DAOFactory#getChambreDAO()}.
 * Toutes les méthodes lèvent une {@link DAOException} si la requête SQL échoue.
 */
public interface ChambreDAO {

    /**
     * Ajoute une nouvelle chambre en base (sans occupant).
     * @param c la chambre à insérer (numéro, prix, capacité)
     */
    void addChambre(Chambre c);

    /**
     * Recherche une chambre par son numéro.
     * @param no numéro de la chambre
     * @return la chambre trouvée, ou null si elle n'existe pas
     */
    Chambre getChambreByNo(int no);

    /**
     * Recherche la chambre occupée par un élève.
     * @param num numéro de l'élève
     * @return la chambre de l'élève, ou null s'il n'en a pas
     */
    Chambre getChambreByOccupant(String num);

    /**
     * Supprime une chambre. Ses occupants n'ont plus de chambre ({@code ON DELETE SET NULL} sur {@code eleve.no}).
     * @param no numéro de la chambre à supprimer
     */
    void deleteChambre(int no);

    /**
     * Modifie le prix d'une chambre.
     * @param no numéro de la chambre
     * @param prix nouveau prix
     */
    void updatePrix(int no, float prix);

    /**
     * Modifie le prix et la capacité d'une chambre.
     * @param c la chambre avec ses nouvelles valeurs ; son numéro désigne la ligne à modifier
     */
    void updateChambre(Chambre c);

    /** @return la liste de toutes les chambres, par numéro */
    List<Chambre> getAllChambres();

    /** @return les chambres qui ont encore au moins une place libre, par numéro */
    List<Chambre> getChambresAvecPlaceLibre();

    /**
     * Lit une chambre en <b>verrouillant</b> sa ligne jusqu'à la fin de la transaction ({@code SELECT ... FOR UPDATE}),
     * puis recompte ses occupants : deux élèves ne peuvent pas obtenir la dernière place en même temps.
     * À appeler dans une transaction.
     * @param no numéro de la chambre
     * @return la chambre (nombre d'occupants à jour), ou null si elle n'existe pas
     */
    Chambre getChambreByNoPourMiseAJour(int no);

    /**
     * Compte les occupants d'une chambre par une lecture verrouillée ({@code LOCK IN SHARE MODE}) :
     * dans une transaction, le résultat tient compte des affectations validées juste avant.
     * @param no numéro de la chambre
     * @return le nombre d'élèves qui l'occupent
     */
    int compterOccupants(int no);
}
