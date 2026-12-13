package com.crea.jee.metier;

import javax.servlet.http.HttpServletRequest;

import com.crea.jee.dao.DAOFactory;
import com.crea.jee.dao.ChambreDAO;
import com.crea.jee.dao.EleveDAO;
import com.crea.jee.models.Chambre;

/**
 * Traitement métier des actions sur les chambres : liste, recherche, ajout, modification, suppression.
 * <p>
 * La table {@code chambre} contient l'occupant (colonne {@code num}) ; la table {@code eleve}
 * contient le numéro de chambre (colonne {@code no}). Les deux sont mises à jour ensemble.
 */
public class ChambreMetier extends Metier {

	private static final String PAGE_LISTE = VUES + "chambres.jsp";
	private static final String PAGE_FORMULAIRE = VUES + "chambre-form.jsp";
	private static final String PAGE_FICHE = VUES + "chambre-detail.jsp";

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

	/** Affiche les chambres libres (sans occupant). */
	public static String processGetLibres(HttpServletRequest request) {
		if (!ouvrir(request)) {
			return PAGE_ERREUR;
		}
		try {
			request.setAttribute("chambres", DAOFactory.getChambreDAO().getChambresNonOccupees());
			request.setAttribute("titre", "Chambres libres");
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
		if (!ouvrir(request)) {
			return PAGE_ERREUR;
		}
		try {
			request.setAttribute("modeAjout", Boolean.TRUE);
			request.setAttribute("eleves", DAOFactory.getEleveDAO().getAllEleves());
			return PAGE_FORMULAIRE;
		} finally {
			fermer();
		}
	}

	/** Ajoute une chambre : {@code nochambre}, {@code prixchambre}, et éventuellement {@code occupant}. */
	public static String processAdd(HttpServletRequest request) {
		Integer no = Saisie.entier(request.getParameter("nochambre"));
		Float prix = Saisie.decimal(request.getParameter("prixchambre"));
		String occupant = Saisie.texte(request.getParameter("occupant"));

		request.setAttribute("modeAjout", Boolean.TRUE);
		request.setAttribute("chambre", new Chambre(no == null ? 0 : no, occupant, prix == null ? 0 : prix));

		if (!ouvrir(request)) {
			return PAGE_ERREUR;
		}
		try {
			if (no == null || no <= 0) {
				return formulaireAvecErreur(request, "Le numéro de chambre doit être un entier positif.");
			}
			if (prix == null || prix <= 0) {
				return formulaireAvecErreur(request, "Le prix doit être un nombre positif.");
			}
			ChambreDAO dao = DAOFactory.getChambreDAO();
			if (dao.getChambreByNo(no) != null) {
				return formulaireAvecErreur(request, "La chambre n° " + no + " existe déjà.");
			}
			String probleme = verifierOccupant(occupant, no);
			if (probleme != null) {
				return formulaireAvecErreur(request, probleme);
			}
			// la chambre et l'élève qui l'occupe sont enregistrés ensemble (transaction)
			enTransaction(() -> {
				dao.addChambre(new Chambre(no, occupant, prix));
				if (occupant != null) {
					DAOFactory.getEleveDAO().updateChambre(occupant, no);
				}
			});
			request.removeAttribute("modeAjout");
			succes(request, "La chambre n° " + no + " a bien été ajoutée.");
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
			request.setAttribute("eleves", DAOFactory.getEleveDAO().getAllEleves());
			return PAGE_FORMULAIRE;
		} finally {
			fermer();
		}
	}

	/** Modifie le prix et l'occupant de la chambre {@code nochambre} (occupant vide = chambre libérée). */
	public static String processUpdate(HttpServletRequest request) {
		Integer no = Saisie.entier(request.getParameter("nochambre"));
		Float prix = Saisie.decimal(request.getParameter("prixchambre"));
		String occupant = Saisie.texte(request.getParameter("occupant"));

		if (!ouvrir(request)) {
			return PAGE_ERREUR;
		}
		try {
			ChambreDAO dao = DAOFactory.getChambreDAO();
			Chambre ancienne = no == null ? null : dao.getChambreByNo(no);
			if (ancienne == null) {
				erreur(request, "Cette chambre est introuvable.");
				return liste(request);
			}
			request.setAttribute("chambre", new Chambre(no, occupant, prix == null ? ancienne.getPrix() : prix));
			if (prix == null || prix <= 0) {
				return formulaireAvecErreur(request, "Le prix doit être un nombre positif.");
			}
			String probleme = verifierOccupant(occupant, no);
			if (probleme != null) {
				return formulaireAvecErreur(request, probleme);
			}

			// les quatre mises à jour forment une seule transaction
			enTransaction(() -> {
				dao.updatePrix(no, prix);
				dao.updateOccupant(no, occupant);
				// la colonne eleve.no suit : l'ancien occupant n'a plus de chambre, le nouveau reçoit celle-ci
				EleveDAO eleveDAO = DAOFactory.getEleveDAO();
				if (ancienne.getNum() != null && !ancienne.getNum().equals(occupant)) {
					eleveDAO.updateChambre(ancienne.getNum(), null);
				}
				if (occupant != null) {
					eleveDAO.updateChambre(occupant, no);
				}
			});
			succes(request, "La chambre n° " + no + " a bien été modifiée.");
			return rediriger("getchambrebyno", "nochambre", String.valueOf(no));
		} finally {
			fermer();
		}
	}

	/** Supprime la chambre {@code nochambre} (son occupant éventuel n'a alors plus de chambre). */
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
			enTransaction(() -> {
				if (chambre.getNum() != null) {
					DAOFactory.getEleveDAO().updateChambre(chambre.getNum(), null);
				}
				dao.deleteChambre(no);
			});
			succes(request, "La chambre n° " + no + " a bien été supprimée.");
			return rediriger("getallChambres");
		} finally {
			fermer();
		}
	}

	// --- méthodes privées ---

	// l'occupant doit exister et ne doit pas déjà occuper une autre chambre ; renvoie le message d'erreur ou null
	private static String verifierOccupant(String occupant, int no) {
		if (occupant == null) {
			return null;
		}
		if (DAOFactory.getEleveDAO().getEleveByNum(occupant) == null) {
			return "L'élève « " + occupant + " » n'existe pas.";
		}
		Chambre autre = DAOFactory.getChambreDAO().getChambreByOccupant(occupant);
		if (autre != null && autre.getNo() != no) {
			return "L'élève « " + occupant + " » occupe déjà la chambre n° " + autre.getNo() + ".";
		}
		return null;
	}

	// réaffiche le formulaire avec un message d'erreur, en rechargeant la liste des élèves du menu déroulant
	// (la connexion doit être ouverte)
	private static String formulaireAvecErreur(HttpServletRequest request, String message) {
		erreur(request, message);
		request.setAttribute("eleves", DAOFactory.getEleveDAO().getAllEleves());
		return PAGE_FORMULAIRE;
	}

	private static String liste(HttpServletRequest request) {
		request.setAttribute("chambres", DAOFactory.getChambreDAO().getAllChambres());
		request.setAttribute("titre", "Toutes les chambres");
		return PAGE_LISTE;
	}

	private static String fiche(HttpServletRequest request, int no) {
		Chambre chambre = DAOFactory.getChambreDAO().getChambreByNo(no);
		if (chambre == null) {
			erreur(request, "La chambre n° " + no + " est introuvable.");
			return liste(request);
		}
		request.setAttribute("chambre", chambre);
		if (chambre.getNum() != null) {
			request.setAttribute("occupant", DAOFactory.getEleveDAO().getEleveByNum(chambre.getNum()));
		}
		return PAGE_FICHE;
	}
}
