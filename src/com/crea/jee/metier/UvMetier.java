package com.crea.jee.metier;

import java.util.List;

import javax.servlet.http.HttpServletRequest;

import com.crea.jee.dao.DAOFactory;
import com.crea.jee.dao.InscritDAO;
import com.crea.jee.dao.UvDAO;
import com.crea.jee.models.Inscrit;
import com.crea.jee.models.Uv;

/**
 * Traitement métier des actions sur les UV : liste, recherche, ajout, modification, suppression.
 */
public class UvMetier extends Metier {

	private static final String PAGE_LISTE = VUES + "uvs.jsp";
	private static final String PAGE_FORMULAIRE = VUES + "uv-form.jsp";
	private static final String PAGE_FICHE = VUES + "uv-detail.jsp";

	/** Affiche toutes les UV. */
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

	/** Recherche une UV par son code ({@code codeuv}) et affiche sa fiche. */
	public static String processGetByCode(HttpServletRequest request) {
		if (!ouvrir(request)) {
			return PAGE_ERREUR;
		}
		try {
			String code = Saisie.texte(request.getParameter("codeuv"));
			if (code == null) {
				erreur(request, "Saisissez le code d'une UV.");
				return liste(request);
			}
			return fiche(request, code);
		} finally {
			fermer();
		}
	}

	/** Affiche les UV dont le nombre d'heures dépasse {@code nbhmin}. */
	public static String processGetByNbh(HttpServletRequest request) {
		if (!ouvrir(request)) {
			return PAGE_ERREUR;
		}
		try {
			Integer min = Saisie.entier(request.getParameter("nbhmin"));
			if (min == null) {
				erreur(request, "Le nombre d'heures doit être un nombre entier.");
				return liste(request);
			}
			List<Uv> uvs = DAOFactory.getUvDAO().getUvByNbhSup(min);
			request.setAttribute("uvs", uvs);
			request.setAttribute("titre", "UV de plus de " + min + " heures : " + uvs.size() + " résultat(s)");
			return PAGE_LISTE;
		} finally {
			fermer();
		}
	}

	/** Affiche le formulaire d'ajout. */
	public static String processFormAdd(HttpServletRequest request) {
		request.setAttribute("modeAjout", Boolean.TRUE);
		return PAGE_FORMULAIRE;
	}

	/**
	 * Ajoute une UV : {@code codeuv}, {@code nbhuv}, et facultatifs : {@code coorduv} (coordinateur),
	 * {@code intituleuv}, {@code creditsuv} (crédits ECTS), {@code capaciteuv} (places ; vide = illimité).
	 */
	public static String processAdd(HttpServletRequest request) {
		Uv saisie = lireSaisie(request);
		String code = saisie.getCode();

		request.setAttribute("modeAjout", Boolean.TRUE);
		request.setAttribute("uv", saisie);

		String probleme = verifier(request, saisie);
		if (probleme != null) {
			erreur(request, probleme);
			return PAGE_FORMULAIRE;
		}
		if (!ouvrir(request)) {
			return PAGE_ERREUR;
		}
		try {
			UvDAO dao = DAOFactory.getUvDAO();
			if (dao.getUvByCode(code) != null) {
				erreur(request, "Une UV avec le code « " + code + " » existe déjà.");
				return PAGE_FORMULAIRE;
			}
			dao.addUv(saisie);
			if (dao.getUvByCode(code) == null) {
				erreur(request, "L'ajout a échoué (voir la console du serveur).");
				return PAGE_FORMULAIRE;
			}
			request.removeAttribute("modeAjout");
			succes(request, "L'UV " + code + " a bien été ajoutée.");
			return rediriger("getuvbycode", "codeuv", code);
		} finally {
			fermer();
		}
	}

	/** Affiche le formulaire de modification de l'UV {@code codeuv}. */
	public static String processFormUpdate(HttpServletRequest request) {
		if (!ouvrir(request)) {
			return PAGE_ERREUR;
		}
		try {
			String code = Saisie.texte(request.getParameter("codeuv"));
			Uv uv = code == null ? null : DAOFactory.getUvDAO().getUvByCode(code);
			if (uv == null) {
				erreur(request, "Cette UV est introuvable.");
				return liste(request);
			}
			request.setAttribute("uv", uv);
			return PAGE_FORMULAIRE;
		} finally {
			fermer();
		}
	}

	/**
	 * Modifie l'UV {@code codeuv} (mêmes champs que l'ajout). La capacité ne peut pas descendre sous le nombre
	 * d'élèves déjà inscrits : la vérification est faite UV verrouillée, dans la transaction de la modification.
	 */
	public static String processUpdate(HttpServletRequest request) {
		Uv saisie = lireSaisie(request);
		String code = saisie.getCode();

		request.setAttribute("uv", saisie);
		String probleme = verifier(request, saisie);
		if (probleme != null) {
			erreur(request, probleme);
			return PAGE_FORMULAIRE;
		}
		if (!ouvrir(request)) {
			return PAGE_ERREUR;
		}
		try {
			UvDAO dao = DAOFactory.getUvDAO();
			if (dao.getUvByCode(code) == null) {
				erreur(request, "Cette UV est introuvable.");
				return liste(request);
			}
			try {
				enTransaction(() -> {
					Uv actuelle = dao.getUvByCodePourMiseAJour(code);
					if (saisie.getCapacite() != null && saisie.getCapacite() < actuelle.getNbInscrits()) {
						throw new RegleMetierException("La capacité ne peut pas être inférieure au nombre d'élèves déjà inscrits ("
								+ actuelle.getNbInscrits() + ").");
					}
					dao.updateUv(saisie);
				});
			} catch (RegleMetierException e) {
				erreur(request, e.getMessage());
				return PAGE_FORMULAIRE;
			}
			succes(request, "L'UV " + code + " a bien été modifiée.");
			return rediriger("getuvbycode", "codeuv", code);
		} finally {
			fermer();
		}
	}

	/** Supprime l'UV {@code codeuv} ainsi que les inscriptions qui la concernent. */
	public static String processDelete(HttpServletRequest request) {
		if (!ouvrir(request)) {
			return PAGE_ERREUR;
		}
		try {
			String code = Saisie.texte(request.getParameter("codeuv"));
			UvDAO dao = DAOFactory.getUvDAO();
			if (code == null || dao.getUvByCode(code) == null) {
				erreur(request, "Cette UV est introuvable.");
				return liste(request);
			}
			// les inscriptions puis l'UV : une seule transaction
			enTransaction(() -> {
				InscritDAO inscritDAO = DAOFactory.getInscritDAO();
				for (Inscrit inscrit : inscritDAO.getInscriptionsByUv(code)) {
					inscritDAO.deleteInscription(inscrit.getNum(), code);
				}
				dao.deleteUv(code);
			});
			succes(request, "L'UV et ses inscriptions ont bien été supprimées.");
			return rediriger("getallUvs");
		} finally {
			fermer();
		}
	}

	// --- méthodes privées ---

	// lit les champs du formulaire (un nombre mal saisi devient null, et l'erreur est signalée par verifier)
	private static Uv lireSaisie(HttpServletRequest request) {
		Integer nbh = Saisie.entier(request.getParameter("nbhuv"));
		return new Uv(Saisie.texte(request.getParameter("codeuv")), nbh == null ? 0 : nbh,
				Saisie.texte(request.getParameter("coorduv")), Saisie.texte(request.getParameter("intituleuv")),
				Saisie.entier(request.getParameter("creditsuv")), Saisie.entier(request.getParameter("capaciteuv")));
	}

	// vérifie les champs du formulaire ; renvoie le message d'erreur, ou null si tout est correct
	private static String verifier(HttpServletRequest request, Uv uv) {
		String code = uv.getCode();
		if (code == null || code.length() > 100) {
			return "Le code est obligatoire (100 caractères maximum).";
		}
		// la colonne nbh est un TINYINT en base : 127 au maximum
		if (uv.getNbh() <= 0 || uv.getNbh() > 127) {
			return "Le nombre d'heures doit être un entier entre 1 et 127.";
		}
		if (uv.getCoord() != null && uv.getCoord().length() > 255) {
			return "Le coordinateur ne doit pas dépasser 255 caractères.";
		}
		if (uv.getIntitule() != null && uv.getIntitule().length() > 150) {
			return "L'intitulé ne doit pas dépasser 150 caractères.";
		}
		// champ rempli mais illisible (Saisie.entier a renvoyé null) ou hors limites
		if (Saisie.texte(request.getParameter("creditsuv")) != null
				&& (uv.getCredits() == null || uv.getCredits() < 0 || uv.getCredits() > 60)) {
			return "Les crédits doivent être un entier entre 0 et 60 (ou rester vides).";
		}
		if (Saisie.texte(request.getParameter("capaciteuv")) != null
				&& (uv.getCapacite() == null || uv.getCapacite() < 1 || uv.getCapacite() > 1000)) {
			return "La capacité doit être un entier entre 1 et 1000 (ou rester vide : pas de limite).";
		}
		return null;
	}

	private static String liste(HttpServletRequest request) {
		request.setAttribute("uvs", DAOFactory.getUvDAO().getAllUv());
		request.setAttribute("titre", "Toutes les UV");
		return PAGE_LISTE;
	}

	private static String fiche(HttpServletRequest request, String code) {
		Uv uv = DAOFactory.getUvDAO().getUvByCode(code);
		if (uv == null) {
			erreur(request, "L'UV « " + code + " » est introuvable.");
			return liste(request);
		}
		request.setAttribute("uv", uv);
		request.setAttribute("inscriptions", DAOFactory.getInscritDAO().getInscriptionsByUv(code));
		return PAGE_FICHE;
	}
}
