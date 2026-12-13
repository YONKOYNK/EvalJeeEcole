<%@ page contentType="text/html;charset=UTF-8" %>
<jsp:include page="/WEB-INF/vues/entete.jsp" />
<c:choose>
	<c:when test="${modeAjout}"><h1>Nouvelle UV</h1></c:when>
	<c:otherwise><h1>Modifier l'UV <c:out value="${uv.code}" /></h1></c:otherwise>
</c:choose>

<form method="post" action="${pageContext.request.contextPath}/ControleurPrincipal" class="formulaire">
	<c:choose>
		<c:when test="${modeAjout}">
			<input type="hidden" name="idaction" value="addUv" />
			<label>Code * <input type="text" name="codeuv" maxlength="100" value="<c:out value='${uv.code}'/>" required /></label>
		</c:when>
		<c:otherwise>
			<input type="hidden" name="idaction" value="updateUv" />
			<input type="hidden" name="codeuv" value="<c:out value='${uv.code}'/>" />
			<p class="info">Code : <strong><c:out value="${uv.code}" /></strong> (non modifiable)</p>
		</c:otherwise>
	</c:choose>
	<label>Nombre d'heures * <input type="number" name="nbhuv" min="1" max="127" value="<c:if test='${uv.nbh > 0}'><c:out value='${uv.nbh}'/></c:if>" required /></label>
	<label>Intitulé <input type="text" name="intituleuv" maxlength="150" value="<c:out value='${uv.intitule}'/>" placeholder="ex. Programmation Java et JEE" /></label>
	<label>Coordinateur <input type="text" name="coorduv" maxlength="255" value="<c:out value='${uv.coord}'/>" /></label>
	<label>Crédits ECTS (0 à 60, facultatif) <input type="number" name="creditsuv" min="0" max="60" value="<c:out value='${uv.credits}'/>" /></label>
	<label>Capacité : nombre de places (vide = pas de limite)
		<input type="number" name="capaciteuv" min="1" max="1000" value="<c:out value='${uv.capacite}'/>" /></label>
	<c:if test="${not modeAjout and uv.nbInscrits > 0}"><p class="info">Élèves déjà inscrits : <c:out value="${uv.nbInscrits}" /> (la capacité ne peut pas être plus petite).</p></c:if>
	<div class="barre">
		<button type="submit" class="bouton">Enregistrer</button>
		<app:lien idaction="getallUvs" libelle="Annuler" classe="bouton bouton-clair" />
	</div>
</form>
<jsp:include page="/WEB-INF/vues/pied.jsp" />
