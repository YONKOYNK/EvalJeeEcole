package com.crea.jee.metier;

import com.crea.jee.models.Utilisateur;

/**
 * Règles d'accès aux actions du contrôleur, selon le rôle de l'utilisateur connecté.
 * <p>
 * <b>Une seule règle, utilisée à deux endroits</b> :
 * <ul>
 *   <li>côté serveur, par {@link com.crea.jee.controleur.ControleurPrincipal} : une action interdite
 *       renvoie une erreur 403, même si quelqu'un tape l'adresse à la main ;</li>
 *   <li>côté vues, par les balises {@code app:lien} et {@code app:bouton} (fonction EL
 *       {@code droits:autorise}, déclarée dans {@code WEB-INF/droits.tld}) : les boutons
 *       interdits ne sont pas affichés.</li>
 * </ul>
 * Les actions dont le nom commence par {@code form}, {@code add}, {@code update}, {@code delete}
 * ou {@code admin} sont réservées à l'administrateur ; l'utilisateur standard peut tout consulter.
 */
public final class Droits {

	private static final String[] PREFIXES_ADMIN = { "form", "add", "update", "delete", "admin" };
	private static final String[] PREFIXES_MODIFICATION = { "add", "update", "delete" };

	private Droits() {
	}

	/**
	 * @param idaction nom de l'action
	 * @return true si l'action est réservée à l'administrateur
	 */
	public static boolean reserveeAdmin(String idaction) {
		return commencePar(idaction, PREFIXES_ADMIN);
	}

	/**
	 * @param idaction nom de l'action
	 * @return true si l'action modifie la base : elle doit alors arriver par un formulaire (POST)
	 */
	public static boolean modifieDonnees(String idaction) {
		return commencePar(idaction, PREFIXES_MODIFICATION);
	}

	/**
	 * Indique si un utilisateur a le droit d'exécuter une action.
	 *
	 * @param utilisateur utilisateur connecté (null si personne n'est connecté)
	 * @param idaction    nom de l'action
	 * @return true si l'action est autorisée
	 */
	public static boolean autorise(Utilisateur utilisateur, String idaction) {
		if (utilisateur == null) {
			return false;
		}
		return utilisateur.isAdmin() || !reserveeAdmin(idaction);
	}

	private static boolean commencePar(String idaction, String[] prefixes) {
		if (idaction == null) {
			return false;
		}
		for (String prefixe : prefixes) {
			if (idaction.startsWith(prefixe)) {
				return true;
			}
		}
		return false;
	}
}
