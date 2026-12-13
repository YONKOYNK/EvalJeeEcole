<%@ page contentType="text/html;charset=UTF-8" %>
<jsp:include page="/WEB-INF/vues/entete.jsp" />
<h1>Bienvenue <c:out value="${sessionScope.utilisateur.login}" /></h1>
<p>Application de gestion d'une école : choisissez une rubrique.</p>
<p class="info">
	Connecté depuis <fmt:formatDate value="${sessionScope.heureConnexion}" pattern="HH:mm" />
	<c:choose>
		<%-- date lue dans le cookie ecole_derniere_connexion au moment de la connexion --%>
		<c:when test="${not empty sessionScope.derniereConnexion}">
			· connexion précédente le <fmt:formatDate value="${sessionScope.derniereConnexion}" pattern="dd/MM/yyyy 'à' HH:mm" />
		</c:when>
		<c:otherwise>· première connexion sur ce navigateur</c:otherwise>
	</c:choose>
</p>
<div class="tuiles">
	<div class="tuile"><h2>Élèves</h2><p>Fiches, recherche, ajout, modification.</p>
		<app:lien idaction="getallEleves" libelle="Voir les élèves" classe="bouton" /></div>
	<div class="tuile"><h2>Chambres</h2><p>Chambres libres et occupées, prix.</p>
		<app:lien idaction="getallChambres" libelle="Voir les chambres" classe="bouton" /></div>
	<div class="tuile"><h2>Livres</h2><p>Bibliothèque, emprunts et retours.</p>
		<app:lien idaction="getallLivres" libelle="Voir les livres" classe="bouton" /></div>
	<div class="tuile"><h2>UV</h2><p>Unités de valeur et coordinateurs.</p>
		<app:lien idaction="getallUvs" libelle="Voir les UV" classe="bouton" /></div>
	<div class="tuile"><h2>Inscriptions</h2><p>Élèves inscrits aux UV, notes.</p>
		<app:lien idaction="getallInscriptions" libelle="Voir les inscriptions" classe="bouton" /></div>
</div>
<jsp:include page="/WEB-INF/vues/pied.jsp" />
