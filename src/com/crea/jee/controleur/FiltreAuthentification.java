package com.crea.jee.controleur;

import java.io.IOException;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/**
 * Filtre exécuté avant chaque requête : seules la page de connexion et la feuille de style
 * sont accessibles sans être connecté. Toute autre adresse renvoie vers {@code /connexion}.
 * <p>
 * Quand la demande était une simple consultation (GET), l'adresse est gardée en session :
 * après la connexion, l'utilisateur arrive directement sur la page qu'il voulait voir.
 */
@WebFilter("/*")
public class FiltreAuthentification implements Filter {

	@Override
	public void doFilter(ServletRequest req, ServletResponse resp, FilterChain chaine)
			throws IOException, ServletException {
		HttpServletRequest request = (HttpServletRequest) req;
		HttpServletResponse response = (HttpServletResponse) resp;
		String chemin = request.getRequestURI().substring(request.getContextPath().length());

		if (estPublic(chemin)) {
			chaine.doFilter(request, response);
			return;
		}

		HttpSession session = request.getSession(false);
		boolean connecte = session != null && session.getAttribute(ConnexionControleur.SESSION_UTILISATEUR) != null;
		if (connecte) {
			// pages protégées : le navigateur ne doit pas les garder en cache
			// (sinon le bouton « Précédent » les réaffiche après la déconnexion)
			response.setHeader("Cache-Control", "no-store");
			chaine.doFilter(request, response);
			return;
		}

		// non connecté : on retient la page demandée (consultation seulement) puis on renvoie au formulaire
		if ("GET".equals(request.getMethod())) {
			String query = request.getQueryString();
			String pageDemandee = request.getRequestURI() + (query == null ? "" : "?" + query);
			request.getSession(true).setAttribute(ConnexionControleur.SESSION_PAGE_DEMANDEE, pageDemandee);
		}
		boolean expiree = request.getRequestedSessionId() != null && !request.isRequestedSessionIdValid();
		response.sendRedirect(request.getContextPath() + ConnexionControleur.URL_CONNEXION + (expiree ? "?expiree" : ""));
	}

	// adresses accessibles sans connexion
	private static boolean estPublic(String chemin) {
		return chemin.equals(ConnexionControleur.URL_CONNEXION)
				|| chemin.startsWith("/css/")
				|| chemin.equals("/favicon.ico");
	}
}
