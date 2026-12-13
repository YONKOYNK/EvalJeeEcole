package com.crea.jee.metier;

import com.crea.jee.dao.DAOFactory;
import com.crea.jee.models.Utilisateur;
import com.crea.jee.utils.DBAction;
import com.crea.jee.utils.MotDePasse;

/**
 * Service d'authentification : vérifie un identifiant et un mot de passe.
 * <p>
 * Cette classe ne connaît ni la session ni les cookies : c'est le contrôleur
 * {@link com.crea.jee.controleur.ConnexionControleur} qui s'en charge.
 */
public class ConnexionMetier extends Metier {

	/** Issue d'une tentative de connexion. */
	public enum Resultat { REUSSIE, REFUSEE, BASE_INACCESSIBLE }

	/**
	 * Réponse de {@link #authentifier} : l'issue, et l'utilisateur connecté quand elle est {@code REUSSIE}.
	 *
	 * @param resultat    issue de la tentative
	 * @param utilisateur compte connecté (sans empreinte de mot de passe), ou null
	 */
	public record Authentification(Resultat resultat, Utilisateur utilisateur) {
	}

	// empreinte factice, vérifiée quand le login n'existe pas : la réponse prend alors le même temps
	// que pour un mauvais mot de passe, et ne révèle pas quels identifiants existent
	private static final String EMPREINTE_FACTICE = MotDePasse.hacher("compte-inexistant");

	private ConnexionMetier() {
	}

	/**
	 * Vérifie les identifiants saisis.
	 *
	 * @param login      identifiant saisi (déjà nettoyé)
	 * @param motDePasse mot de passe saisi
	 * @return l'issue de la tentative et, en cas de succès, l'utilisateur connecté
	 */
	public static Authentification authentifier(String login, String motDePasse) {
		if (DBAction.DBConnexion() != null) {
			return new Authentification(Resultat.BASE_INACCESSIBLE, null);
		}
		try {
			Utilisateur compte = DAOFactory.getUtilisateurDAO().getUtilisateurByLogin(login);
			if (compte == null) {
				MotDePasse.verifier(motDePasse, EMPREINTE_FACTICE);
				return new Authentification(Resultat.REFUSEE, null);
			}
			if (!MotDePasse.verifier(motDePasse, compte.getMotDePasse())) {
				return new Authentification(Resultat.REFUSEE, null);
			}
			// l'objet rangé en session ne garde jamais l'empreinte du mot de passe
			Utilisateur connecte = new Utilisateur(compte.getLogin(), null, compte.getRole());
			return new Authentification(Resultat.REUSSIE, connecte);
		} finally {
			fermer();
		}
	}
}
