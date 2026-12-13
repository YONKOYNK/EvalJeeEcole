package com.crea.jee.metier;

import java.sql.Date;
import java.util.List;

import javax.servlet.http.HttpServletRequest;

import com.crea.jee.dao.DAOFactory;
import com.crea.jee.dao.EmpruntDAO;
import com.crea.jee.dao.LivreDAO;
import com.crea.jee.models.Livre;

/**
 * Traitement métier des actions sur les livres : liste, recherche, ajout, modification
 * (titre, emprunt, retour) et suppression.
 */
public class LivreMetier extends Metier {

	private static final String PAGE_LISTE = VUES + "livres.jsp";
	private static final String PAGE_FORMULAIRE = VUES + "livre-form.jsp";
	private static final String PAGE_FICHE = VUES + "livre-detail.jsp";

	/** Affiche tous les livres. */
	public static String processGetAll(HttpServletRequest request) {
		if (!ouvrir(request)) {
			return PAGE_ERREUR;
		}
		try {
			return liste(request);
		} finally {
			fermer();
		}
	}

	/** Affiche les livres disponibles (non empruntés). */
	public static String processGetDispo(HttpServletRequest request) {
		if (!ouvrir(request)) {
			return PAGE_ERREUR;
		}
		try {
			request.setAttribute("livres", DAOFactory.getLivreDAO().getLivresDisponibles());
			request.setAttribute("titre", "Livres disponibles");
			return PAGE_LISTE;
		} finally {
			fermer();
		}
	}

	/** Affiche les livres empruntés par l'élève {@code numelev}. */
	public static String processGetByEleve(HttpServletRequest request) {
		if (!ouvrir(request)) {
			return PAGE_ERREUR;
		}
		try {
			String num = Saisie.texte(request.getParameter("numelev"));
			if (num == null) {
				erreur(request, "Saisissez le numéro d'un élève.");
				return liste(request);
			}
			List<Livre> livres = DAOFactory.getLivreDAO().getLivresPretes(num);
			request.setAttribute("livres", livres);
			request.setAttribute("titre", "Livres empruntés par « " + num + " » : " + livres.size() + " résultat(s)");
			return PAGE_LISTE;
		} finally {
			fermer();
		}
	}

	/** Recherche un livre par sa cote ({@code cotelivre}) et affiche sa fiche. */
	public static String processGetByCote(HttpServletRequest request) {
		if (!ouvrir(request)) {
			return PAGE_ERREUR;
		}
		try {
			String cote = Saisie.texte(request.getParameter("cotelivre"));
			if (cote == null) {
				erreur(request, "Saisissez la cote d'un livre.");
				return liste(request);
			}
			return fiche(request, cote);
		} finally {
			fermer();
		}
	}

	/** Affiche le formulaire d'ajout. */
	public static String processFormAdd(HttpServletRequest request) {
		request.setAttribute("modeAjout", Boolean.TRUE);
		return PAGE_FORMULAIRE;
	}

	/** Ajoute un livre disponible : {@code cotelivre} et {@code titrelivre}. */
	public static String processAdd(HttpServletRequest request) {
		String cote = Saisie.texte(request.getParameter("cotelivre"));
		String titre = Saisie.texte(request.getParameter("titrelivre"));

		request.setAttribute("modeAjout", Boolean.TRUE);
		request.setAttribute("livre", new Livre(cote, null, titre, null));

		if (cote == null || cote.length() > 100) {
			erreur(request, "La cote est obligatoire (100 caractères maximum).");
			return PAGE_FORMULAIRE;
		}
		if (titre == null || titre.length() > 100) {
			erreur(request, "Le titre est obligatoire (100 caractères maximum).");
			return PAGE_FORMULAIRE;
		}
		if (!ouvrir(request)) {
			return PAGE_ERREUR;
		}
		try {
			LivreDAO dao = DAOFactory.getLivreDAO();
			if (dao.getLivreByCote(cote) != null) {
				erreur(request, "Un livre avec la cote « " + cote + " » existe déjà.");
				return PAGE_FORMULAIRE;
			}
			dao.addLivre(new Livre(cote, null, titre, null));
			if (dao.getLivreByCote(cote) == null) {
				erreur(request, "L'ajout a échoué (voir la console du serveur).");
				return PAGE_FORMULAIRE;
			}
			request.removeAttribute("modeAjout");
			succes(request, "Le livre « " + titre + " » a bien été ajouté.");
			return rediriger("getlivrebycote", "cotelivre", cote);
		} finally {
			fermer();
		}
	}

	/** Affiche le formulaire de modification du livre {@code cotelivre}. */
	public static String processFormUpdate(HttpServletRequest request) {
		if (!ouvrir(request)) {
			return PAGE_ERREUR;
		}
		try {
			String cote = Saisie.texte(request.getParameter("cotelivre"));
			Livre livre = cote == null ? null : DAOFactory.getLivreDAO().getLivreByCote(cote);
			if (livre == null) {
				erreur(request, "Ce livre est introuvable.");
				return liste(request);
			}
			request.setAttribute("livre", livre);
			request.setAttribute("eleves", DAOFactory.getEleveDAO().getAllEleves());
			return PAGE_FORMULAIRE;
		} finally {
			fermer();
		}
	}

	/**
	 * Modifie le titre et l'emprunteur du livre {@code cotelivre}.
	 * Un emprunteur vide signifie que le livre est rendu. La date de prêt est mise à jour avec l'emprunteur.
	 */
	public static String processUpdate(HttpServletRequest request) {
		String cote = Saisie.texte(request.getParameter("cotelivre"));
		String titre = Saisie.texte(request.getParameter("titrelivre"));
		String emprunteur = Saisie.texte(request.getParameter("emprunteur"));

		if (!ouvrir(request)) {
			return PAGE_ERREUR;
		}
		try {
			LivreDAO dao = DAOFactory.getLivreDAO();
			Livre ancien = cote == null ? null : dao.getLivreByCote(cote);
			if (ancien == null) {
				erreur(request, "Ce livre est introuvable.");
				return liste(request);
			}
			// en cas d'erreur, on remet ce que l'utilisateur a saisi
			request.setAttribute("livre", new Livre(cote, emprunteur, titre, ancien.getDatePret()));
			request.setAttribute("eleves", DAOFactory.getEleveDAO().getAllEleves());

			if (titre == null || titre.length() > 100) {
				erreur(request, "Le titre est obligatoire (100 caractères maximum).");
				return PAGE_FORMULAIRE;
			}
			if (emprunteur != null && DAOFactory.getEleveDAO().getEleveByNum(emprunteur) == null) {
				erreur(request, "L'élève « " + emprunteur + " » n'existe pas.");
				return PAGE_FORMULAIRE;
			}

			// titre et emprunt enregistrés ensemble (transaction) ; ici l'administrateur peut
			// réattribuer directement un livre emprunté à un autre élève (remplacer = true)
			enTransaction(() -> {
				dao.updateTitre(cote, titre);
				changerEmprunteur(cote, emprunteur, true);
			});
			succes(request, "Le livre « " + titre + " » a bien été modifié.");
			return rediriger("getlivrebycote", "cotelivre", cote);
		} finally {
			fermer();
		}
	}

	/** Supprime le livre {@code cotelivre}. */
	public static String processDelete(HttpServletRequest request) {
		if (!ouvrir(request)) {
			return PAGE_ERREUR;
		}
		try {
			String cote = Saisie.texte(request.getParameter("cotelivre"));
			LivreDAO dao = DAOFactory.getLivreDAO();
			if (cote == null || dao.getLivreByCote(cote) == null) {
				erreur(request, "Ce livre est introuvable.");
				return liste(request);
			}
			dao.deleteLivre(cote);
			succes(request, "Le livre a bien été supprimé.");
			return rediriger("getallLivres");
		} finally {
			fermer();
		}
	}

	/**
	 * Prête le livre {@code cotelivre} à l'élève {@code numelev} (bouton « Prêter » de la fiche de l'élève).
	 * Refusé si le livre est déjà emprunté. Paramètre {@code retour=eleve} : revenir à la fiche de l'élève.
	 */
	public static String processEmprunter(HttpServletRequest request) {
		String cote = Saisie.texte(request.getParameter("cotelivre"));
		String num = Saisie.texte(request.getParameter("numelev"));
		if (!ouvrir(request)) {
			return PAGE_ERREUR;
		}
		try {
			if (cote == null || num == null) {
				erreur(request, "Choisissez un livre et un élève.");
			} else if (DAOFactory.getEleveDAO().getEleveByNum(num) == null) {
				erreur(request, "L'élève « " + num + " » n'existe pas.");
			} else {
				try {
					enTransaction(() -> changerEmprunteur(cote, num, false));
					succes(request, "Le livre « " + cote + " » est prêté à " + num + ".");
				} catch (RegleMetierException e) {
					erreur(request, e.getMessage());
				}
			}
			return retour(request, cote, num);
		} finally {
			fermer();
		}
	}

	/** Enregistre le retour du livre {@code cotelivre}. Paramètre {@code retour=eleve} : revenir à la fiche de l'élève. */
	public static String processRendre(HttpServletRequest request) {
		String cote = Saisie.texte(request.getParameter("cotelivre"));
		String num = Saisie.texte(request.getParameter("numelev"));
		if (!ouvrir(request)) {
			return PAGE_ERREUR;
		}
		try {
			try {
				enTransaction(() -> changerEmprunteur(cote, null, true));
				succes(request, "Le livre « " + cote + " » a été rendu.");
			} catch (RegleMetierException e) {
				erreur(request, e.getMessage());
			}
			return retour(request, cote, num);
		} finally {
			fermer();
		}
	}

	/**
	 * Change l'emprunteur d'un livre <b>et met à jour l'historique</b> : c'est la seule méthode qui prête ou rend un livre.
	 * <ol>
	 *   <li>le livre est lu en verrouillant sa ligne ({@code SELECT ... FOR UPDATE}) : deux prêts simultanés
	 *       du même livre sont traités l'un après l'autre ;</li>
	 *   <li>s'il était emprunté, l'emprunt en cours est clôturé dans l'historique (date de retour) ;</li>
	 *   <li>le livre reçoit le nouvel emprunteur et la date du jour (ou plus rien pour un retour) ;</li>
	 *   <li>un nouvel emprunt est ouvert dans l'historique.</li>
	 * </ol>
	 * Doit être appelée dans une transaction ({@link #enTransaction}) : une {@link RegleMetierException} l'annule.
	 *
	 * @param cote      cote du livre
	 * @param nouveau   numéro du nouvel emprunteur, ou null pour un retour
	 * @param remplacer false pour refuser le prêt d'un livre déjà emprunté par un autre élève
	 */
	static void changerEmprunteur(String cote, String nouveau, boolean remplacer) {
		LivreDAO livreDAO = DAOFactory.getLivreDAO();
		Livre livre = cote == null ? null : livreDAO.getLivreByCotePourMiseAJour(cote);
		if (livre == null) {
			throw new RegleMetierException("Ce livre est introuvable.");
		}
		String ancien = livre.getNum();
		if (nouveau == null ? ancien == null : nouveau.equals(ancien)) {
			if (nouveau == null) {
				throw new RegleMetierException("Le livre « " + cote + " » n'est pas emprunté.");
			}
			return; // rien ne change
		}
		if (ancien != null && nouveau != null && !remplacer) {
			throw new RegleMetierException("Le livre « " + cote + " » est déjà emprunté par " + ancien
					+ " : il doit d'abord être rendu.");
		}
		EmpruntDAO empruntDAO = DAOFactory.getEmpruntDAO();
		if (ancien != null) {
			empruntDAO.cloturerEmprunt(cote);
		}
		livreDAO.updatePret(cote, nouveau, nouveau == null ? null : new Date(System.currentTimeMillis()));
		if (nouveau != null) {
			empruntDAO.ouvrirEmprunt(cote, nouveau);
		}
	}

	// --- méthodes privées (la connexion doit être ouverte) ---

	// après un prêt ou un retour : fiche de l'élève (retour=eleve) ou fiche du livre
	private static String retour(HttpServletRequest request, String cote, String num) {
		if ("eleve".equals(request.getParameter("retour")) && num != null) {
			return rediriger("getelevebynum", "numelev", num);
		}
		return cote == null ? rediriger("getallLivres") : rediriger("getlivrebycote", "cotelivre", cote);
	}

	private static String liste(HttpServletRequest request) {
		request.setAttribute("livres", DAOFactory.getLivreDAO().getAllLivres());
		request.setAttribute("titre", "Tous les livres");
		return PAGE_LISTE;
	}

	private static String fiche(HttpServletRequest request, String cote) {
		Livre livre = DAOFactory.getLivreDAO().getLivreByCote(cote);
		if (livre == null) {
			erreur(request, "Le livre « " + cote + " » est introuvable.");
			return liste(request);
		}
		request.setAttribute("livre", livre);
		if (livre.getNum() != null) {
			request.setAttribute("emprunteur", DAOFactory.getEleveDAO().getEleveByNum(livre.getNum()));
		}
		request.setAttribute("historique", DAOFactory.getEmpruntDAO().getHistoriqueLivre(cote));
		request.setAttribute("eleves", DAOFactory.getEleveDAO().getAllEleves());
		return PAGE_FICHE;
	}
}
