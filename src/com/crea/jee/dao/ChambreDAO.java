package com.crea.jee.dao;

import com.crea.jee.models.Chambre;
import java.util.List;

/**
 * DAO (Data Access Object) de la table "chambre".
 * Regroupe toutes les requêtes SQL concernant les chambres.
 * <p>
 * Interface : la couche métier ne dépend que de ce contrat. L'implémentation JDBC est
 * {@link com.crea.jee.dao.jdbc.ChambreDAOJdbc} ; on l'obtient par {@link DAOFactory#getChambreDAO()}.
 * Toutes les méthodes lèvent une {@link DAOException} si la requête SQL échoue.
 */
public interface ChambreDAO {

    /**
     * Ajoute une nouvelle chambre en base.
     * @param c la chambre à insérer (num peut être null si la chambre est libre)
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
     * Supprime une chambre.
     * @param no numéro de la chambre à supprimer
     */
    void deleteChambre(int no);

    /**
     * Change l'occupant d'une chambre.
     * @param no numéro de la chambre
     * @param num numéro du nouvel occupant (null pour libérer la chambre)
     */
    void updateOccupant(int no, String num);

    /**
     * Modifie le prix d'une chambre.
     * @param no numéro de la chambre
     * @param prix nouveau prix
     */
    void updatePrix(int no, float prix);

    /** @return la liste de toutes les chambres */
    List<Chambre> getAllChambres();

    /** @return la liste des chambres libres (sans occupant) */
    List<Chambre> getChambresNonOccupees();

    /**
     * Lit une chambre en <b>verrouillant</b> sa ligne jusqu'à la fin de la transaction ({@code SELECT ... FOR UPDATE}) :
     * deux élèves ne peuvent pas obtenir la même chambre en même temps. À appeler dans une transaction.
     * @param no numéro de la chambre
     * @return la chambre, ou null si elle n'existe pas
     */
    Chambre getChambreByNoPourMiseAJour(int no);
}
