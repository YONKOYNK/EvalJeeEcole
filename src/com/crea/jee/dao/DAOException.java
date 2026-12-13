package com.crea.jee.dao;

/**
 * Erreur d'accès à la base de données, levée par les DAO à la place d'un simple affichage dans la console.
 * <p>
 * C'est une exception non vérifiée (elle hérite de {@link RuntimeException}) : elle remonte jusqu'à la couche
 * métier, ce qui permet d'<b>annuler une transaction</b> dès qu'une de ses requêtes échoue
 * (voir {@code Metier.enTransaction}), puis jusqu'au contrôleur qui affiche un message d'erreur.
 */
public class DAOException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    /**
     * @param message description de l'erreur
     * @param cause exception SQL d'origine
     */
    public DAOException(String message, Throwable cause) { super(message, cause); }

    /** @param cause exception SQL d'origine (son message est repris) */
    public DAOException(Throwable cause) { super("Erreur SQL : " + cause.getMessage(), cause); }
}
