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
	<label>Capacité (nombre de places, 1 à 10) *
		<input type="number" name="capacitechambre" min="1" max="10" value="<c:out value='${chambre.capacite}'/>" required /></label>
	<c:choose>
		<c:when test="${modeAjout}"><p class="info">Les occupants s'affectent ensuite depuis la fiche de la chambre ou celle de l'élève.</p></c:when>
		<c:when test="${chambre.nbOccupants > 0}"><p class="info">Occupants actuels : <c:out value="${chambre.nbOccupants}" /> (la capacité ne peut pas être plus petite).</p></c:when>
	</c:choose>
	<div class="barre">
		<button type="submit" class="bouton">Enregistrer</button>
		<app:lien idaction="getallChambres" libelle="Annuler" classe="bouton bouton-clair" />
	</div>
</form>
<jsp:include page="/WEB-INF/vues/pied.jsp" />
