package com.crea.jee.metier;

import java.util.List;

import javax.servlet.http.HttpServletRequest;

import com.crea.jee.dao.ChambreDAO;
import com.crea.jee.dao.DAOFactory;
import com.crea.jee.models.Chambre;
import com.crea.jee.models.Eleve;

/**
 * Traitement métier des actions sur les chambres : liste, recherche, ajout, modification, suppression.
 * <p>
 * Une chambre a une <b>capacité</b> (nombre de places) et peut accueillir plusieurs élèves (relation 1-N) :
 * c'est l'élève qui porte le numéro de sa chambre ({@code eleve.no}). L'affectation d'un élève à une chambre
 * (avec le contrôle de la capacité) est faite par {@link EleveMetier#processUpdateChambre}.
 */
public class ChambreMetier extends Metier {

	private static final String PAGE_LISTE = VUES + "chambres.jsp";
	private static final String PAGE_FORMULAIRE = VUES + "chambre-form.jsp";
	private static final String PAGE_FICHE = VUES + "chambre-detail.jsp";

	/** Capacité maximale acceptée pour une chambre. */
	private static final int CAPACITE_MAX = 10;

	/** Affiche toutes les chambres. */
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

	/** Affiche les chambres qui ont encore au moins une place libre. */
	public static String processGetLibres(HttpServletRequest request) {
		if (!ouvrir(request)) {
			return PAGE_ERREUR;
		}
		try {
			request.setAttribute("chambres", DAOFactory.getChambreDAO().getChambresAvecPlaceLibre());
			request.setAttribute("titre", "Chambres avec des places libres");
			return PAGE_LISTE;
		} finally {
			fermer();
		}
	}

	/** Recherche une chambre par son numéro ({@code nochambre}) et affiche sa fiche. */
	public static String processGetByNo(HttpServletRequest request) {
		if (!ouvrir(request)) {
			return PAGE_ERREUR;
		}
		try {
			Integer no = Saisie.entier(request.getParameter("nochambre"));
			if (no == null) {
				erreur(request, "Le numéro de chambre doit être un nombre entier.");
				return liste(request);
			}
			return fiche(request, no);
		} finally {
			fermer();
		}
	}

	/** Affiche le formulaire d'ajout. */
	public static String processFormAdd(HttpServletRequest request) {
		request.setAttribute("modeAjout", Boolean.TRUE);
		request.setAttribute("chambre", new Chambre(0, 0, 1));
		return PAGE_FORMULAIRE;
	}

	/** Ajoute une chambre : {@code nochambre}, {@code prixchambre} et {@code capacitechambre} (1 par défaut). */
	public static String processAdd(HttpServletRequest request) {
		Integer no = Saisie.entier(request.getParameter("nochambre"));
		Chambre saisie = lireSaisie(request, no == null ? 0 : no);

		request.setAttribute("modeAjout", Boolean.TRUE);
		request.setAttribute("chambre", saisie);

		if (no == null || no <= 0) {
			erreur(request, "Le numéro de chambre doit être un entier positif.");
			return PAGE_FORMULAIRE;
		}
		String probleme = verifier(request, saisie);
		if (probleme != null) {
			erreur(request, probleme);
			return PAGE_FORMULAIRE;
		}
		if (!ouvrir(request)) {
			return PAGE_ERREUR;
		}
		try {
			ChambreDAO dao = DAOFactory.getChambreDAO();
			if (dao.getChambreByNo(no) != null) {
				erreur(request, "La chambre n° " + no + " existe déjà.");
				return PAGE_FORMULAIRE;
			}
			dao.addChambre(saisie);
			request.removeAttribute("modeAjout");
			succes(request, "La chambre n° " + no + " (" + saisie.getCapacite() + " place(s)) a bien été ajoutée.");
			return rediriger("getchambrebyno", "nochambre", String.valueOf(no));
		} finally {
			fermer();
		}
	}

	/** Affiche le formulaire de modification de la chambre {@code nochambre}. */
	public static String processFormUpdate(HttpServletRequest request) {
		if (!ouvrir(request)) {
			return PAGE_ERREUR;
		}
		try {
			Integer no = Saisie.entier(request.getParameter("nochambre"));
			Chambre chambre = no == null ? null : DAOFactory.getChambreDAO().getChambreByNo(no);
			if (chambre == null) {
				erreur(request, "Cette chambre est introuvable.");
				return liste(request);
			}
			request.setAttribute("chambre", chambre);
			return PAGE_FORMULAIRE;
		} finally {
			fermer();
		}
	}

	/**
	 * Modifie le prix et la capacité de la chambre {@code nochambre}. La capacité ne peut pas descendre sous le
	 * nombre d'occupants actuel : la vérification est faite chambre verrouillée, dans la transaction de la modification.
	 */
	public static String processUpdate(HttpServletRequest request) {
		Integer no = Saisie.entier(request.getParameter("nochambre"));
		if (no == null) {
			erreur(request, "Cette chambre est introuvable.");
			return rediriger("getallChambres");
		}
		Chambre saisie = lireSaisie(request, no);
		request.setAttribute("chambre", saisie);

		String probleme = verifier(request, saisie);
		if (probleme != null) {
			erreur(request, probleme);
			return PAGE_FORMULAIRE;
		}
		if (!ouvrir(request)) {
			return PAGE_ERREUR;
		}
		try {
			ChambreDAO dao = DAOFactory.getChambreDAO();
			if (dao.getChambreByNo(no) == null) {
				erreur(request, "Cette chambre est introuvable.");
				return liste(request);
			}
			try {
				enTransaction(() -> {
					Chambre actuelle = dao.getChambreByNoPourMiseAJour(no);
					if (saisie.getCapacite() < actuelle.getNbOccupants()) {
						throw new RegleMetierException("La capacité ne peut pas être inférieure au nombre d'occupants actuels ("
								+ actuelle.getNbOccupants() + ") : retirez d'abord un occupant.");
					}
					dao.updateChambre(saisie);
				});
			} catch (RegleMetierException e) {
				erreur(request, e.getMessage());
				return PAGE_FORMULAIRE;
			}
			succes(request, "La chambre n° " + no + " a bien été modifiée.");
			return rediriger("getchambrebyno", "nochambre", String.valueOf(no));
		} finally {
			fermer();
		}
	}

	/**
	 * Supprime la chambre {@code nochambre}. Ses occupants n'ont alors plus de chambre : la clé étrangère
	 * {@code eleve.no} est en {@code ON DELETE SET NULL}, la base s'en charge dans la même requête.
	 */
	public static String processDelete(HttpServletRequest request) {
		if (!ouvrir(request)) {
			return PAGE_ERREUR;
		}
		try {
			Integer no = Saisie.entier(request.getParameter("nochambre"));
			ChambreDAO dao = DAOFactory.getChambreDAO();
			Chambre chambre = no == null ? null : dao.getChambreByNo(no);
			if (chambre == null) {
				erreur(request, "Cette chambre est introuvable.");
				return liste(request);
			}
			dao.deleteChambre(no);
			succes(request, "La chambre n° " + no + " a bien été supprimée"
					+ (chambre.isLibre() ? "." : " ; ses " + chambre.getNbOccupants() + " occupant(s) n'ont plus de chambre."));
			return rediriger("getallChambres");
		} finally {
			fermer();
		}
	}

	// --- méthodes privées ---

	// lit le prix et la capacité saisis (un nombre mal saisi est signalé par verifier)
	private static Chambre lireSaisie(HttpServletRequest request, int no) {
		Float prix = Saisie.decimal(request.getParameter("prixchambre"));
		Integer capacite = Saisie.entier(request.getParameter("capacitechambre"));
		return new Chambre(no, prix == null ? 0 : prix, capacite == null ? 1 : capacite);
	}

	// vérifie le prix et la capacité ; renvoie le message d'erreur, ou null si tout est correct
	private static String verifier(HttpServletRequest request, Chambre chambre) {
		if (chambre.getPrix() <= 0) {
			return "Le prix doit être un nombre positif.";
		}
		boolean capaciteSaisie = Saisie.texte(request.getParameter("capacitechambre")) != null;
		if (capaciteSaisie && Saisie.entier(request.getParameter("capacitechambre")) == null
				|| chambre.getCapacite() < 1 || chambre.getCapacite() > CAPACITE_MAX) {
			return "La capacité doit être un nombre entier entre 1 et " + CAPACITE_MAX + ".";
		}
		return null;
	}

	private static String liste(HttpServletRequest request) {
		request.setAttribute("chambres", DAOFactory.getChambreDAO().getAllChambres());
		request.setAttribute("titre", "Toutes les chambres");
		return PAGE_LISTE;
	}

	// fiche : la chambre, ses occupants et (pour l'administrateur) les élèves sans chambre qu'on peut y affecter
	private static String fiche(HttpServletRequest request, int no) {
		Chambre chambre = DAOFactory.getChambreDAO().getChambreByNo(no);
		if (chambre == null) {
			erreur(request, "La chambre n° " + no + " est introuvable.");
			return liste(request);
		}
		request.setAttribute("chambre", chambre);
		request.setAttribute("occupants", DAOFactory.getEleveDAO().getElevesByChambre(no));
		List<Eleve> sansChambre = DAOFactory.getEleveDAO().rechercherEleves(null, Boolean.FALSE, "nom", false);
		request.setAttribute("elevesSansChambre", sansChambre);
		return PAGE_FICHE;
	}
}
