package com.crea.jee.metier;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;

import javax.servlet.http.HttpServletRequest;

import com.crea.jee.dao.DAOException;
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

	/**
	 * Préfixe d'une réponse « redirection » : une méthode métier peut renvoyer {@code redirect:idaction=...}
	 * à la place d'un chemin de JSP (voir {@link #rediriger}).
	 */
	public static final String REDIRECTION = "redirect:";

	protected Metier() {
	}

	/**
	 * Demande au contrôleur une <b>redirection</b> vers une page de consultation (modèle Post / Redirect / Get).
	 * <p>
	 * Après un ajout, une modification ou une suppression réussis (requête POST), on ne renvoie pas la page
	 * directement : le navigateur est redirigé (HTTP 303) vers une adresse GET, par exemple la fiche de l'élève.
	 * Actualiser la page (F5) ou revenir en arrière ne renvoie donc jamais le formulaire une deuxième fois.
	 * Le message de succès est transmis à la page suivante par la session (« message flash »).
	 *
	 * @param idaction      action de consultation à afficher ensuite (ex. {@code getelevebynum})
	 * @param nomsEtValeurs paramètres de cette action, par paires : nom1, valeur1, nom2, valeur2…
	 * @return la réponse à renvoyer au contrôleur
	 */
	protected static String rediriger(String idaction, String... nomsEtValeurs) {
		StringBuilder adresse = new StringBuilder(REDIRECTION).append("idaction=").append(encoder(idaction));
		for (int i = 0; i + 1 < nomsEtValeurs.length; i += 2) {
			adresse.append('&').append(encoder(nomsEtValeurs[i])).append('=').append(encoder(nomsEtValeurs[i + 1]));
		}
		return adresse.toString();
	}

	private static String encoder(String valeur) {
		return URLEncoder.encode(valeur, StandardCharsets.UTF_8);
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

	/** Une suite de requêtes à exécuter en bloc (voir {@link #enTransaction}). */
	@FunctionalInterface
	protected interface Operation {
		/** Exécute les requêtes ; une {@link DAOException} annule toute l'opération. */
		void executer();
	}

	/**
	 * Exécute plusieurs requêtes comme <b>une seule transaction</b> : soit elles réussissent toutes
	 * ({@code commit}), soit aucune n'est enregistrée ({@code rollback}).
	 * <p>
	 * Exemple : supprimer un élève = libérer sa chambre + rendre ses livres + supprimer ses inscriptions
	 * + supprimer l'élève. Si la dernière requête échoue, les trois premières sont annulées :
	 * la base ne reste jamais dans un état « à moitié supprimé ».
	 * La connexion doit être ouverte ({@link #ouvrir}).
	 *
	 * @param operation les requêtes à exécuter
	 * @throws DAOException si une requête a échoué (la transaction a alors été annulée)
	 */
	protected static void enTransaction(Operation operation) {
		Connection connexion = DBAction.getCon();
		try {
			connexion.setAutoCommit(false); // début de la transaction
			operation.executer();
			connexion.commit();             // tout a réussi : on enregistre
		} catch (SQLException | RuntimeException e) {
			try {
				connexion.rollback();       // une requête a échoué : on annule tout
			} catch (SQLException annulation) {
				e.addSuppressed(annulation);
			}
			if (e instanceof RuntimeException r) {
				throw r;
			}
			throw new DAOException(e);
		} finally {
			try {
				connexion.setAutoCommit(true);
			} catch (SQLException ignoree) {
				// la connexion est fermée juste après par fermer()
			}
		}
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
