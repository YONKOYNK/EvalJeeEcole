package com.crea.jee.dao;

import com.crea.jee.models.Livre;
import java.sql.Date;
import java.util.List;

/**
 * DAO (Data Access Object) de la table "livre".
 * Gère les livres de la bibliothèque et leurs emprunts.
 * <p>
 * Interface : la couche métier ne dépend que de ce contrat. L'implémentation JDBC est
 * {@link com.crea.jee.dao.jdbc.LivreDAOJdbc} ; on l'obtient par {@link DAOFactory#getLivreDAO()}.
 * Toutes les méthodes lèvent une {@link DAOException} si la requête SQL échoue.
 */
public interface LivreDAO {

    /**
     * Ajoute un nouveau livre en base.
     * @param l le livre à insérer (num peut être null si le livre n'est pas emprunté)
     */
    void addLivre(Livre l);

    /**
     * Recherche un livre par sa cote.
     * @param cote cote du livre
     * @return le livre trouvé, ou null s'il n'existe pas
     */
    Livre getLivreByCote(String cote);

    /**
     * @param num numéro de l'élève
     * @return la liste des livres empruntés par cet élève
     */
    List<Livre> getLivresPretes(String num);

    /** @return la liste des livres disponibles (non empruntés) */
    List<Livre> getLivresDisponibles();

    /** @return la liste de tous les livres */
    List<Livre> getAllLivres();

    /**
     * Supprime un livre.
     * @param cote cote du livre à supprimer
     */
    void deleteLivre(String cote);

    /**
     * Change l'emprunteur d'un livre.
     * @param cote cote du livre
     * @param num numéro du nouvel emprunteur (null pour rendre le livre disponible)
     */
    void updateEmprunteur(String cote, String num);

    /**
     * Modifie le titre d'un livre.
     * @param cote cote du livre
     * @param titre nouveau titre
     */
    void updateTitre(String cote, String titre);

    /**
     * Lit un livre en <b>verrouillant</b> sa ligne jusqu'à la fin de la transaction ({@code SELECT ... FOR UPDATE}).
     * Deux emprunts simultanés du même livre sont ainsi traités l'un après l'autre : le second voit que
     * le livre est déjà emprunté. À appeler dans une transaction (Metier.enTransaction).
     * @param cote cote du livre
     * @return le livre, ou null s'il n'existe pas
     */
    Livre getLivreByCotePourMiseAJour(String cote);

    /**
     * Enregistre un emprunt ou un retour : l'emprunteur et la date de prêt changent ensemble.
     * @param cote cote du livre
     * @param num numéro de l'élève emprunteur, ou null pour un retour
     * @param datePret date du prêt, ou null pour un retour
     */
    void updatePret(String cote, String num, Date datePret);
}
