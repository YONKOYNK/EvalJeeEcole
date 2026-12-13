package com.crea.jee.controleur;

import java.io.IOException;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.crea.jee.metier.AdminMetier;
import com.crea.jee.metier.ChambreMetier;
import com.crea.jee.metier.Droits;
import com.crea.jee.metier.EleveMetier;
import com.crea.jee.metier.InscritMetier;
import com.crea.jee.metier.LivreMetier;
import com.crea.jee.metier.Metier;
import com.crea.jee.metier.UvMetier;
import com.crea.jee.models.Utilisateur;

/**
 * Contrôleur unique de l'application (architecture MVC2).
 * <p>
 * Toutes les pages passent par lui : il lit le paramètre {@code idaction}, appelle la classe métier
 * qui correspond, puis transmet la requête à la page JSP choisie (la vue).
 * <ul>
 *   <li>Modèle : packages {@code models} et {@code dao} ;</li>
 *   <li>Vue : pages JSP dans {@code WEB-INF/vues} ;</li>
 *   <li>Contrôleur : cette classe + les classes du package {@code metier}.</li>
 * </ul>
 */
@WebServlet(urlPatterns = { "/ControleurPrincipal", "/controleur.html" })
public class ControleurPrincipal extends HttpServlet {
	private static final long serialVersionUID = 1L;

	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		traiter(request, response);
	}

	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		traiter(request, response);
	}

	/**
	 * Aiguille la requête selon {@code idaction} puis affiche la page JSP renvoyée par la classe métier.
	 */
	private void traiter(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		// les accents des formulaires (POST) doivent être lus en UTF-8
		request.setCharacterEncoding("UTF-8");

		// variable locale : une seule servlet traite toutes les requêtes en même temps
		String pagejsp = Metier.PAGE_ERREUR;
		String idaction = request.getParameter("idaction");
		if (idaction == null) {
			idaction = "";
		}

		// utilisateur connecté (le FiltreAuthentification garantit qu'il y en a un)
		HttpSession session = request.getSession(false);
		Utilisateur utilisateur = session == null ? null
				: (Utilisateur) session.getAttribute(ConnexionControleur.SESSION_UTILISATEUR);

		// Droits : les actions de modification et d'administration sont réservées à l'administrateur
		if (!Droits.autorise(utilisateur, idaction)) {
			response.setStatus(HttpServletResponse.SC_FORBIDDEN);
			request.setAttribute("erreur", "Action réservée à l'administrateur.");
		}
		// Un ajout, une modification ou une suppression ne part jamais d'un simple lien (GET) : seulement d'un formulaire (POST)
		else if (Droits.modifieDonnees(idaction) && !"POST".equals(request.getMethod())) {
			request.setAttribute("erreur", "Une modification doit être envoyée depuis un formulaire.");
		}

		/* ---------- Administration ---------- */
		else if (idaction.equals("admintableaudebord")) {
			pagejsp = AdminMetier.processTableauDeBord(request);
		} else if (idaction.equals("admincomptes")) {
			pagejsp = AdminMetier.processComptes(request);
		} else if (idaction.equals("addCompte")) {
			pagejsp = AdminMetier.processAddCompte(request);
		} else if (idaction.equals("updateRoleCompte")) {
			pagejsp = AdminMetier.processUpdateRole(request);
		} else if (idaction.equals("updateMotDePasseCompte")) {
			pagejsp = AdminMetier.processUpdateMotDePasse(request);
		} else if (idaction.equals("deleteCompte")) {
			pagejsp = AdminMetier.processDeleteCompte(request);
		}

		/* ---------- Élèves ---------- */
		else if (idaction.equals("getallEleves")) {
			pagejsp = EleveMetier.processGetAll(request);
		} else if (idaction.equals("getelevebynum")) {
			pagejsp = EleveMetier.processGetByNum(request);
		} else if (idaction.equals("getelevesbynom")) {
			pagejsp = EleveMetier.processGetByNom(request);
		} else if (idaction.equals("formaddeleve")) {
			pagejsp = EleveMetier.processFormAdd(request);
		} else if (idaction.equals("addEleve")) {
			pagejsp = EleveMetier.processAdd(request);
		} else if (idaction.equals("formupdateeleve")) {
			pagejsp = EleveMetier.processFormUpdate(request);
		} else if (idaction.equals("updateEleve")) {
			pagejsp = EleveMetier.processUpdate(request);
		} else if (idaction.equals("deleteEleve")) {
			pagejsp = EleveMetier.processDelete(request);
		}

		/* ---------- Chambres ---------- */
		else if (idaction.equals("getallChambres")) {
			pagejsp = ChambreMetier.processGetAll(request);
		} else if (idaction.equals("getchambreslibres")) {
			pagejsp = ChambreMetier.processGetLibres(request);
		} else if (idaction.equals("getchambrebyno")) {
			pagejsp = ChambreMetier.processGetByNo(request);
		} else if (idaction.equals("formaddchambre")) {
			pagejsp = ChambreMetier.processFormAdd(request);
		} else if (idaction.equals("addChambre")) {
			pagejsp = ChambreMetier.processAdd(request);
		} else if (idaction.equals("formupdatechambre")) {
			pagejsp = ChambreMetier.processFormUpdate(request);
		} else if (idaction.equals("updateChambre")) {
			pagejsp = ChambreMetier.processUpdate(request);
		} else if (idaction.equals("deleteChambre")) {
			pagejsp = ChambreMetier.processDelete(request);
		}

		/* ---------- Livres ---------- */
		else if (idaction.equals("getallLivres")) {
			pagejsp = LivreMetier.processGetAll(request);
		} else if (idaction.equals("getlivresdispo")) {
			pagejsp = LivreMetier.processGetDispo(request);
		} else if (idaction.equals("getlivresbyeleve")) {
			pagejsp = LivreMetier.processGetByEleve(request);
		} else if (idaction.equals("getlivrebycote")) {
			pagejsp = LivreMetier.processGetByCote(request);
		} else if (idaction.equals("formaddlivre")) {
			pagejsp = LivreMetier.processFormAdd(request);
		} else if (idaction.equals("addLivre")) {
			pagejsp = LivreMetier.processAdd(request);
		} else if (idaction.equals("formupdatelivre")) {
			pagejsp = LivreMetier.processFormUpdate(request);
		} else if (idaction.equals("updateLivre")) {
			pagejsp = LivreMetier.processUpdate(request);
		} else if (idaction.equals("deleteLivre")) {
			pagejsp = LivreMetier.processDelete(request);
		}

		/* ---------- UV ---------- */
		else if (idaction.equals("getallUvs")) {
			pagejsp = UvMetier.processGetAll(request);
		} else if (idaction.equals("getuvbycode")) {
			pagejsp = UvMetier.processGetByCode(request);
		} else if (idaction.equals("getuvsbynbh")) {
			pagejsp = UvMetier.processGetByNbh(request);
		} else if (idaction.equals("formadduv")) {
			pagejsp = UvMetier.processFormAdd(request);
		} else if (idaction.equals("addUv")) {
			pagejsp = UvMetier.processAdd(request);
		} else if (idaction.equals("formupdateuv")) {
			pagejsp = UvMetier.processFormUpdate(request);
		} else if (idaction.equals("updateUv")) {
			pagejsp = UvMetier.processUpdate(request);
		} else if (idaction.equals("deleteUv")) {
			pagejsp = UvMetier.processDelete(request);
		}

		/* ---------- Inscriptions ---------- */
		else if (idaction.equals("getallInscriptions")) {
			pagejsp = InscritMetier.processGetAll(request);
		} else if (idaction.equals("getinscriptionsbyeleve")) {
			pagejsp = InscritMetier.processGetByEleve(request);
		} else if (idaction.equals("getinscriptionsbyuv")) {
			pagejsp = InscritMetier.processGetByUv(request);
		} else if (idaction.equals("formaddinscription")) {
			pagejsp = InscritMetier.processFormAdd(request);
		} else if (idaction.equals("addInscription")) {
			pagejsp = InscritMetier.processAdd(request);
		} else if (idaction.equals("formupdatenote")) {
			pagejsp = InscritMetier.processFormNote(request);
		} else if (idaction.equals("updateNote")) {
			pagejsp = InscritMetier.processUpdateNote(request);
		} else if (idaction.equals("deleteInscription")) {
			pagejsp = InscritMetier.processDelete(request);
		}

		/* ---------- Action absente ou inconnue ---------- */
		else {
			request.setAttribute("erreur", "Action inconnue.");
		}

		// Transmission de la requête (avec ses attributs) à la vue JSP
		RequestDispatcher dispatcher = request.getRequestDispatcher(pagejsp);
		dispatcher.forward(request, response);
	}
}
