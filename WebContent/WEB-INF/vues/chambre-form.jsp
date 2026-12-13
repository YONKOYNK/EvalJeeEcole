<%@ page contentType="text/html;charset=UTF-8" %>
<jsp:include page="/WEB-INF/vues/entete.jsp" />
<c:choose>
	<c:when test="${modeAjout}"><h1>Nouvelle chambre</h1></c:when>
	<c:otherwise><h1>Modifier la chambre n° <c:out value="${chambre.no}" /></h1></c:otherwise>
</c:choose>

<form method="post" action="${pageContext.request.contextPath}/ControleurPrincipal" class="formulaire">
	<c:choose>
		<c:when test="${modeAjout}">
			<input type="hidden" name="idaction" value="addChambre" />
			<label>Numéro * <input type="number" name="nochambre" min="1" value="<c:if test='${chambre.no > 0}'><c:out value='${chambre.no}'/></c:if>" required /></label>
		</c:when>
		<c:otherwise>
			<input type="hidden" name="idaction" value="updateChambre" />
			<input type="hidden" name="nochambre" value="<c:out value='${chambre.no}'/>" />
		</c:otherwise>
	</c:choose>
	<label>Prix * <input type="text" name="prixchambre" inputmode="decimal" value="<c:if test='${chambre.prix > 0}'><c:out value='${chambre.prix}'/></c:if>" required /></label>
	<label>Occupant
		<select name="occupant">
			<option value="">(chambre libre)</option>
			<c:forEach items="${eleves}" var="e">
				<option value="<c:out value='${e.num}'/>" ${e.num == chambre.num ? 'selected' : ''}><c:out value="${e.num}" /> : <c:out value="${e.nom}" /></option>
			</c:forEach>
		</select>
	</label>
	<div class="barre">
		<button type="submit" class="bouton">Enregistrer</button>
		<app:lien idaction="getallChambres" libelle="Annuler" classe="bouton bouton-clair" />
	</div>
</form>
<jsp:include page="/WEB-INF/vues/pied.jsp" />
