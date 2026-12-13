package com.crea.jee.dao;

import com.crea.jee.dao.jdbc.ChambreDAOJdbc;
import com.crea.jee.dao.jdbc.EleveDAOJdbc;
import com.crea.jee.dao.jdbc.EmpruntDAOJdbc;
import com.crea.jee.dao.jdbc.InscritDAOJdbc;
import com.crea.jee.dao.jdbc.LivreDAOJdbc;
import com.crea.jee.dao.jdbc.StatistiquesDAOJdbc;
import com.crea.jee.dao.jdbc.UtilisateurDAOJdbc;
import com.crea.jee.dao.jdbc.UvDAOJdbc;

/**
 * Fabrique des DAO : le <b>seul</b> endroit du projet qui connaît les classes d'implémentation.
 * <p>
 * La couche métier, le Swing et les tests manipulent uniquement les interfaces ({@link EleveDAO}, {@link LivreDAO}…).
 * Pour changer de technique d'accès aux données (JPA, autre base, DAO factice pour les tests), il suffit
 * d'écrire de nouvelles implémentations et de modifier cette classe : rien d'autre ne change.
 * <p>
 * Chaque appel renvoie un nouveau DAO, attaché à la connexion du thread courant
 * ({@code DBAction.DBConnexion()} doit avoir été appelée avant, comme auparavant).
 */
public final class DAOFactory {

    private DAOFactory() {
        // classe utilitaire : pas d'instance
    }

    /** @return le DAO des élèves */
    public static EleveDAO getEleveDAO() { return new EleveDAOJdbc(); }

    /** @return le DAO des chambres */
    public static ChambreDAO getChambreDAO() { return new ChambreDAOJdbc(); }

    /** @return le DAO des livres */
    public static LivreDAO getLivreDAO() { return new LivreDAOJdbc(); }

    /** @return le DAO de l'historique des emprunts */
    public static EmpruntDAO getEmpruntDAO() { return new EmpruntDAOJdbc(); }

    /** @return le DAO des UV */
    public static UvDAO getUvDAO() { return new UvDAOJdbc(); }

    /** @return le DAO des inscriptions */
    public static InscritDAO getInscritDAO() { return new InscritDAOJdbc(); }

    /** @return le DAO des comptes de connexion */
    public static UtilisateurDAO getUtilisateurDAO() { return new UtilisateurDAOJdbc(); }

    /** @return le DAO des statistiques du tableau de bord */
    public static StatistiquesDAO getStatistiquesDAO() { return new StatistiquesDAOJdbc(); }
}
