<%@ page contentType="text/html;charset=UTF-8" %>
<jsp:include page="/WEB-INF/vues/entete.jsp" />
<c:choose>
	<c:when test="${modeAjout}"><h1>Nouvel élève</h1></c:when>
	<c:otherwise><h1>Modifier l'élève <c:out value="${empty ancienNum ? eleve.num : ancienNum}" /></h1></c:otherwise>
</c:choose>

<form method="post" action="${pageContext.request.contextPath}/ControleurPrincipal" class="formulaire">
	<c:choose>
		<c:when test="${modeAjout}">
			<input type="hidden" name="idaction" value="addEleve" />
			<label>Numéro * <input type="text" name="numelev" maxlength="100" value="<c:out value='${eleve.num}'/>" required /></label>
		</c:when>
		<c:otherwise>
			<input type="hidden" name="idaction" value="updateEleve" />
			<%-- numéro actuel (identifie l'élève) ; après une erreur de saisie, eleve.num contient le nouveau numéro tapé --%>
			<input type="hidden" name="numelev" value="<c:out value='${empty ancienNum ? eleve.num : ancienNum}'/>" />
			<label>Numéro * <input type="text" name="nouveaunum" maxlength="100" value="<c:out value='${eleve.num}'/>" required /></label>
			<p class="info">Changer le numéro met aussi à jour sa chambre, ses livres et ses inscriptions (mise à jour en cascade).</p>
		</c:otherwise>
	</c:choose>
	<label>Nom * <input type="text" name="nomelev" maxlength="50" value="<c:out value='${eleve.nom}'/>" required /></label>
	<label>Âge <input type="number" name="agelev" min="1" max="120" value="<c:out value='${eleve.age}'/>" /></label>
	<label>Adresse <input type="text" name="adresselev" maxlength="200" value="<c:out value='${eleve.adresse}'/>" /></label>
	<div class="barre">
		<button type="submit" class="bouton">Enregistrer</button>
		<app:lien idaction="getallEleves" libelle="Annuler" classe="bouton bouton-clair" />
	</div>
</form>
<jsp:include page="/WEB-INF/vues/pied.jsp" />
