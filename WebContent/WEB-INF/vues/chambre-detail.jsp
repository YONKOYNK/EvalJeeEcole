<%@ page contentType="text/html;charset=UTF-8" %>
<jsp:include page="/WEB-INF/vues/entete.jsp" />
<h1>Chambre n° <c:out value="${chambre.no}" /></h1>

<table class="tableau fiche">
	<tr><th>Numéro</th><td><c:out value="${chambre.no}" /></td></tr>
	<tr><th>Prix</th><td><c:out value="${chambre.prix}" /></td></tr>
	<tr><th>Occupant</th><td>
		<c:choose>
			<c:when test="${empty occupant}"><span class="etiquette libre">libre</span></c:when>
			<c:otherwise><app:lien idaction="getelevebynum" libelle="${occupant.nom} (${occupant.num})" n1="numelev" v1="${occupant.num}" /></c:otherwise>
		</c:choose>
	</td></tr>
</table>
<div class="barre">
	<app:lien idaction="formupdatechambre" libelle="Modifier" classe="bouton" n1="nochambre" v1="${chambre.no}" />
	<app:bouton idaction="deleteChambre" libelle="Supprimer" classe="bouton-danger" n1="nochambre" v1="${chambre.no}" confirmation="Supprimer cette chambre ?" />
	<app:lien idaction="getallChambres" libelle="Retour à la liste" classe="bouton bouton-clair" />
</div>
<jsp:include page="/WEB-INF/vues/pied.jsp" />
