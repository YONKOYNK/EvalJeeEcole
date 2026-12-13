<%@ page contentType="text/html;charset=UTF-8" %>
<jsp:include page="/WEB-INF/vues/entete.jsp" />
<h1>Fiche de l'élève <c:out value="${eleve.nom}" /></h1>

<table class="tableau fiche">
	<tr><th>Numéro</th><td><c:out value="${eleve.num}" /></td></tr>
	<tr><th>Nom</th><td><c:out value="${eleve.nom}" /></td></tr>
	<tr><th>Âge</th><td><c:out value="${eleve.age}" /></td></tr>
	<tr><th>Adresse</th><td><c:out value="${eleve.adresse}" /></td></tr>
</table>
<div class="barre">
	<app:lien idaction="formupdateeleve" libelle="Modifier" classe="bouton" n1="numelev" v1="${eleve.num}" />
	<app:bouton idaction="deleteEleve" libelle="Supprimer" classe="bouton-danger" n1="numelev" v1="${eleve.num}"
		confirmation="Supprimer cet élève ? Sa chambre sera libérée, ses livres rendus et ses inscriptions supprimées." />
	<app:lien idaction="getallEleves" libelle="Retour à la liste" classe="bouton bouton-clair" />
</div>

<h2>Chambre</h2>
<c:choose>
	<c:when test="${empty chambre}"><p class="vide">Cet élève n'a pas de chambre.</p></c:when>
	<c:otherwise>
		<p>Chambre n° <app:lien idaction="getchambrebyno" libelle="${chambre.no}" n1="nochambre" v1="${chambre.no}" /> (<c:out value="${chambre.prix}" />)</p>
	</c:otherwise>
</c:choose>

<h2>Livres empruntés</h2>
<c:choose>
	<c:when test="${empty livres}"><p class="vide">Aucun livre emprunté.</p></c:when>
	<c:otherwise>
		<table class="tableau">
			<thead><tr><th>Cote</th><th>Titre</th><th>Emprunté le</th></tr></thead>
			<tbody>
			<c:forEach items="${livres}" var="l">
				<tr>
					<td><app:lien idaction="getlivrebycote" libelle="${l.cote}" n1="cotelivre" v1="${l.cote}" /></td>
					<td><c:out value="${l.titre}" /></td>
					<td><c:out value="${l.datePret}" /></td>
				</tr>
			</c:forEach>
			</tbody>
		</table>
	</c:otherwise>
</c:choose>

<h2>Inscriptions</h2>
<c:choose>
	<c:when test="${empty inscriptions}"><p class="vide">Aucune inscription.</p></c:when>
	<c:otherwise>
		<table class="tableau">
			<thead><tr><th>UV</th><th>Note</th></tr></thead>
			<tbody>
			<c:forEach items="${inscriptions}" var="i">
				<tr>
					<td><app:lien idaction="getuvbycode" libelle="${i.code}" n1="codeuv" v1="${i.code}" /></td>
					<td><c:out value="${i.note}" default="pas encore de note" /></td>
				</tr>
			</c:forEach>
			</tbody>
		</table>
	</c:otherwise>
</c:choose>
<jsp:include page="/WEB-INF/vues/pied.jsp" />
