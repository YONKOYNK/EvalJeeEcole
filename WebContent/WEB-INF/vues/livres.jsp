<%@ page contentType="text/html;charset=UTF-8" %>
<jsp:include page="/WEB-INF/vues/entete.jsp" />
<h1><c:out value="${titre}" /></h1>

<div class="barre">
	<app:lien idaction="formaddlivre" libelle="+ Nouveau livre" classe="bouton" />
	<app:lien idaction="getallLivres" libelle="Tous" classe="bouton bouton-clair" />
	<app:lien idaction="getlivresdispo" libelle="Livres disponibles" classe="bouton bouton-clair" />
</div>
<div class="recherches">
	<form method="get" action="${pageContext.request.contextPath}/ControleurPrincipal">
		<input type="hidden" name="idaction" value="getlivrebycote" />
		<label>Par cote <input type="text" name="cotelivre" required /></label>
		<button type="submit" class="bouton">Chercher</button>
	</form>
	<form method="get" action="${pageContext.request.contextPath}/ControleurPrincipal">
		<input type="hidden" name="idaction" value="getlivresbyeleve" />
		<label>Empruntés par (n° élève) <input type="text" name="numelev" required /></label>
		<button type="submit" class="bouton">Chercher</button>
	</form>
</div>

<c:choose>
<c:when test="${empty livres}"><p class="vide">Aucun livre.</p></c:when>
<c:otherwise>
<table class="tableau">
	<thead><tr><th>Cote</th><th>Titre</th><th>Emprunteur</th><th>Emprunté le</th><th>Actions</th></tr></thead>
	<tbody>
	<c:forEach items="${livres}" var="l">
		<tr>
			<td><c:out value="${l.cote}" /></td>
			<td><c:out value="${l.titre}" /></td>
			<td><c:choose>
				<c:when test="${empty l.num}"><span class="etiquette libre">disponible</span></c:when>
				<c:otherwise><app:lien idaction="getelevebynum" libelle="${l.num}" n1="numelev" v1="${l.num}" /></c:otherwise>
			</c:choose></td>
			<td><c:out value="${l.datePret}" /></td>
			<td class="actions">
				<app:lien idaction="getlivrebycote" libelle="Fiche" n1="cotelivre" v1="${l.cote}" />
				<app:lien idaction="formupdatelivre" libelle="Modifier" n1="cotelivre" v1="${l.cote}" />
				<app:bouton idaction="deleteLivre" libelle="Supprimer" classe="bouton-danger" n1="cotelivre" v1="${l.cote}"
					confirmation="Supprimer ce livre ?" />
			</td>
		</tr>
	</c:forEach>
	</tbody>
</table>
</c:otherwise>
</c:choose>
<jsp:include page="/WEB-INF/vues/pied.jsp" />
