package com.crea.jee.metier;

import java.util.List;

import javax.servlet.http.HttpServletRequest;

import com.crea.jee.dao.DAOFactory;
import com.crea.jee.dao.InscritDAO;
import com.crea.jee.models.Inscrit;
import com.crea.jee.models.Uv;

/**
 * Traitement métier des actions sur les inscriptions (un élève inscrit à une UV, avec une note facultative).
 * Une inscription est identifiée par le couple (numéro d'élève, code d'UV).
 */
public class InscritMetier extends Metier {

	private static final String PAGE_LISTE = VUES + "inscriptions.jsp";
	private static final String PAGE_FORMULAIRE = VUES + "inscription-form.jsp";
	private static final String PAGE_NOTE = VUES + "inscription-note.jsp";

	/** Affiche toutes les inscriptions. */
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

	/** Affiche les inscriptions de l'élève {@code numelev}. */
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
			List<Inscrit> inscriptions = DAOFactory.getInscritDAO().getInscriptionsByEleve(num);
			request.setAttribute("inscriptions", inscriptions);
			request.setAttribute("titre", "Inscriptions de « " + num + " » : " + inscriptions.size() + " résultat(s)");
			return PAGE_LISTE;
		} finally {
			fermer();
		}
	}

	/** Affiche les inscriptions de l'UV {@code codeuv}. */
	public static String processGetByUv(HttpServletRequest request) {
		if (!ouvrir(request)) {
			return PAGE_ERREUR;
		}
		try {
			String code = Saisie.texte(request.getParameter("codeuv"));
			if (code == null) {
				erreur(request, "Saisissez le code d'une UV.");
				return liste(request);
			}
			List<Inscrit> inscriptions = DAOFactory.getInscritDAO().getInscriptionsByUv(code);
			request.setAttribute("inscriptions", inscriptions);
			request.setAttribute("titre", "Inscriptions à l'UV « " + code + " » : " + inscriptions.size() + " résultat(s)");
			return PAGE_LISTE;
		} finally {
			fermer();
		}
	}

	/** Affiche le formulaire d'inscription (avec la liste des élèves et des UV). */
	public static String processFormAdd(HttpServletRequest request) {
		if (!ouvrir(request)) {
			return PAGE_ERREUR;
		}
		try {
			chargerChoix(request);
			return PAGE_FORMULAIRE;
		} finally {
			fermer();
		}
	}

	/** Inscrit l'élève {@code numelev} à l'UV {@code codeuv}, avec une note {@code noteinscrit} facultative. */
	public static String processAdd(HttpServletRequest request) {
		String num = Saisie.texte(request.getParameter("numelev"));
		String code = Saisie.texte(request.getParameter("codeuv"));
		String noteTexte = Saisie.texte(request.getParameter("noteinscrit"));
		Float note = Saisie.decimal(noteTexte);

		if (!ouvrir(request)) {
			return PAGE_ERREUR;
		}
		try {
			chargerChoix(request);
			request.setAttribute("inscription", new Inscrit(code, num, note));

			String probleme = null;
			if (num == null || code == null) {
				probleme = "Choisissez un élève et une UV.";
			} else if (noteTexte != null && (note == null || note < 0 || note > 20)) {
				probleme = "La note doit être un nombre compris entre 0 et 20 (ou rester vide).";
			} else if (DAOFactory.getEleveDAO().getEleveByNum(num) == null) {
				probleme = "L'élève « " + num + " » n'existe pas.";
			} else {
				try {
					// vérifications et ajout dans une seule transaction (voir inscrire)
					enTransaction(() -> inscrire(num, code, note));
				} catch (RegleMetierException e) {
					probleme = e.getMessage();
				}
			}
			if (probleme != null) {
				erreur(request, probleme);
				// depuis la fiche de l'élève : on y revient avec le message ; sinon le formulaire est réaffiché
				return retourFicheEleve(request) ? rediriger("getelevebynum", "numelev", num) : PAGE_FORMULAIRE;
			}
			succes(request, "L'élève " + num + " a bien été inscrit à l'UV " + code + ".");
			return retourFicheEleve(request) ? rediriger("getelevebynum", "numelev", num) : rediriger("getallInscriptions");
		} finally {
			fermer();
		}
	}

	/** Affiche le formulaire de modification de la note de l'inscription ({@code numelev}, {@code codeuv}). */
	public static String processFormNote(HttpServletRequest request) {
		if (!ouvrir(request)) {
			return PAGE_ERREUR;
		}
		try {
			Inscrit inscrit = chercher(request);
			if (inscrit == null) {
				erreur(request, "Cette inscription est introuvable.");
				return liste(request);
			}
			request.setAttribute("inscription", inscrit);
			return PAGE_NOTE;
		} finally {
			fermer();
		}
	}

	/** Modifie la note de l'inscription ({@code numelev}, {@code codeuv}, {@code noteinscrit}). */
	public static String processUpdateNote(HttpServletRequest request) {
		if (!ouvrir(request)) {
			return PAGE_ERREUR;
		}
		try {
			Inscrit inscrit = chercher(request);
			if (inscrit == null) {
				erreur(request, "Cette inscription est introuvable.");
				return liste(request);
			}
			Float note = Saisie.decimal(request.getParameter("noteinscrit"));
			if (note == null || note < 0 || note > 20) {
				request.setAttribute("inscription", inscrit);
				erreur(request, "La note doit être un nombre compris entre 0 et 20.");
				return PAGE_NOTE;
			}
			DAOFactory.getInscritDAO().updateNote(inscrit.getNum(), inscrit.getCode(), note);
			succes(request, "La note de l'élève " + inscrit.getNum() + " en " + inscrit.getCode() + " est maintenant " + note + ".");
			return rediriger("getallInscriptions");
		} finally {
			fermer();
		}
	}

	/** Supprime l'inscription ({@code numelev}, {@code codeuv}). */
	public static String processDelete(HttpServletRequest request) {
		if (!ouvrir(request)) {
			return PAGE_ERREUR;
		}
		try {
			Inscrit inscrit = chercher(request);
			if (inscrit == null) {
				erreur(request, "Cette inscription est introuvable.");
				return liste(request);
			}
			InscritDAO dao = DAOFactory.getInscritDAO();
			dao.deleteInscription(inscrit.getNum(), inscrit.getCode());
			succes(request, "L'inscription de " + inscrit.getNum() + " à l'UV " + inscrit.getCode() + " a bien été supprimée.");
			return retourFicheEleve(request) ? rediriger("getelevebynum", "numelev", inscrit.getNum())
					: rediriger("getallInscriptions");
		} finally {
			fermer();
		}
	}

	// --- méthodes privées (la connexion doit être ouverte) ---

	/**
	 * Inscrit un élève à une UV, à appeler dans une transaction : l'UV est lue en verrouillant sa ligne
	 * ({@code SELECT ... FOR UPDATE}), puis on vérifie le doublon et la capacité avant d'ajouter.
	 * Deux inscriptions simultanées à la même UV sont ainsi traitées l'une après l'autre : la dernière place
	 * ne peut pas être donnée deux fois.
	 */
	private static void inscrire(String num, String code, Float note) {
		Uv uv = DAOFactory.getUvDAO().getUvByCodePourMiseAJour(code);
		if (uv == null) {
			throw new RegleMetierException("L'UV « " + code + " » n'existe pas.");
		}
		InscritDAO dao = DAOFactory.getInscritDAO();
		if (dao.getInscription(num, code) != null) {
			throw new RegleMetierException("L'élève « " + num + " » est déjà inscrit à l'UV « " + code + " ».");
		}
		if (uv.isComplete()) {
			throw new RegleMetierException("L'UV « " + code + " » est complète (capacité : " + uv.getCapacite() + " élève(s)) : inscription refusée.");
		}
		dao.addInscription(new Inscrit(code, num, note));
	}

	// le formulaire vient de la fiche de l'élève (champ caché retour=eleve)
	private static boolean retourFicheEleve(HttpServletRequest request) {
		return "eleve".equals(request.getParameter("retour"));
	}

	// retrouve l'inscription désignée par les paramètres numelev et codeuv, ou null
	private static Inscrit chercher(HttpServletRequest request) {
		String num = Saisie.texte(request.getParameter("numelev"));
		String code = Saisie.texte(request.getParameter("codeuv"));
		if (num == null || code == null) {
			return null;
		}
		return DAOFactory.getInscritDAO().getInscription(num, code);
	}

	// charge les listes des menus déroulants du formulaire
	private static void chargerChoix(HttpServletRequest request) {
		request.setAttribute("eleves", DAOFactory.getEleveDAO().getAllEleves());
		request.setAttribute("uvs", DAOFactory.getUvDAO().getAllUv());
	}

	private static String liste(HttpServletRequest request) {
		request.setAttribute("inscriptions", DAOFactory.getInscritDAO().getAllInscriptions());
		request.setAttribute("titre", "Toutes les inscriptions");
		return PAGE_LISTE;
	}
}
