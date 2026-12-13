<%@ page contentType="text/html;charset=UTF-8" %>
<jsp:include page="/WEB-INF/vues/entete.jsp" />
<h1>Nouvelle inscription</h1>

<c:choose>
<c:when test="${empty eleves or empty uvs}">
	<p class="vide">Il faut au moins un élève et une UV pour créer une inscription.</p>
</c:when>
<c:otherwise>
<form method="post" action="${pageContext.request.contextPath}/ControleurPrincipal" class="formulaire">
	<input type="hidden" name="idaction" value="addInscription" />
	<label>Élève *
		<select name="numelev" required>
			<option value="">(choisir)</option>
			<c:forEach items="${eleves}" var="e">
				<option value="<c:out value='${e.num}'/>" ${e.num == inscription.num ? 'selected' : ''}><c:out value="${e.num}" /> : <c:out value="${e.nom}" /></option>
			</c:forEach>
		</select>
	</label>
	<label>UV *
		<select name="codeuv" required>
			<option value="">(choisir)</option>
			<c:forEach items="${uvs}" var="u">
				<option value="<c:out value='${u.code}'/>" ${u.code == inscription.code ? 'selected' : ''} ${u.complete ? 'disabled' : ''}><c:out value="${u.code}" /><c:if test="${not empty u.intitule}"> : <c:out value="${u.intitule}" /></c:if><c:if test="${not empty u.capacite}"> (<c:choose><c:when test="${u.complete}">complète</c:when><c:otherwise><c:out value="${u.placesRestantes}" /> place(s) libre(s)</c:otherwise></c:choose>)</c:if></option>
			</c:forEach>
		</select>
	</label>
	<label>Note (entre 0 et 20, facultative) <input type="text" name="noteinscrit" inputmode="decimal" value="<c:out value='${inscription.note}'/>" /></label>
	<div class="barre">
		<button type="submit" class="bouton">Inscrire</button>
		<app:lien idaction="getallInscriptions" libelle="Annuler" classe="bouton bouton-clair" />
	</div>
</form>
</c:otherwise>
</c:choose>
<jsp:include page="/WEB-INF/vues/pied.jsp" />
