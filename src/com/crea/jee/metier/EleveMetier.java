package com.crea.jee.metier;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.servlet.http.HttpServletRequest;

import com.crea.jee.dao.DAOFactory;
import com.crea.jee.dao.ChambreDAO;
import com.crea.jee.dao.EleveDAO;
import com.crea.jee.dao.InscritDAO;
import com.crea.jee.models.Chambre;
import com.crea.jee.models.Eleve;
import com.crea.jee.models.Inscrit;
import com.crea.jee.models.Livre;
import com.crea.jee.models.Uv;

/**
 * Traitement métier des actions sur les élèves : liste, recherche, fiche, ajout, modification, suppression.
 * <p>
 * Chaque méthode {@code process...} reçoit la requête, appelle les DAO et renvoie
 * le chemin de la page JSP à afficher.
 */
public class EleveMetier extends Metier {

	private static final String PAGE_LISTE = VUES + "eleves.jsp";
	private static final String PAGE_FORMULAIRE = VUES + "eleve-form.jsp";
	private static final String PAGE_FICHE = VUES + "eleve-detail.jsp";

	/**
	 * Affiche la liste des élèves, avec recherche, filtre et tri (paramètres facultatifs) :
	 * <ul>
	 *   <li>{@code q} : texte cherché dans le numéro, le nom ou l'adresse (recherche partielle) ;</li>
	 *   <li>{@code chambre} : {@code avec} (élèves logés) ou {@code sans} (sans chambre) ;</li>
	 *   <li>{@code tri} : {@code num}, {@code nom}, {@code age}, {@code adresse} ou {@code chambre} (par défaut : nom) ;</li>
	 *   <li>{@code ordre} : {@code asc} (par défaut) ou {@code desc}.</li>
	 * </ul>
	 */
	public static String processGetAll(HttpServletRequest request) {
		if (!ouvrir(request)) {
			return PAGE_ERREUR;
		}
		try {
			return rechercher(request, Saisie.texte(request.getParameter("q")));
		} finally {
			fermer();
		}
	}

	/** Recherche un élève par son numéro ({@code numelev}) et affiche sa fiche. */
	public static String processGetByNum(HttpServletRequest request) {
		if (!ouvrir(request)) {
			return PAGE_ERREUR;
		}
		try {
			String num = Saisie.texte(request.getParameter("numelev"));
			if (num == null) {
				erreur(request, "Saisissez le numéro d'un élève.");
				return listeApresMessage(request);
			}
			return afficherFiche(request, num);
		} finally {
			fermer();
		}
	}

	/** Recherche les élèves dont le nom, le numéro ou l'adresse contient {@code nomelev} (recherche partielle). */
	public static String processGetByNom(HttpServletRequest request) {
		if (!ouvrir(request)) {
			return PAGE_ERREUR;
		}
		try {
			String nom = Saisie.texte(request.getParameter("nomelev"));
			if (nom == null) {
				erreur(request, "Saisissez un nom.");
				return listeApresMessage(request);
			}
			// même recherche partielle que la liste (« dup » trouve « Dupont »)
			return rechercher(request, nom);
		} finally {
			fermer();
		}
	}

	/** Affiche le formulaire d'ajout (vide). */
	public static String processFormAdd(HttpServletRequest request) {
		return PAGE_FORMULAIRE;
	}

	/** Ajoute un élève avec les champs {@code numelev}, {@code nomelev}, {@code agelev}, {@code adresselev}. */
	public static String processAdd(HttpServletRequest request) {
		String num = Saisie.texte(request.getParameter("numelev"));
		String nom = Saisie.texte(request.getParameter("nomelev"));
		String adresse = Saisie.texte(request.getParameter("adresselev"));
		String ageTexte = Saisie.texte(request.getParameter("agelev"));
		Integer age = Saisie.entier(ageTexte);

		// on remet ce que l'utilisateur a tapé dans le formulaire s'il y a une erreur
		Eleve saisi = new Eleve(num, null, nom, age, adresse);
		request.setAttribute("eleve", saisi);
		request.setAttribute("modeAjout", Boolean.TRUE);

		String probleme = verifier(num, nom, adresse, ageTexte, age);
		if (probleme != null) {
			erreur(request, probleme);
			return PAGE_FORMULAIRE;
		}
		if (!ouvrir(request)) {
			return PAGE_ERREUR;
		}
		try {
			EleveDAO dao = DAOFactory.getEleveDAO();
			if (dao.getEleveByNum(num) != null) {
				erreur(request, "Un élève avec le numéro « " + num + " » existe déjà.");
				return PAGE_FORMULAIRE;
			}
			dao.addEleve(saisi);
			if (dao.getEleveByNum(num) == null) {
				erreur(request, "L'ajout a échoué (voir la console du serveur).");
				return PAGE_FORMULAIRE;
			}
			request.removeAttribute("modeAjout");
			succes(request, "L'élève " + nom + " a bien été ajouté.");
			return rediriger("getelevebynum", "numelev", num);
		} finally {
			fermer();
		}
	}

	/** Affiche le formulaire de modification de l'élève {@code numelev}. */
	public static String processFormUpdate(HttpServletRequest request) {
		if (!ouvrir(request)) {
			return PAGE_ERREUR;
		}
		try {
			Eleve eleve = DAOFactory.getEleveDAO().getEleveByNum(Saisie.texte(request.getParameter("numelev")));
			if (eleve == null) {
				erreur(request, "Cet élève est introuvable.");
				return listeApresMessage(request);
			}
			request.setAttribute("eleve", eleve);
			return PAGE_FORMULAIRE;
		} finally {
			fermer();
		}
	}

	/**
	 * Modifie l'élève {@code numelev} : nom, âge, adresse et, si {@code nouveaunum} est différent, son numéro.
	 * <p>
	 * Changer le numéro montre la <b>propagation des mises à jour</b> : grâce aux clés étrangères
	 * {@code ON UPDATE CASCADE}, MySQL reporte le nouveau numéro sur la chambre ({@code chambre.num}),
	 * les livres empruntés ({@code livre.num}) et les inscriptions ({@code inscrit.num}) de l'élève.
	 * Les deux requêtes (numéro, puis nom/âge/adresse) forment une seule transaction.
	 */
	public static String processUpdate(HttpServletRequest request) {
		String num = Saisie.texte(request.getParameter("numelev"));
		String nouveauSaisi = Saisie.texte(request.getParameter("nouveaunum"));
		String nouveauNum = nouveauSaisi == null ? num : nouveauSaisi;
		String nom = Saisie.texte(request.getParameter("nomelev"));
		String adresse = Saisie.texte(request.getParameter("adresselev"));
		String ageTexte = Saisie.texte(request.getParameter("agelev"));
		Integer age = Saisie.entier(ageTexte);

		Eleve saisi = new Eleve(nouveauNum, null, nom, age, adresse);
		request.setAttribute("eleve", saisi);
		request.setAttribute("ancienNum", num);

		String probleme = verifier(nouveauNum, nom, adresse, ageTexte, age);
		if (probleme != null) {
			erreur(request, probleme);
			return PAGE_FORMULAIRE;
		}
		if (!ouvrir(request)) {
			return PAGE_ERREUR;
		}
		try {
			EleveDAO dao = DAOFactory.getEleveDAO();
			if (num == null || dao.getEleveByNum(num) == null) {
				erreur(request, "Cet élève est introuvable.");
				return listeApresMessage(request);
			}
			boolean numeroChange = !nouveauNum.equals(num);
			Eleve existant = numeroChange ? dao.getEleveByNum(nouveauNum) : null;
			// (comparaison exacte : changer seulement la casse, « abc » en « ABC », reste autorisé)
			if (existant != null && !existant.getNum().equals(num)) {
				erreur(request, "Le numéro « " + nouveauNum + " » est déjà utilisé par un autre élève.");
				return PAGE_FORMULAIRE;
			}
			enTransaction(() -> {
				if (numeroChange) {
					dao.updateNum(num, nouveauNum); // ON UPDATE CASCADE : chambre, livres, inscriptions suivent
				}
				dao.updateEleve(saisi);
			});
			if (numeroChange) {
				succes(request, "L'élève " + nom + " a bien été modifié. Son numéro est passé de « " + num + " » à « "
						+ nouveauNum + " » : sa chambre, ses livres et ses inscriptions ont suivi automatiquement.");
			} else {
				succes(request, "L'élève " + nom + " a bien été modifié.");
			}
			return rediriger("getelevebynum", "numelev", nouveauNum);
		} finally {
			fermer();
		}
	}

	/**
	 * Supprime l'élève {@code numelev}. Avant de le supprimer, on libère sa chambre,
	 * on rend ses livres et on supprime ses inscriptions, pour ne laisser aucune donnée orpheline.
	 * <p>
	 * Les quatre étapes forment <b>une seule transaction</b> : si l'une échoue, rien n'est supprimé.
	 * La base applique de toute façon les mêmes règles (clés étrangères {@code ON DELETE CASCADE / SET NULL}
	 * et déclencheur, voir {@code data/cascade.sql}), même pour une suppression faite hors de l'application.
	 */
	public static String processDelete(HttpServletRequest request) {
		if (!ouvrir(request)) {
			return PAGE_ERREUR;
		}
		try {
			String num = Saisie.texte(request.getParameter("numelev"));
			EleveDAO eleveDAO = DAOFactory.getEleveDAO();
			if (num == null || eleveDAO.getEleveByNum(num) == null) {
				erreur(request, "Cet élève est introuvable.");
				return listeApresMessage(request);
			}

			enTransaction(() -> {
				// 1. libérer la chambre
				ChambreDAO chambreDAO = DAOFactory.getChambreDAO();
				Chambre chambre = chambreDAO.getChambreByOccupant(num);
				if (chambre != null) {
					chambreDAO.updateOccupant(chambre.getNo(), null);
				}
				// 2. rendre les livres empruntés (l'historique garde la trace de l'emprunt, clôturé)
				for (Livre livre : DAOFactory.getLivreDAO().getLivresPretes(num)) {
					LivreMetier.changerEmprunteur(livre.getCote(), null, true);
				}
				// 3. supprimer les inscriptions
				InscritDAO inscritDAO = DAOFactory.getInscritDAO();
				for (Inscrit inscrit : inscritDAO.getInscriptionsByEleve(num)) {
					inscritDAO.deleteInscription(num, inscrit.getCode());
				}
				// 4. supprimer l'élève
				eleveDAO.deleteEleve(num);
			});
			succes(request, "L'élève a bien été supprimé (chambre libérée, livres rendus, inscriptions supprimées).");
			return rediriger("getallEleves");
		} finally {
			fermer();
		}
	}

	// --- méthodes privées ---

	// vérifie les champs du formulaire ; renvoie le message d'erreur, ou null si tout est correct
	private static String verifier(String num, String nom, String adresse, String ageTexte, Integer age) {
		if (num == null) {
			return "Le numéro de l'élève est obligatoire.";
		}
		if (num.length() > 100) {
			return "Le numéro ne doit pas dépasser 100 caractères.";
		}
		if (nom == null) {
			return "Le nom est obligatoire.";
		}
		if (nom.length() > 50) {
			return "Le nom ne doit pas dépasser 50 caractères.";
		}
		if (ageTexte != null && (age == null || age < 1 || age > 120)) {
			return "L'âge doit être un nombre entier entre 1 et 120.";
		}
		if (adresse != null && adresse.length() > 200) {
			return "L'adresse ne doit pas dépasser 200 caractères.";
		}
		return null;
	}

	// charge la fiche complète d'un élève (chambre, livres, inscriptions) ; la connexion doit être ouverte
	private static String afficherFiche(HttpServletRequest request, String num) {
		Eleve eleve = DAOFactory.getEleveDAO().getEleveByNum(num);
		if (eleve == null) {
			erreur(request, "L'élève « " + num + " » est introuvable.");
			return listeApresMessage(request);
		}
		request.setAttribute("eleve", eleve);
		request.setAttribute("chambre", DAOFactory.getChambreDAO().getChambreByOccupant(num));
		request.setAttribute("livres", DAOFactory.getLivreDAO().getLivresPretes(num));
		List<Inscrit> inscriptions = DAOFactory.getInscritDAO().getInscriptionsByEleve(num);
		request.setAttribute("inscriptions", inscriptions);
		request.setAttribute("historique", DAOFactory.getEmpruntDAO().getHistoriqueEleve(num));
		// choix proposés par les formulaires d'association de la fiche (affichés seulement à l'administrateur)
		request.setAttribute("chambresLibres", DAOFactory.getChambreDAO().getChambresNonOccupees());
		request.setAttribute("livresDisponibles", DAOFactory.getLivreDAO().getLivresDisponibles());
		Set<String> dejaInscrit = new HashSet<>();
		for (Inscrit inscrit : inscriptions) {
			dejaInscrit.add(inscrit.getCode());
		}
		List<Uv> uvsProposees = DAOFactory.getUvDAO().getAllUv();
		uvsProposees.removeIf(uv -> dejaInscrit.contains(uv.getCode()));
		request.setAttribute("uvsProposees", uvsProposees);
		return PAGE_FICHE;
	}

	/**
	 * Attribue la chambre {@code nochambre} à l'élève {@code numelev}, ou la lui retire si {@code nochambre} est vide
	 * (formulaire « Chambre » de la fiche de l'élève). Si l'élève avait déjà une chambre, elle est libérée.
	 * <p>
	 * Une seule transaction ; la chambre demandée est verrouillée ({@code SELECT ... FOR UPDATE}) : deux élèves
	 * ne peuvent pas obtenir la même chambre en même temps.
	 */
	public static String processUpdateChambre(HttpServletRequest request) {
		String num = Saisie.texte(request.getParameter("numelev"));
		String texteNo = Saisie.texte(request.getParameter("nochambre"));
		Integer no = Saisie.entier(texteNo);
		if (!ouvrir(request)) {
			return PAGE_ERREUR;
		}
		try {
			if (num == null || DAOFactory.getEleveDAO().getEleveByNum(num) == null) {
				erreur(request, "Cet élève est introuvable.");
				return listeApresMessage(request);
			}
			if (texteNo != null && no == null) {
				erreur(request, "Le numéro de chambre doit être un nombre entier.");
				return rediriger("getelevebynum", "numelev", num);
			}
			try {
				enTransaction(() -> {
					ChambreDAO chambreDAO = DAOFactory.getChambreDAO();
					EleveDAO eleveDAO = DAOFactory.getEleveDAO();
					Chambre nouvelle = null;
					if (no != null) {
						nouvelle = chambreDAO.getChambreByNoPourMiseAJour(no);
						if (nouvelle == null) {
							throw new RegleMetierException("La chambre n° " + no + " n'existe pas.");
						}
						if (nouvelle.getNum() != null && !nouvelle.getNum().equals(num)) {
							throw new RegleMetierException("La chambre n° " + no + " est déjà occupée par " + nouvelle.getNum() + ".");
						}
					}
					// l'ancienne chambre de l'élève est libérée
					Chambre ancienne = chambreDAO.getChambreByOccupant(num);
					if (ancienne != null && (no == null || ancienne.getNo() != no)) {
						chambreDAO.updateOccupant(ancienne.getNo(), null);
					}
					if (nouvelle != null) {
						chambreDAO.updateOccupant(no, num);
					}
					eleveDAO.updateChambre(num, no);
				});
				succes(request, no == null ? "La chambre de l'élève a été libérée." : "L'élève occupe maintenant la chambre n° " + no + ".");
			} catch (RegleMetierException e) {
				erreur(request, e.getMessage());
			}
			return rediriger("getelevebynum", "numelev", num);
		} finally {
			fermer();
		}
	}

	// réaffiche la liste complète des élèves (le message déjà placé dans la requête reste affiché)
	private static String listeApresMessage(HttpServletRequest request) {
		return rechercher(request, null);
	}

	// recherche + filtre + tri ; remet les critères dans la requête pour que la page les réaffiche
	// (la connexion doit être ouverte)
	private static String rechercher(HttpServletRequest request, String texte) {
		String filtreChambre = request.getParameter("chambre");
		Boolean avecChambre = "avec".equals(filtreChambre) ? Boolean.TRUE
				: "sans".equals(filtreChambre) ? Boolean.FALSE : null;
		String tri = request.getParameter("tri");
		if (tri == null || !EleveDAO.COLONNES_TRI.containsKey(tri)) {
			tri = "nom";
		}
		boolean decroissant = "desc".equals(request.getParameter("ordre"));

		List<Eleve> eleves = DAOFactory.getEleveDAO().rechercherEleves(texte, avecChambre, tri, decroissant);
		request.setAttribute("eleves", eleves);
		request.setAttribute("q", texte);
		request.setAttribute("filtreChambre", avecChambre == null ? "" : filtreChambre);
		request.setAttribute("tri", tri);
		request.setAttribute("ordre", decroissant ? "desc" : "asc");
		boolean filtre = texte != null || avecChambre != null;
		request.setAttribute("titre", filtre ? "Recherche d'élèves" : "Tous les élèves");
		return PAGE_LISTE;
	}
}
