package com.crea.jee.metier;

import java.util.Map;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import com.crea.jee.controleur.ConnexionControleur;
import com.crea.jee.dao.StatistiquesDAO;
import com.crea.jee.dao.UtilisateurDAO;
import com.crea.jee.models.Utilisateur;
import com.crea.jee.utils.MotDePasse;

/**
 * Traitement des actions de l'espace administrateur : tableau de bord et gestion des comptes.
 * <p>
 * Toutes ces actions commencent par {@code admin}, {@code add}, {@code update} ou {@code delete} :
 * le contrôleur les refuse donc (erreur 403) à un utilisateur qui n'est pas administrateur (voir {@link Droits}).
 */
public class AdminMetier extends Metier {

	private static final String PAGE_TABLEAU_DE_BORD = VUES + "admin-tableau.jsp";
	private static final String PAGE_COMPTES = VUES + "admin-comptes.jsp";
	private static final int NB_MEILLEURS_ELEVES = 5;
	private static final int LONGUEUR_MIN_MOT_DE_PASSE = 8;

	private AdminMetier() {
	}

	/** Affiche le tableau de bord : chiffres clés, résultats par UV, meilleurs élèves, emprunts en retard. */
	public static String processTableauDeBord(HttpServletRequest request) {
		if (!ouvrir(request)) {
			return PAGE_ERREUR;
		}
		try {
			StatistiquesDAO dao = new StatistiquesDAO();
			Map<String, Object> chiffres = dao.getChiffresCles();
			request.setAttribute("chiffres", chiffres);
			request.setAttribute("tauxOccupation", pourcentage(chiffres.get("nbChambresOccupees"), chiffres.get("nbChambres")));
			request.setAttribute("tauxEmprunt", pourcentage(chiffres.get("nbLivresEmpruntes"), chiffres.get("nbLivres")));
			request.setAttribute("resultatsUv", dao.getResultatsParUv());
			request.setAttribute("meilleursEleves", dao.getMeilleursEleves(NB_MEILLEURS_ELEVES));
			request.setAttribute("retards", dao.getEmpruntsEnRetard());
			request.setAttribute("joursAvantRetard", StatistiquesDAO.JOURS_AVANT_RETARD);
			return PAGE_TABLEAU_DE_BORD;
		} finally {
			fermer();
		}
	}

	/** Affiche la liste des comptes et le formulaire de création. */
	public static String processComptes(HttpServletRequest request) {
		if (!ouvrir(request)) {
			return PAGE_ERREUR;
		}
		try {
			return comptes(request);
		} finally {
			fermer();
		}
	}

	/** Crée un compte : {@code login}, {@code motdepasse}, {@code role}. */
	public static String processAddCompte(HttpServletRequest request) {
		String login = Saisie.texte(request.getParameter("login"));
		String motDePasse = request.getParameter("motdepasse");
		Utilisateur.Role role = lireRole(request.getParameter("role"));
		request.setAttribute("nouveauLogin", login);

		if (!ouvrir(request)) {
			return PAGE_ERREUR;
		}
		try {
			if (login == null || !login.matches("[A-Za-z0-9._-]{3,50}")) {
				erreur(request, "L'identifiant doit faire 3 à 50 caractères : lettres sans accent, chiffres, point, tiret ou soulignement.");
				return comptes(request);
			}
			String probleme = verifierMotDePasse(motDePasse);
			if (probleme != null) {
				erreur(request, probleme);
				return comptes(request);
			}
			if (role == null) {
				erreur(request, "Choisissez un rôle.");
				return comptes(request);
			}
			UtilisateurDAO dao = new UtilisateurDAO();
			if (dao.getUtilisateurByLogin(login) != null) {
				erreur(request, "Le compte « " + login + " » existe déjà.");
				return comptes(request);
			}
			dao.addUtilisateur(new Utilisateur(login, MotDePasse.hacher(motDePasse), role));
			if (dao.getUtilisateurByLogin(login) == null) {
				erreur(request, "La création a échoué (voir la console du serveur).");
				return comptes(request);
			}
			request.removeAttribute("nouveauLogin");
			succes(request, "Le compte « " + login + " » a été créé.");
			return comptes(request);
		} finally {
			fermer();
		}
	}

	/** Change le rôle du compte {@code login} en {@code role}. On ne peut pas changer son propre rôle. */
	public static String processUpdateRole(HttpServletRequest request) {
		if (!ouvrir(request)) {
			return PAGE_ERREUR;
		}
		try {
			String login = Saisie.texte(request.getParameter("login"));
			Utilisateur.Role role = lireRole(request.getParameter("role"));
			UtilisateurDAO dao = new UtilisateurDAO();
			Utilisateur compte = login == null ? null : dao.getUtilisateurByLogin(login);
			if (compte == null || role == null) {
				erreur(request, "Ce compte est introuvable.");
				return comptes(request);
			}
			// règle de sécurité : l'administrateur connecté ne peut pas se retirer ses propres droits,
			// il reste donc toujours au moins un administrateur
			if (login.equals(loginConnecte(request))) {
				erreur(request, "Vous ne pouvez pas changer votre propre rôle.");
				return comptes(request);
			}
			dao.updateRole(login, role);
			succes(request, "Le compte « " + login + " » a maintenant le rôle " + role.name() + ". "
					+ "Le changement s'applique à sa prochaine connexion.");
			return comptes(request);
		} finally {
			fermer();
		}
	}

	/** Remplace le mot de passe du compte {@code login} par {@code motdepasse}. */
	public static String processUpdateMotDePasse(HttpServletRequest request) {
		if (!ouvrir(request)) {
			return PAGE_ERREUR;
		}
		try {
			String login = Saisie.texte(request.getParameter("login"));
			String motDePasse = request.getParameter("motdepasse");
			UtilisateurDAO dao = new UtilisateurDAO();
			if (login == null || dao.getUtilisateurByLogin(login) == null) {
				erreur(request, "Ce compte est introuvable.");
				return comptes(request);
			}
			String probleme = verifierMotDePasse(motDePasse);
			if (probleme != null) {
				erreur(request, probleme);
				return comptes(request);
			}
			dao.updateMotDePasse(login, MotDePasse.hacher(motDePasse));
			succes(request, "Le mot de passe du compte « " + login + " » a été changé.");
			return comptes(request);
		} finally {
			fermer();
		}
	}

	/** Supprime le compte {@code login}. On ne peut pas supprimer son propre compte. */
	public static String processDeleteCompte(HttpServletRequest request) {
		if (!ouvrir(request)) {
			return PAGE_ERREUR;
		}
		try {
			String login = Saisie.texte(request.getParameter("login"));
			UtilisateurDAO dao = new UtilisateurDAO();
			if (login == null || dao.getUtilisateurByLogin(login) == null) {
				erreur(request, "Ce compte est introuvable.");
				return comptes(request);
			}
			if (login.equals(loginConnecte(request))) {
				erreur(request, "Vous ne pouvez pas supprimer votre propre compte.");
				return comptes(request);
			}
			dao.deleteUtilisateur(login);
			if (dao.getUtilisateurByLogin(login) != null) {
				erreur(request, "La suppression a échoué (voir la console du serveur).");
			} else {
				succes(request, "Le compte « " + login + " » a été supprimé.");
			}
			return comptes(request);
		} finally {
			fermer();
		}
	}

	// --- méthodes privées ---

	// liste des comptes (la connexion doit être ouverte)
	private static String comptes(HttpServletRequest request) {
		request.setAttribute("comptes", new UtilisateurDAO().getAllUtilisateurs());
		request.setAttribute("roles", Utilisateur.Role.values());
		return PAGE_COMPTES;
	}

	private static String verifierMotDePasse(String motDePasse) {
		if (motDePasse == null || motDePasse.length() < LONGUEUR_MIN_MOT_DE_PASSE) {
			return "Le mot de passe doit faire au moins " + LONGUEUR_MIN_MOT_DE_PASSE + " caractères.";
		}
		if (motDePasse.length() > 100) {
			return "Le mot de passe ne doit pas dépasser 100 caractères.";
		}
		return null;
	}

	private static Utilisateur.Role lireRole(String valeur) {
		try {
			return valeur == null ? null : Utilisateur.Role.valueOf(valeur);
		} catch (IllegalArgumentException e) {
			return null;
		}
	}

	private static String loginConnecte(HttpServletRequest request) {
		HttpSession session = request.getSession(false);
		Object utilisateur = session == null ? null : session.getAttribute(ConnexionControleur.SESSION_UTILISATEUR);
		return utilisateur instanceof Utilisateur u ? u.getLogin() : null;
	}

	// part / total en pourcentage entier (0 si le total est nul)
	private static int pourcentage(Object part, Object total) {
		double p = part instanceof Number n ? n.doubleValue() : 0;
		double t = total instanceof Number n ? n.doubleValue() : 0;
		return t == 0 ? 0 : (int) Math.round(100 * p / t);
	}
}
