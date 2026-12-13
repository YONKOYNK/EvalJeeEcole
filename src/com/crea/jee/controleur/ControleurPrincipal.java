package com.crea.jee.controleur;

import static java.util.Map.entry;

import java.io.IOException;
import java.util.Map;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.crea.jee.dao.DAOException;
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
 * Toutes les pages passent par lui : il lit le paramètre {@code idaction}, vérifie les droits,
 * appelle la méthode métier associée dans la table {@link #ACTIONS}, puis transmet la requête
 * à la page JSP renvoyée (la vue) avec un <b>forward</b>.
 * <p>
 * Après une modification réussie (POST), la méthode métier demande au contraire une <b>redirection</b>
 * ({@code Metier.rediriger}) : modèle Post / Redirect / Get, pas de double soumission avec F5.
 * <ul>
 *   <li>Modèle : packages {@code models} et {@code dao} ;</li>
 *   <li>Vue : pages JSP dans {@code WEB-INF/vues} ;</li>
 *   <li>Contrôleur : cette classe + les classes du package {@code metier}.</li>
 * </ul>
 */
@WebServlet(urlPatterns = { "/ControleurPrincipal", "/controleur.html" })
public class ControleurPrincipal extends HttpServlet {
	private static final long serialVersionUID = 1L;

	/** Une action : reçoit la requête, la remplit, et renvoie le chemin de la JSP à afficher. */
	@FunctionalInterface
	private interface Action {
		String executer(HttpServletRequest request);
	}

	/** Table de routage : nom de l'action ({@code idaction}) → méthode métier. */
	private static final Map<String, Action> ACTIONS = Map.ofEntries(
			/* ---------- Élèves ---------- */
			entry("getallEleves", EleveMetier::processGetAll),
			entry("getelevebynum", EleveMetier::processGetByNum),
			entry("getelevesbynom", EleveMetier::processGetByNom),
			entry("formaddeleve", EleveMetier::processFormAdd),
			entry("addEleve", EleveMetier::processAdd),
			entry("formupdateeleve", EleveMetier::processFormUpdate),
			entry("updateEleve", EleveMetier::processUpdate),
			entry("deleteEleve", EleveMetier::processDelete),
			entry("updateChambreEleve", EleveMetier::processUpdateChambre),
			/* ---------- Chambres ---------- */
			entry("getallChambres", ChambreMetier::processGetAll),
			entry("getchambreslibres", ChambreMetier::processGetLibres),
			entry("getchambrebyno", ChambreMetier::processGetByNo),
			entry("formaddchambre", ChambreMetier::processFormAdd),
			entry("addChambre", ChambreMetier::processAdd),
			entry("formupdatechambre", ChambreMetier::processFormUpdate),
			entry("updateChambre", ChambreMetier::processUpdate),
			entry("deleteChambre", ChambreMetier::processDelete),
			/* ---------- Livres ---------- */
			entry("getallLivres", LivreMetier::processGetAll),
			entry("getlivresdispo", LivreMetier::processGetDispo),
			entry("getlivresbyeleve", LivreMetier::processGetByEleve),
			entry("getlivrebycote", LivreMetier::processGetByCote),
			entry("formaddlivre", LivreMetier::processFormAdd),
			entry("addLivre", LivreMetier::processAdd),
			entry("formupdatelivre", LivreMetier::processFormUpdate),
			entry("updateLivre", LivreMetier::processUpdate),
			entry("deleteLivre", LivreMetier::processDelete),
			entry("addEmprunt", LivreMetier::processEmprunter),
			entry("updateRetourLivre", LivreMetier::processRendre),
			/* ---------- UV ---------- */
			entry("getallUvs", UvMetier::processGetAll),
			entry("getuvbycode", UvMetier::processGetByCode),
			entry("getuvsbynbh", UvMetier::processGetByNbh),
			entry("formadduv", UvMetier::processFormAdd),
			entry("addUv", UvMetier::processAdd),
			entry("formupdateuv", UvMetier::processFormUpdate),
			entry("updateUv", UvMetier::processUpdate),
			entry("deleteUv", UvMetier::processDelete),
			/* ---------- Inscriptions ---------- */
			entry("getallInscriptions", InscritMetier::processGetAll),
			entry("getinscriptionsbyeleve", InscritMetier::processGetByEleve),
			entry("getinscriptionsbyuv", InscritMetier::processGetByUv),
			entry("formaddinscription", InscritMetier::processFormAdd),
			entry("addInscription", InscritMetier::processAdd),
			entry("formupdatenote", InscritMetier::processFormNote),
			entry("updateNote", InscritMetier::processUpdateNote),
			entry("deleteInscription", InscritMetier::processDelete),
			/* ---------- Administration ---------- */
			entry("admintableaudebord", AdminMetier::processTableauDeBord),
			entry("admincomptes", AdminMetier::processComptes),
			entry("addCompte", AdminMetier::processAddCompte),
			entry("updateRoleCompte", AdminMetier::processUpdateRole),
			entry("updateMotDePasseCompte", AdminMetier::processUpdateMotDePasse),
			entry("deleteCompte", AdminMetier::processDeleteCompte));

	// messages gardés en session le temps d'une redirection (« messages flash »)
	private static final String FLASH_MESSAGE = "flashMessage";
	private static final String FLASH_ERREUR = "flashErreur";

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
	 * Vérifie l'action demandée, l'exécute, puis affiche la page JSP renvoyée par la classe métier.
	 */
	private void traiter(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		// les accents des formulaires (POST) doivent être lus en UTF-8
		request.setCharacterEncoding("UTF-8");
		// message laissé par l'action précédente avant sa redirection : affiché une seule fois
		lireMessagesFlash(request);

		String idaction = request.getParameter("idaction");
		Action action = idaction == null ? null : ACTIONS.get(idaction);
		// variable locale : une seule servlet traite toutes les requêtes en même temps
		String pagejsp = Metier.PAGE_ERREUR;

		if (action == null) {
			response.setStatus(HttpServletResponse.SC_NOT_FOUND);
			request.setAttribute("erreur", "Action inconnue.");
		}
		// Droits : les actions de modification et d'administration sont réservées à l'administrateur
		else if (!Droits.autorise(utilisateurConnecte(request), idaction)) {
			response.setStatus(HttpServletResponse.SC_FORBIDDEN);
			request.setAttribute("erreur", "Action réservée à l'administrateur.");
		}
		// Un ajout, une modification ou une suppression ne part jamais d'un simple lien (GET) : seulement d'un formulaire (POST)
		else if (Droits.modifieDonnees(idaction) && !"POST".equals(request.getMethod())) {
			response.setStatus(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
			request.setAttribute("erreur", "Une modification doit être envoyée depuis un formulaire.");
		} else {
			try {
				pagejsp = action.executer(request);
			} catch (DAOException e) {
				// erreur SQL : la transaction en cours a été annulée (Metier.enTransaction), rien n'est enregistré.
				// Le détail technique va dans le journal du serveur, pas à l'écran.
				log("Erreur de base de données pendant l'action " + idaction, e);
				response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
				request.setAttribute("erreur",
						"Erreur de base de données : l'opération a été annulée et aucune modification n'a été enregistrée.");
				pagejsp = Metier.PAGE_ERREUR;
			}
		}

		// Post / Redirect / Get : après une modification réussie, redirection vers une page de consultation
		if (pagejsp.startsWith(Metier.REDIRECTION)) {
			rediriger(request, response, pagejsp.substring(Metier.REDIRECTION.length()));
			return;
		}
		// Sinon (consultation, ou formulaire réaffiché avec une erreur) : transmission de la requête à la vue JSP
		RequestDispatcher dispatcher = request.getRequestDispatcher(pagejsp);
		dispatcher.forward(request, response);
	}

	/**
	 * Redirige le navigateur vers {@code ControleurPrincipal?<parametres>} avec le code HTTP 303 (« See Other » :
	 * le navigateur refait une requête GET). Les messages de la requête sont gardés en session pour la page suivante.
	 */
	private static void rediriger(HttpServletRequest request, HttpServletResponse response, String parametres) {
		HttpSession session = request.getSession();
		Object message = request.getAttribute("message");
		Object erreur = request.getAttribute("erreur");
		if (message != null) {
			session.setAttribute(FLASH_MESSAGE, message);
		}
		if (erreur != null) {
			session.setAttribute(FLASH_ERREUR, erreur);
		}
		response.setStatus(HttpServletResponse.SC_SEE_OTHER);
		response.setHeader("Location", request.getContextPath() + "/ControleurPrincipal?" + parametres);
	}

	// déplace les messages flash de la session vers la requête (ils disparaissent de la session)
	private static void lireMessagesFlash(HttpServletRequest request) {
		HttpSession session = request.getSession(false);
		if (session == null) {
			return;
		}
		Object message = session.getAttribute(FLASH_MESSAGE);
		if (message != null) {
			request.setAttribute("message", message);
			session.removeAttribute(FLASH_MESSAGE);
		}
		Object erreur = session.getAttribute(FLASH_ERREUR);
		if (erreur != null) {
			request.setAttribute("erreur", erreur);
			session.removeAttribute(FLASH_ERREUR);
		}
	}

	// utilisateur connecté (le FiltreAuthentification garantit qu'il y en a un)
	private static Utilisateur utilisateurConnecte(HttpServletRequest request) {
		HttpSession session = request.getSession(false);
		return session == null ? null : (Utilisateur) session.getAttribute(ConnexionControleur.SESSION_UTILISATEUR);
	}
}
