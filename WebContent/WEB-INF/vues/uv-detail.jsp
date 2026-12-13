<%@ page contentType="text/html;charset=UTF-8" %>
<jsp:include page="/WEB-INF/vues/entete.jsp" />
<h1>UV <c:out value="${uv.code}" /></h1>

<table class="tableau fiche">
	<tr><th>Code</th><td><c:out value="${uv.code}" /></td></tr>
	<tr><th>Intitulé</th><td><c:out value="${uv.intitule}" /></td></tr>
	<tr><th>Nombre d'heures</th><td><c:out value="${uv.nbh}" /></td></tr>
	<tr><th>Crédits ECTS</th><td><c:out value="${uv.credits}" /></td></tr>
	<tr><th>Coordinateur</th><td><c:out value="${uv.coord}" /></td></tr>
	<tr><th>Inscrits / places</th><td><app:places uv="${uv}" /></td></tr>
</table>
<div class="barre">
	<app:lien idaction="formupdateuv" libelle="Modifier" classe="bouton" n1="codeuv" v1="${uv.code}" />
	<app:bouton idaction="deleteUv" libelle="Supprimer" classe="bouton-danger" n1="codeuv" v1="${uv.code}" confirmation="Supprimer cette UV et ses inscriptions ?" />
	<app:lien idaction="getallUvs" libelle="Retour à la liste" classe="bouton bouton-clair" />
</div>

<h2>Élèves inscrits</h2>
<c:choose>
	<c:when test="${empty inscriptions}"><p class="vide">Aucun élève inscrit.</p></c:when>
	<c:otherwise>
		<table class="tableau">
			<thead><tr><th>Élève</th><th>Note</th></tr></thead>
			<tbody>
			<c:forEach items="${inscriptions}" var="i">
				<tr>
					<td><app:lien idaction="getelevebynum" libelle="${i.num}" n1="numelev" v1="${i.num}" /></td>
					<td><c:out value="${i.note}" default="pas encore de note" /></td>
				</tr>
			</c:forEach>
			</tbody>
		</table>
	</c:otherwise>
</c:choose>
<jsp:include page="/WEB-INF/vues/pied.jsp" />
