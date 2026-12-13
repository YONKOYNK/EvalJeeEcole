<%@ page contentType="text/html;charset=UTF-8" %>
<jsp:include page="/WEB-INF/vues/entete.jsp" />
<h1><c:out value="${titre}" /></h1>

<div class="barre">
	<app:lien idaction="formaddeleve" libelle="+ Nouvel élève" classe="bouton" />
	<app:lien idaction="getallEleves" libelle="Tous" classe="bouton bouton-clair" />
</div>
<div class="recherches">
	<form method="get" action="${pageContext.request.contextPath}/ControleurPrincipal">
		<input type="hidden" name="idaction" value="getelevebynum" />
		<label>Par numéro <input type="text" name="numelev" required /></label>
		<button type="submit" class="bouton">Chercher</button>
	</form>
	<form method="get" action="${pageContext.request.contextPath}/ControleurPrincipal">
		<input type="hidden" name="idaction" value="getelevesbynom" />
		<label>Par nom <input type="text" name="nomelev" required /></label>
		<button type="submit" class="bouton">Chercher</button>
	</form>
</div>

<c:choose>
<c:when test="${empty eleves}"><p class="vide">Aucun élève.</p></c:when>
<c:otherwise>
<table class="tableau">
	<thead><tr><th>Numéro</th><th>Nom</th><th>Âge</th><th>Adresse</th><th>Chambre</th><th>Actions</th></tr></thead>
	<tbody>
	<c:forEach items="${eleves}" var="e">
		<tr>
			<td><c:out value="${e.num}" /></td>
			<td><c:out value="${e.nom}" /></td>
			<td><c:out value="${e.age}" /></td>
			<td><c:out value="${e.adresse}" /></td>
			<td><c:out value="${e.no}" /></td>
			<td class="actions">
				<app:lien idaction="getelevebynum" libelle="Fiche" n1="numelev" v1="${e.num}" />
				<app:lien idaction="formupdateeleve" libelle="Modifier" n1="numelev" v1="${e.num}" />
				<app:bouton idaction="deleteEleve" libelle="Supprimer" classe="bouton-danger" n1="numelev" v1="${e.num}"
					confirmation="Supprimer cet élève ? Sa chambre sera libérée, ses livres rendus et ses inscriptions supprimées." />
			</td>
		</tr>
	</c:forEach>
	</tbody>
</table>
</c:otherwise>
</c:choose>
<jsp:include page="/WEB-INF/vues/pied.jsp" />
