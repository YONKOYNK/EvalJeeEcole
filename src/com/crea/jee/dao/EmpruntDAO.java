package com.crea.jee.dao;

import com.crea.jee.models.Emprunt;
import java.util.List;

/**
 * DAO (Data Access Object) de la table "emprunt" : historique des emprunts de livres.
 * <p>
 * La table {@code livre} ne garde que l'emprunt en cours ; chaque emprunt (et son retour) est aussi
 * enregistré ici, ce qui permet d'afficher l'historique d'un livre ou d'un élève.
 * <p>
 * Interface : la couche métier ne dépend que de ce contrat. L'implémentation JDBC est
 * {@link com.crea.jee.dao.jdbc.EmpruntDAOJdbc} ; on l'obtient par {@link DAOFactory#getEmpruntDAO()}.
 * Toutes les méthodes lèvent une {@link DAOException} si la requête SQL échoue.
 */
public interface EmpruntDAO {

    /**
     * Enregistre le début d'un emprunt (date et heure actuelles).
     * @param cote cote du livre
     * @param num numéro de l'élève
     */
    void ouvrirEmprunt(String cote, String num);

    /**
     * Enregistre le retour du livre : l'emprunt en cours reçoit la date et l'heure actuelles.
     * @param cote cote du livre
     */
    void cloturerEmprunt(String cote);

    /**
     * @param cote cote du livre
     * @return tous les emprunts de ce livre, du plus récent au plus ancien
     */
    List<Emprunt> getHistoriqueLivre(String cote);

    /**
     * @param num numéro de l'élève
     * @return tous les emprunts de cet élève, du plus récent au plus ancien
     */
    List<Emprunt> getHistoriqueEleve(String num);
}
