<%@ page contentType="text/html;charset=UTF-8" %>
<jsp:include page="/WEB-INF/vues/entete.jsp" />
<h1>Livre <c:out value="${livre.cote}" /></h1>

<table class="tableau fiche">
	<tr><th>Cote</th><td><c:out value="${livre.cote}" /></td></tr>
	<tr><th>Titre</th><td><c:out value="${livre.titre}" /></td></tr>
	<tr><th>Emprunteur</th><td>
		<c:choose>
			<c:when test="${empty emprunteur}"><span class="etiquette libre">disponible</span></c:when>
			<c:otherwise><app:lien idaction="getelevebynum" libelle="${emprunteur.nom} (${emprunteur.num})" n1="numelev" v1="${emprunteur.num}" /></c:otherwise>
		</c:choose>
	</td></tr>
	<tr><th>Emprunté le</th><td><c:out value="${livre.datePret}" /></td></tr>
</table>
<div class="barre">
	<app:lien idaction="formupdatelivre" libelle="Modifier / emprunter / rendre" classe="bouton" n1="cotelivre" v1="${livre.cote}" />
	<app:bouton idaction="deleteLivre" libelle="Supprimer" classe="bouton-danger" n1="cotelivre" v1="${livre.cote}" confirmation="Supprimer ce livre ?" />
	<app:lien idaction="getallLivres" libelle="Retour à la liste" classe="bouton bouton-clair" />
</div>
<jsp:include page="/WEB-INF/vues/pied.jsp" />
