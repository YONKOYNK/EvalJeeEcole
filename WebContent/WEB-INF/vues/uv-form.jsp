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
	<label>Coordinateur <input type="text" name="coorduv" maxlength="255" value="<c:out value='${uv.coord}'/>" /></label>
	<div class="barre">
		<button type="submit" class="bouton">Enregistrer</button>
		<app:lien idaction="getallUvs" libelle="Annuler" classe="bouton bouton-clair" />
	</div>
</form>
<jsp:include page="/WEB-INF/vues/pied.jsp" />
