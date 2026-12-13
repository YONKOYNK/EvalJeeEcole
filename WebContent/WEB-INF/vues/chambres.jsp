<%@ page contentType="text/html;charset=UTF-8" %>
<jsp:include page="/WEB-INF/vues/entete.jsp" />
<h1><c:out value="${titre}" /></h1>

<div class="barre">
	<app:lien idaction="formaddchambre" libelle="+ Nouvelle chambre" classe="bouton" />
	<app:lien idaction="getallChambres" libelle="Toutes" classe="bouton bouton-clair" />
	<app:lien idaction="getchambreslibres" libelle="Avec places libres" classe="bouton bouton-clair" />
</div>
<div class="recherches">
	<form method="get" action="${pageContext.request.contextPath}/ControleurPrincipal">
		<input type="hidden" name="idaction" value="getchambrebyno" />
		<label>Par numéro <input type="number" name="nochambre" min="1" required /></label>
		<button type="submit" class="bouton">Chercher</button>
	</form>
</div>

<c:choose>
<c:when test="${empty chambres}"><p class="vide">Aucune chambre.</p></c:when>
<c:otherwise>
<div class="defilement">
<table class="tableau">
	<thead><tr><th>N°</th><th>Occupants / places</th><th>Prix</th><th>Actions</th></tr></thead>
	<tbody>
	<c:forEach items="${chambres}" var="c">
		<tr>
			<td><c:out value="${c.no}" /></td>
			<td><app:occupation chambre="${c}" /></td>
			<td><fmt:formatNumber value="${c.prix}" minFractionDigits="2" maxFractionDigits="2" /></td>
			<td class="actions">
				<app:lien idaction="getchambrebyno" libelle="Fiche" n1="nochambre" v1="${c.no}" />
				<app:lien idaction="formupdatechambre" libelle="Modifier" n1="nochambre" v1="${c.no}" />
				<app:bouton idaction="deleteChambre" libelle="Supprimer" classe="bouton-danger" n1="nochambre" v1="${c.no}"
					confirmation="Supprimer cette chambre ? Ses occupants n'auront plus de chambre." />
			</td>
		</tr>
	</c:forEach>
	</tbody>
</table>
</div>
</c:otherwise>
</c:choose>
<jsp:include page="/WEB-INF/vues/pied.jsp" />
