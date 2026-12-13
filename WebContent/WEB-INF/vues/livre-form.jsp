<%@ page contentType="text/html;charset=UTF-8" %>
<jsp:include page="/WEB-INF/vues/entete.jsp" />
<c:choose>
	<c:when test="${modeAjout}"><h1>Nouveau livre</h1></c:when>
	<c:otherwise><h1>Modifier le livre <c:out value="${livre.cote}" /></h1></c:otherwise>
</c:choose>

<form method="post" action="${pageContext.request.contextPath}/ControleurPrincipal" class="formulaire">
	<c:choose>
		<c:when test="${modeAjout}">
			<input type="hidden" name="idaction" value="addLivre" />
			<label>Cote * <input type="text" name="cotelivre" maxlength="100" value="<c:out value='${livre.cote}'/>" required /></label>
		</c:when>
		<c:otherwise>
			<input type="hidden" name="idaction" value="updateLivre" />
			<input type="hidden" name="cotelivre" value="<c:out value='${livre.cote}'/>" />
			<p class="info">Cote : <strong><c:out value="${livre.cote}" /></strong> (non modifiable)</p>
		</c:otherwise>
	</c:choose>
	<label>Titre * <input type="text" name="titrelivre" maxlength="100" value="<c:out value='${livre.titre}'/>" required /></label>
	<c:if test="${not modeAjout}">
		<label>Emprunteur
			<select name="emprunteur">
				<option value="">(livre disponible)</option>
				<c:forEach items="${eleves}" var="e">
					<option value="<c:out value='${e.num}'/>" ${e.num == livre.num ? 'selected' : ''}><c:out value="${e.num}" /> : <c:out value="${e.nom}" /></option>
				</c:forEach>
			</select>
		</label>
	</c:if>
	<div class="barre">
		<button type="submit" class="bouton">Enregistrer</button>
		<app:lien idaction="getallLivres" libelle="Annuler" classe="bouton bouton-clair" />
	</div>
</form>
<jsp:include page="/WEB-INF/vues/pied.jsp" />
