<%@ page contentType="text/html;charset=UTF-8" %>
<jsp:include page="/WEB-INF/vues/entete.jsp" />
<h1><c:out value="${titre}" /></h1>

<div class="barre">
	<app:lien idaction="formaddeleve" libelle="+ Nouvel élève" classe="bouton" />
	<app:lien idaction="getallEleves" libelle="Tous" classe="bouton bouton-clair" />
</div>
<div class="recherches">
	<%-- recherche partielle (numéro, nom ou adresse) + filtre ; le tri en cours est conservé --%>
	<form method="get" action="${pageContext.request.contextPath}/ControleurPrincipal" role="search">
		<input type="hidden" name="idaction" value="getallEleves" />
		<input type="hidden" name="tri" value="<c:out value='${tri}'/>" />
		<input type="hidden" name="ordre" value="<c:out value='${ordre}'/>" />
		<label>Rechercher <input type="search" name="q" value="<c:out value='${q}'/>" placeholder="numéro, nom ou adresse" /></label>
		<label>Chambre
			<select name="chambre">
				<option value="">Tous les élèves</option>
				<option value="avec" <c:if test="${filtreChambre == 'avec'}">selected</c:if>>Avec chambre</option>
				<option value="sans" <c:if test="${filtreChambre == 'sans'}">selected</c:if>>Sans chambre</option>
			</select>
		</label>
		<button type="submit" class="bouton">Rechercher</button>
		<c:if test="${not empty q or not empty filtreChambre}">
			<app:lien idaction="getallEleves" libelle="Effacer" classe="bouton bouton-clair" />
		</c:if>
	</form>
	<form method="get" action="${pageContext.request.contextPath}/ControleurPrincipal">
		<input type="hidden" name="idaction" value="getelevebynum" />
		<label>Fiche n° <input type="text" name="numelev" required size="10" /></label>
		<button type="submit" class="bouton bouton-clair">Ouvrir</button>
	</form>
</div>

<p class="info" aria-live="polite"><c:out value="${fn:length(eleves)}" /> élève(s)
	<c:if test="${not empty q}"> contenant « <c:out value="${q}" /> »</c:if>
	<c:if test="${filtreChambre == 'avec'}"> avec chambre</c:if>
	<c:if test="${filtreChambre == 'sans'}"> sans chambre</c:if>
</p>

<c:choose>
<c:when test="${empty eleves}"><p class="vide">Aucun élève ne correspond.</p></c:when>
<c:otherwise>
<table class="tableau">
	<thead><tr>
		<%-- en-têtes cliquables : tri croissant puis décroissant (balise WEB-INF/tags/colonne-tri.tag) --%>
		<app:colonne-tri idaction="getallEleves" colonne="num" libelle="Numéro" />
		<app:colonne-tri idaction="getallEleves" colonne="nom" libelle="Nom" />
		<app:colonne-tri idaction="getallEleves" colonne="age" libelle="Âge" />
		<app:colonne-tri idaction="getallEleves" colonne="adresse" libelle="Adresse" />
		<app:colonne-tri idaction="getallEleves" colonne="chambre" libelle="Chambre" />
		<th>Actions</th>
	</tr></thead>
	<tbody>
	<c:forEach items="${eleves}" var="e">
		<tr>
			<td><c:out value="${e.num}" /></td>
			<td><c:out value="${e.nom}" /></td>
			<td><c:out value="${e.age}" /></td>
			<td><c:out value="${e.adresse}" /></td>
			<td><c:if test="${not empty e.no}"><app:lien idaction="getchambrebyno" libelle="${e.no}" n1="nochambre" v1="${e.no}" /></c:if></td>
			<td class="actions">
				<app:lien idaction="getelevebynum" libelle="Fiche" n1="numelev" v1="${e.num}" />
				<app:lien idaction="formupdateeleve" libelle="Modifier" n1="numelev" v1="${e.num}" />
				<app:bouton idaction="deleteEleve" libelle="Supprimer" classe="bouton-danger" n1="numelev" v1="${e.num}"
					confirmation="Supprimer cet élève ? Sa place en chambre sera libérée, ses livres rendus et ses inscriptions supprimées." />
			</td>
		</tr>
	</c:forEach>
	</tbody>
</table>
</c:otherwise>
</c:choose>
<jsp:include page="/WEB-INF/vues/pied.jsp" />
