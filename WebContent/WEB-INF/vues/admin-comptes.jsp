<%@ page contentType="text/html;charset=UTF-8" %>
<jsp:include page="/WEB-INF/vues/entete.jsp" />
<h1>Comptes utilisateurs</h1>
<p class="info">
	<strong>Administrateur</strong> : consultation et modification de toutes les données, tableau de bord, comptes.
	<strong>Utilisateur</strong> : consultation seulement (les boutons de modification ne lui sont pas affichés
	et le serveur refuse ces actions).
</p>
<div class="barre">
	<app:lien idaction="admintableaudebord" libelle="Retour au tableau de bord" classe="bouton bouton-clair" />
</div>

<h2>Nouveau compte</h2>
<form method="post" action="${pageContext.request.contextPath}/ControleurPrincipal" class="formulaire">
	<input type="hidden" name="idaction" value="addCompte" />
	<label>Identifiant * <input type="text" name="login" maxlength="50" pattern="[A-Za-z0-9._\-]{3,50}" required
		value="<c:out value='${nouveauLogin}'/>" title="3 à 50 caractères : lettres sans accent, chiffres, . _ -" /></label>
	<label>Mot de passe * (8 caractères minimum)
		<input type="password" name="motdepasse" minlength="8" maxlength="100" autocomplete="new-password" required /></label>
	<label>Rôle
		<select name="role">
			<c:forEach items="${roles}" var="r"><option value="${r}" <c:if test="${r == 'UTILISATEUR'}">selected</c:if>><c:out value="${r}" /></option></c:forEach>
		</select>
	</label>
	<div class="barre"><button type="submit" class="bouton">Créer le compte</button></div>
</form>

<h2>Comptes existants</h2>
<table class="tableau">
	<thead><tr><th>Identifiant</th><th>Rôle</th><th>Nouveau mot de passe</th><th>Actions</th></tr></thead>
	<tbody>
	<c:forEach items="${comptes}" var="u">
		<c:set var="moi" value="${u.login == sessionScope.utilisateur.login}" />
		<tr>
			<td><c:out value="${u.login}" /><c:if test="${moi}"> <span class="etiquette libre">vous</span></c:if></td>
			<td>
				<c:choose>
					<%-- on ne peut pas changer son propre rôle : il reste toujours au moins un administrateur --%>
					<c:when test="${moi}"><c:out value="${u.libelleRole}" /></c:when>
					<c:otherwise>
						<form method="post" action="${pageContext.request.contextPath}/ControleurPrincipal" class="enligne">
							<input type="hidden" name="idaction" value="updateRoleCompte" />
							<input type="hidden" name="login" value="<c:out value='${u.login}'/>" />
							<select name="role" aria-label="Rôle de ${u.login}">
								<c:forEach items="${roles}" var="r"><option value="${r}" <c:if test="${r == u.role}">selected</c:if>><c:out value="${r}" /></option></c:forEach>
							</select>
							<button type="submit" class="bouton bouton-clair">Changer</button>
						</form>
					</c:otherwise>
				</c:choose>
			</td>
			<td>
				<form method="post" action="${pageContext.request.contextPath}/ControleurPrincipal" class="enligne">
					<input type="hidden" name="idaction" value="updateMotDePasseCompte" />
					<input type="hidden" name="login" value="<c:out value='${u.login}'/>" />
					<input type="password" name="motdepasse" minlength="8" maxlength="100" autocomplete="new-password" required
						aria-label="Nouveau mot de passe de ${u.login}" placeholder="8 caractères min." />
					<button type="submit" class="bouton bouton-clair">Changer</button>
				</form>
			</td>
			<td class="actions">
				<c:if test="${not moi}">
					<app:bouton idaction="deleteCompte" libelle="Supprimer" classe="bouton-danger" n1="login" v1="${u.login}"
						confirmation="Supprimer ce compte ? La personne ne pourra plus se connecter." />
				</c:if>
			</td>
		</tr>
	</c:forEach>
	</tbody>
</table>
<jsp:include page="/WEB-INF/vues/pied.jsp" />
