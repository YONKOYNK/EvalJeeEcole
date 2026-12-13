<%@ page contentType="text/html;charset=UTF-8" %>
<jsp:include page="/WEB-INF/vues/entete.jsp" />
<h1><c:out value="${titre}" /></h1>

<div class="barre">
	<app:lien idaction="formadduv" libelle="+ Nouvelle UV" classe="bouton" />
	<app:lien idaction="getallUvs" libelle="Toutes" classe="bouton bouton-clair" />
</div>
<div class="recherches">
	<form method="get" action="${pageContext.request.contextPath}/ControleurPrincipal">
		<input type="hidden" name="idaction" value="getuvbycode" />
		<label>Par code <input type="text" name="codeuv" required /></label>
		<button type="submit" class="bouton">Chercher</button>
	</form>
	<form method="get" action="${pageContext.request.contextPath}/ControleurPrincipal">
		<input type="hidden" name="idaction" value="getuvsbynbh" />
		<label>Plus de (heures) <input type="number" name="nbhmin" min="0" required /></label>
		<button type="submit" class="bouton">Chercher</button>
	</form>
</div>

<c:choose>
<c:when test="${empty uvs}"><p class="vide">Aucune UV.</p></c:when>
<c:otherwise>
<table class="tableau">
	<thead><tr><th>Code</th><th>Intitulé</th><th>Heures</th><th>Crédits</th><th>Coordinateur</th><th>Inscrits / places</th><th>Actions</th></tr></thead>
	<tbody>
	<c:forEach items="${uvs}" var="u">
		<tr>
			<td><c:out value="${u.code}" /></td>
			<td><c:out value="${u.intitule}" /></td>
			<td><c:out value="${u.nbh}" /></td>
			<td><c:out value="${u.credits}" /></td>
			<td><c:out value="${u.coord}" /></td>
			<td><app:places uv="${u}" /></td>
			<td class="actions">
				<app:lien idaction="getuvbycode" libelle="Fiche" n1="codeuv" v1="${u.code}" />
				<app:lien idaction="formupdateuv" libelle="Modifier" n1="codeuv" v1="${u.code}" />
				<app:bouton idaction="deleteUv" libelle="Supprimer" classe="bouton-danger" n1="codeuv" v1="${u.code}"
					confirmation="Supprimer cette UV et ses inscriptions ?" />
			</td>
		</tr>
	</c:forEach>
	</tbody>
</table>
</c:otherwise>
</c:choose>
<jsp:include page="/WEB-INF/vues/pied.jsp" />
