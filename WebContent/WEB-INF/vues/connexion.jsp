<%@ page contentType="text/html;charset=UTF-8" %>
<jsp:include page="/WEB-INF/vues/entete.jsp" />
<div class="connexion">
	<h1>Connexion</h1>
	<p class="info">Connectez-vous pour accéder à la gestion de l'école.</p>
	<form method="post" action="${pageContext.request.contextPath}/connexion" class="formulaire">
		<label>Identifiant
			<input type="text" name="login" maxlength="50" autocomplete="username" required
				value="<c:out value='${login}'/>" <c:if test="${empty login}">autofocus</c:if> />
		</label>
		<label>Mot de passe
			<input type="password" name="motdepasse" autocomplete="current-password" required
				<c:if test="${not empty login}">autofocus</c:if> />
		</label>
		<label class="case">
			<input type="checkbox" name="souvenir" <c:if test="${souvenir}">checked</c:if> />
			Se souvenir de mon identifiant (cookie, 30 jours)
		</label>
		<button type="submit" class="bouton">Se connecter</button>
	</form>
</div>
<jsp:include page="/WEB-INF/vues/pied.jsp" />
