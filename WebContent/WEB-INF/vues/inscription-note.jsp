<%@ page contentType="text/html;charset=UTF-8" %>
<jsp:include page="/WEB-INF/vues/entete.jsp" />
<h1>Modifier la note</h1>

<form method="post" action="${pageContext.request.contextPath}/ControleurPrincipal" class="formulaire">
	<input type="hidden" name="idaction" value="updateNote" />
	<input type="hidden" name="numelev" value="<c:out value='${inscription.num}'/>" />
	<input type="hidden" name="codeuv" value="<c:out value='${inscription.code}'/>" />
	<p class="info">Élève <strong><c:out value="${inscription.num}" /></strong>, UV <strong><c:out value="${inscription.code}" /></strong></p>
	<label>Note * (entre 0 et 20) <input type="text" name="noteinscrit" inputmode="decimal" value="<c:out value='${inscription.note}'/>" required /></label>
	<div class="barre">
		<button type="submit" class="bouton">Enregistrer</button>
		<app:lien idaction="getallInscriptions" libelle="Annuler" classe="bouton bouton-clair" />
	</div>
</form>
<jsp:include page="/WEB-INF/vues/pied.jsp" />
