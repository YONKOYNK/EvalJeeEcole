<%@ page contentType="text/html;charset=UTF-8" %>
<jsp:include page="/WEB-INF/vues/entete.jsp" />
<h1><c:out value="${titre}" /></h1>

<div class="barre">
	<app:lien idaction="formaddinscription" libelle="+ Nouvelle inscription" classe="bouton" />
	<app:lien idaction="getallInscriptions" libelle="Toutes" classe="bouton bouton-clair" />
</div>
<div class="recherches">
	<form method="get" action="${pageContext.request.contextPath}/ControleurPrincipal">
		<input type="hidden" name="idaction" value="getinscriptionsbyeleve" />
		<label>Par élève (n°) <input type="text" name="numelev" required /></label>
		<button type="submit" class="bouton">Chercher</button>
	</form>
	<form method="get" action="${pageContext.request.contextPath}/ControleurPrincipal">
		<input type="hidden" name="idaction" value="getinscriptionsbyuv" />
		<label>Par UV (code) <input type="text" name="codeuv" required /></label>
		<button type="submit" class="bouton">Chercher</button>
	</form>
</div>

<c:choose>
<c:when test="${empty inscriptions}"><p class="vide">Aucune inscription.</p></c:when>
<c:otherwise>
<table class="tableau">
	<thead><tr><th>UV</th><th>Élève</th><th>Note</th><th>Actions</th></tr></thead>
	<tbody>
	<c:forEach items="${inscriptions}" var="i">
		<tr>
			<td><app:lien idaction="getuvbycode" libelle="${i.code}" n1="codeuv" v1="${i.code}" /></td>
			<td><app:lien idaction="getelevebynum" libelle="${i.num}" n1="numelev" v1="${i.num}" /></td>
			<td><c:out value="${i.note}" default="pas encore de note" /></td>
			<td class="actions">
				<app:lien idaction="formupdatenote" libelle="Modifier la note" n1="numelev" v1="${i.num}" n2="codeuv" v2="${i.code}" />
				<app:bouton idaction="deleteInscription" libelle="Supprimer" classe="bouton-danger" n1="numelev" v1="${i.num}" n2="codeuv" v2="${i.code}"
					confirmation="Supprimer cette inscription ?" />
			</td>
		</tr>
	</c:forEach>
	</tbody>
</table>
</c:otherwise>
</c:choose>
<jsp:include page="/WEB-INF/vues/pied.jsp" />
