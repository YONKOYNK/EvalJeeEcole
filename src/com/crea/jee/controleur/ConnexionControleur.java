package com.crea.jee.controleur;

import java.io.IOException;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Date;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.crea.jee.metier.ConnexionMetier;
import com.crea.jee.metier.ConnexionMetier.Authentification;
import com.crea.jee.metier.Metier;
import com.crea.jee.metier.Saisie;

/**
 * Contrôleur de connexion et de déconnexion.
 * <ul>
 *   <li>{@code GET  /connexion} : affiche le formulaire (identifiant pré-rempli grâce au cookie) ;</li>
 *   <li>{@code POST /connexion} : vérifie les identifiants, ouvre la session, écrit les cookies ;</li>
 *   <li>{@code POST /deconnexion} : invalide la session.</li>
 * </ul>
 * <p>
 * Données gardées en <b>session</b> : {@code utilisateur} (compte connecté, sans mot de passe),
 * {@code heureConnexion}, {@code derniereConnexion} (lue dans le cookie), {@code pageDemandee}.
 * <p>
 * <b>Cookies</b> : {@code ecole_login} (identifiant, 30 jours, seulement si « Se souvenir de moi »
 * est coché) et {@code ecole_derniere_connexion} (date de la connexion précédente, 1 an).
 * Les deux sont {@code HttpOnly} : le JavaScript de la page ne peut pas les lire.
 */
@WebServlet(urlPatterns = { ConnexionControleur.URL_CONNEXION, ConnexionControleur.URL_DECONNEXION })
public class ConnexionControleur extends HttpServlet {
	private static final long serialVersionUID = 1L;

	/** Adresse du formulaire de connexion (publique). */
	public static final String URL_CONNEXION = "/connexion";
	/** Adresse de la déconnexion. */
	public static final String URL_DECONNEXION = "/deconnexion";
	/** Nom de l'attribut de session qui contient l'utilisateur connecté. */
	public static final String SESSION_UTILISATEUR = "utilisateur";
	/** Nom de l'attribut de session qui garde la page demandée avant la connexion. */
	public static final String SESSION_PAGE_DEMANDEE = "pageDemandee";

	private static final String PAGE_CONNEXION = Metier.VUES + "connexion.jsp";
	private static final String COOKIE_LOGIN = "ecole_login";
	private static final String COOKIE_DERNIERE_CONNEXION = "ecole_derniere_connexion";
	private static final int TRENTE_JOURS = 30 * 24 * 60 * 60;
	private static final int UN_AN = 365 * 24 * 60 * 60;

	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		if (URL_DECONNEXION.equals(request.getServletPath())) {
			// la déconnexion ne se fait qu'en POST (bouton du menu) : un simple lien renvoie à l'accueil
			response.sendRedirect(request.getContextPath() + "/index.jsp");
			return;
		}
		if (utilisateurConnecte(request)) {
			response.sendRedirect(request.getContextPath() + "/index.jsp");
			return;
		}
		if (request.getParameter("deconnecte") != null) {
			request.setAttribute("message", "Vous êtes déconnecté.");
		} else if (request.getParameter("expiree") != null) {
			request.setAttribute("erreur", "Votre session a expiré : reconnectez-vous.");
		}
		// identifiant mémorisé par le cookie « Se souvenir de moi »
		String loginMemorise = lireCookie(request, COOKIE_LOGIN);
		request.setAttribute("login", loginMemorise);
		request.setAttribute("souvenir", loginMemorise != null);
		request.getRequestDispatcher(PAGE_CONNEXION).forward(request, response);
	}

	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		request.setCharacterEncoding("UTF-8");
		if (URL_DECONNEXION.equals(request.getServletPath())) {
			deconnecter(request, response);
		} else {
			connecter(request, response);
		}
	}

	// vérifie les identifiants puis ouvre la session
	private void connecter(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		String login = Saisie.texte(request.getParameter("login"));
		String motDePasse = request.getParameter("motdepasse");
		boolean souvenir = request.getParameter("souvenir") != null;
		request.setAttribute("login", login);
		request.setAttribute("souvenir", souvenir);

		if (login == null || motDePasse == null || motDePasse.isEmpty()) {
			afficherErreur(request, response, "Saisissez votre identifiant et votre mot de passe.");
			return;
		}
		Authentification resultat = ConnexionMetier.authentifier(login, motDePasse);
		switch (resultat.resultat()) {
		case BASE_INACCESSIBLE:
			afficherErreur(request, response, "La base de données est inaccessible. Vérifiez que MySQL est démarré.");
			return;
		case REFUSEE:
			afficherErreur(request, response, "Identifiant ou mot de passe incorrect.");
			return;
		default:
			break;
		}

		// page que l'utilisateur voulait voir avant d'être renvoyé ici
		HttpSession ancienne = request.getSession(false);
		String pageDemandee = null;
		if (ancienne != null) {
			pageDemandee = (String) ancienne.getAttribute(SESSION_PAGE_DEMANDEE);
			// nouvelle session à chaque connexion : un identifiant de session obtenu avant
			// la connexion (fixation de session) ne donne aucun droit
			ancienne.invalidate();
		}
		HttpSession session = request.getSession(true);
		session.setAttribute(SESSION_UTILISATEUR, resultat.utilisateur());
		session.setAttribute("heureConnexion", new Date());

		// cookie de la connexion précédente : on lit l'ancienne date avant d'écrire la nouvelle
		Date precedente = lireDate(lireCookie(request, COOKIE_DERNIERE_CONNEXION));
		if (precedente != null) {
			session.setAttribute("derniereConnexion", precedente);
		}
		ecrireCookie(request, response, COOKIE_DERNIERE_CONNEXION, String.valueOf(System.currentTimeMillis()), UN_AN);

		// cookie « Se souvenir de moi » : écrit si la case est cochée, effacé sinon
		if (souvenir) {
			ecrireCookie(request, response, COOKIE_LOGIN, login, TRENTE_JOURS);
		} else {
			ecrireCookie(request, response, COOKIE_LOGIN, "", 0);
		}

		// redirection (et non forward) : actualiser la page ne renvoie pas le mot de passe
		response.sendRedirect(destinationSure(request, pageDemandee));
	}

	// ferme la session et revient au formulaire de connexion
	private void deconnecter(HttpServletRequest request, HttpServletResponse response) throws IOException {
		HttpSession session = request.getSession(false);
		if (session != null) {
			session.invalidate();
		}
		// on efface aussi le cookie de session : sinon le prochain passage croirait à une session expirée
		String nomCookieSession = request.getServletContext().getSessionCookieConfig().getName();
		ecrireCookie(request, response, nomCookieSession == null ? "JSESSIONID" : nomCookieSession, "", 0);
		response.sendRedirect(request.getContextPath() + URL_CONNEXION + "?deconnecte");
	}

	private void afficherErreur(HttpServletRequest request, HttpServletResponse response, String message)
			throws ServletException, IOException {
		request.setAttribute("erreur", message);
		request.getRequestDispatcher(PAGE_CONNEXION).forward(request, response);
	}

	private static boolean utilisateurConnecte(HttpServletRequest request) {
		HttpSession session = request.getSession(false);
		return session != null && session.getAttribute(SESSION_UTILISATEUR) != null;
	}

	// n'accepte qu'une adresse de l'application (pas de redirection vers un autre site)
	private static String destinationSure(HttpServletRequest request, String pageDemandee) {
		String racine = request.getContextPath() + "/";
		if (pageDemandee != null && pageDemandee.startsWith(racine) && !pageDemandee.startsWith("//")) {
			return pageDemandee;
		}
		return request.getContextPath() + "/index.jsp";
	}

	// --- cookies ---

	private static String lireCookie(HttpServletRequest request, String nom) {
		Cookie[] cookies = request.getCookies();
		if (cookies == null) {
			return null;
		}
		for (Cookie cookie : cookies) {
			if (nom.equals(cookie.getName()) && cookie.getValue() != null && !cookie.getValue().isEmpty()) {
				try {
					return URLDecoder.decode(cookie.getValue(), StandardCharsets.UTF_8);
				} catch (IllegalArgumentException e) {
					return null;
				}
			}
		}
		return null;
	}

	private static void ecrireCookie(HttpServletRequest request, HttpServletResponse response, String nom,
			String valeur, int dureeSecondes) {
		// la valeur est encodée : un cookie ne peut pas contenir d'espaces, de virgules ou d'accents
		Cookie cookie = new Cookie(nom, URLEncoder.encode(valeur, StandardCharsets.UTF_8));
		cookie.setMaxAge(dureeSecondes); // 0 = supprimer le cookie
		cookie.setHttpOnly(true);
		cookie.setSecure(request.isSecure());
		String chemin = request.getContextPath();
		cookie.setPath(chemin.isEmpty() ? "/" : chemin);
		response.addCookie(cookie);
	}

	private static Date lireDate(String millis) {
		if (millis == null) {
			return null;
		}
		try {
			return new Date(Long.parseLong(millis));
		} catch (NumberFormatException e) {
			return null;
		}
	}
}
