<%@ page contentType="text/html;charset=UTF-8" %>
<jsp:include page="/WEB-INF/vues/entete.jsp" />
<%-- Page utilisée de deux façons :
     1. par le contrôleur (action inconnue, interdite, erreur SQL) : le message est dans l'attribut "erreur", affiché par entete.jsp ;
     2. comme page d'erreur du serveur (web.xml, <error-page>) : Tomcat fournit alors le code HTTP. --%>
<c:set var="codeHttp" value="${requestScope['javax.servlet.error.status_code']}" />
<c:choose>
	<c:when test="${codeHttp == 404}">
		<h1>Page introuvable</h1>
		<p>L'adresse demandée n'existe pas dans l'application.</p>
	</c:when>
	<c:when test="${not empty codeHttp}">
		<h1>Erreur interne</h1>
		<p>Une erreur inattendue s'est produite. Elle a été enregistrée dans le journal du serveur.</p>
	</c:when>
	<c:otherwise>
		<h1>Une erreur est survenue</h1>
		<p>L'action demandée n'a pas pu être traitée.</p>
	</c:otherwise>
</c:choose>
<p><a class="bouton" href="${pageContext.request.contextPath}/index.jsp">Retour à l'accueil</a></p>
<jsp:include page="/WEB-INF/vues/pied.jsp" />
