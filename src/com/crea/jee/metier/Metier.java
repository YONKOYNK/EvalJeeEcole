package com.crea.jee.metier;

import javax.servlet.http.HttpServletRequest;

import com.crea.jee.utils.DBAction;

/**
 * Outils communs à toutes les classes métier : chemins des pages, messages et connexion à la base.
 * <p>
 * Les pages JSP sont rangées dans {@code WEB-INF/vues} : on ne peut pas les ouvrir directement
 * depuis le navigateur, il faut passer par le contrôleur.
 */
public class Metier {

	/** Dossier des vues JSP (inaccessible directement depuis le navigateur). */
	public static final String VUES = "/WEB-INF/vues/";
	/** Page affichée quand la base de données ne répond pas ou que l'action est inconnue. */
	public static final String PAGE_ERREUR = VUES + "erreur.jsp";

	protected Metier() {
	}

	/**
	 * Ouvre la connexion à la base pour la requête en cours.
	 * Si la base ne répond pas, un message d'erreur est placé dans la requête.
	 *
	 * @param request requête HTTP courante
	 * @return true si la connexion est ouverte, false sinon
	 */
	protected static boolean ouvrir(HttpServletRequest request) {
		if (DBAction.DBConnexion() != null) {
			request.setAttribute("erreur", "La base de données est inaccessible. Vérifiez que MySQL est démarré.");
			return false;
		}
		return true;
	}

	/** Ferme la connexion de la requête en cours (à appeler dans un bloc {@code finally}). */
	protected static void fermer() {
		DBAction.DBClose();
	}

	/**
	 * Place un message de succès, affiché en vert en haut de la page.
	 *
	 * @param request requête HTTP courante
	 * @param message texte à afficher
	 */
	protected static void succes(HttpServletRequest request, String message) {
		request.setAttribute("message", message);
	}

	/**
	 * Place un message d'erreur, affiché en rouge en haut de la page.
	 *
	 * @param request requête HTTP courante
	 * @param message texte à afficher
	 */
	protected static void erreur(HttpServletRequest request, String message) {
		request.setAttribute("erreur", message);
	}
}
