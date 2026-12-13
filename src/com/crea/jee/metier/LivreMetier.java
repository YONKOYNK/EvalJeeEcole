package com.crea.jee.metier;

import java.sql.Date;
import java.util.List;

import javax.servlet.http.HttpServletRequest;

import com.crea.jee.dao.EleveDAO;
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
			request.setAttribute("livres", new LivreDAO().getLivresDisponibles());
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
			List<Livre> livres = new LivreDAO().getLivresPretes(num);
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
			LivreDAO dao = new LivreDAO();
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
			return fiche(request, cote);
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
			Livre livre = cote == null ? null : new LivreDAO().getLivreByCote(cote);
			if (livre == null) {
				erreur(request, "Ce livre est introuvable.");
				return liste(request);
			}
			request.setAttribute("livre", livre);
			request.setAttribute("eleves", new EleveDAO().getAllEleves());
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
			LivreDAO dao = new LivreDAO();
			Livre ancien = cote == null ? null : dao.getLivreByCote(cote);
			if (ancien == null) {
				erreur(request, "Ce livre est introuvable.");
				return liste(request);
			}
			// en cas d'erreur, on remet ce que l'utilisateur a saisi
			request.setAttribute("livre", new Livre(cote, emprunteur, titre, ancien.getDatePret()));
			request.setAttribute("eleves", new EleveDAO().getAllEleves());

			if (titre == null || titre.length() > 100) {
				erreur(request, "Le titre est obligatoire (100 caractères maximum).");
				return PAGE_FORMULAIRE;
			}
			if (emprunteur != null && new EleveDAO().getEleveByNum(emprunteur) == null) {
				erreur(request, "L'élève « " + emprunteur + " » n'existe pas.");
				return PAGE_FORMULAIRE;
			}

			String ancienEmprunteur = ancien.getNum();
			boolean inchange = emprunteur == null ? ancienEmprunteur == null : emprunteur.equals(ancienEmprunteur);
			// titre et emprunt enregistrés ensemble (transaction)
			enTransaction(() -> {
				dao.updateTitre(cote, titre);
				if (!inchange) {
					// nouvel emprunt : date du jour ; retour : plus de date
					Date datePret = emprunteur == null ? null : new Date(System.currentTimeMillis());
					dao.updatePret(cote, emprunteur, datePret);
				}
			});
			succes(request, "Le livre « " + titre + " » a bien été modifié.");
			return fiche(request, cote);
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
			LivreDAO dao = new LivreDAO();
			if (cote == null || dao.getLivreByCote(cote) == null) {
				erreur(request, "Ce livre est introuvable.");
				return liste(request);
			}
			dao.deleteLivre(cote);
			if (dao.getLivreByCote(cote) != null) {
				erreur(request, "La suppression a échoué (voir la console du serveur).");
			} else {
				succes(request, "Le livre a bien été supprimé.");
			}
			return liste(request);
		} finally {
			fermer();
		}
	}

	// --- méthodes privées (la connexion doit être ouverte) ---

	private static String liste(HttpServletRequest request) {
		request.setAttribute("livres", new LivreDAO().getAllLivres());
		request.setAttribute("titre", "Tous les livres");
		return PAGE_LISTE;
	}

	private static String fiche(HttpServletRequest request, String cote) {
		Livre livre = new LivreDAO().getLivreByCote(cote);
		if (livre == null) {
			erreur(request, "Le livre « " + cote + " » est introuvable.");
			return liste(request);
		}
		request.setAttribute("livre", livre);
		if (livre.getNum() != null) {
			request.setAttribute("emprunteur", new EleveDAO().getEleveByNum(livre.getNum()));
		}
		return PAGE_FICHE;
	}
}
