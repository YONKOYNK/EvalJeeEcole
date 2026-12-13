package com.crea.jee.metier;

import java.util.List;

import javax.servlet.http.HttpServletRequest;

import com.crea.jee.dao.EleveDAO;
import com.crea.jee.dao.InscritDAO;
import com.crea.jee.dao.UvDAO;
import com.crea.jee.models.Inscrit;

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
			List<Inscrit> inscriptions = new InscritDAO().getInscriptionsByEleve(num);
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
			List<Inscrit> inscriptions = new InscritDAO().getInscriptionsByUv(code);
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

			if (num == null || code == null) {
				erreur(request, "Choisissez un élève et une UV.");
				return PAGE_FORMULAIRE;
			}
			if (noteTexte != null && (note == null || note < 0 || note > 20)) {
				erreur(request, "La note doit être un nombre compris entre 0 et 20 (ou rester vide).");
				return PAGE_FORMULAIRE;
			}
			if (new EleveDAO().getEleveByNum(num) == null) {
				erreur(request, "L'élève « " + num + " » n'existe pas.");
				return PAGE_FORMULAIRE;
			}
			if (new UvDAO().getUvByCode(code) == null) {
				erreur(request, "L'UV « " + code + " » n'existe pas.");
				return PAGE_FORMULAIRE;
			}
			InscritDAO dao = new InscritDAO();
			if (dao.getInscription(num, code) != null) {
				erreur(request, "L'élève « " + num + " » est déjà inscrit à l'UV « " + code + " ».");
				return PAGE_FORMULAIRE;
			}
			dao.addInscription(new Inscrit(code, num, note));
			if (dao.getInscription(num, code) == null) {
				erreur(request, "L'inscription a échoué (voir la console du serveur).");
				return PAGE_FORMULAIRE;
			}
			succes(request, "L'élève " + num + " a bien été inscrit à l'UV " + code + ".");
			return liste(request);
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
			new InscritDAO().updateNote(inscrit.getNum(), inscrit.getCode(), note);
			succes(request, "La note de l'élève " + inscrit.getNum() + " en " + inscrit.getCode() + " est maintenant " + note + ".");
			return liste(request);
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
			InscritDAO dao = new InscritDAO();
			dao.deleteInscription(inscrit.getNum(), inscrit.getCode());
			if (dao.getInscription(inscrit.getNum(), inscrit.getCode()) != null) {
				erreur(request, "La suppression a échoué (voir la console du serveur).");
			} else {
				succes(request, "L'inscription a bien été supprimée.");
			}
			return liste(request);
		} finally {
			fermer();
		}
	}

	// --- méthodes privées (la connexion doit être ouverte) ---

	// retrouve l'inscription désignée par les paramètres numelev et codeuv, ou null
	private static Inscrit chercher(HttpServletRequest request) {
		String num = Saisie.texte(request.getParameter("numelev"));
		String code = Saisie.texte(request.getParameter("codeuv"));
		if (num == null || code == null) {
			return null;
		}
		return new InscritDAO().getInscription(num, code);
	}

	// charge les listes des menus déroulants du formulaire
	private static void chargerChoix(HttpServletRequest request) {
		request.setAttribute("eleves", new EleveDAO().getAllEleves());
		request.setAttribute("uvs", new UvDAO().getAllUv());
	}

	private static String liste(HttpServletRequest request) {
		request.setAttribute("inscriptions", new InscritDAO().getAllInscriptions());
		request.setAttribute("titre", "Toutes les inscriptions");
		return PAGE_LISTE;
	}
}
