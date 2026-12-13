<%@ page contentType="text/html;charset=UTF-8" %>
<jsp:include page="/WEB-INF/vues/entete.jsp" />
<h1>Livre <c:out value="${livre.cote}" /></h1>
<c:set var="peutPreter" value="${droits:autorise(sessionScope.utilisateur, 'addEmprunt')}" />

<table class="tableau fiche">
	<tr><th>Cote</th><td><c:out value="${livre.cote}" /></td></tr>
	<tr><th>Titre</th><td><c:out value="${livre.titre}" /></td></tr>
	<tr><th>Statut</th><td>
		<c:choose>
			<c:when test="${empty livre.num}"><span class="etiquette libre">disponible</span></c:when>
			<c:otherwise><span class="etiquette emprunte">emprunté</span>
				par <app:lien idaction="getelevebynum" libelle="${empty emprunteur ? livre.num : emprunteur.nom}" n1="numelev" v1="${livre.num}" />
				depuis le <fmt:formatDate value="${livre.datePret}" pattern="dd/MM/yyyy" /></c:otherwise>
		</c:choose>
	</td></tr>
</table>

<div class="barre">
	<%-- prêt / retour : réservés à l'administrateur (balises app:* et droits:autorise appliquent la règle metier.Droits) --%>
	<c:choose>
		<c:when test="${not empty livre.num}">
			<app:bouton idaction="updateRetourLivre" libelle="Enregistrer le retour" n1="cotelivre" v1="${livre.cote}" />
		</c:when>
		<c:when test="${peutPreter and not empty eleves}">
			<form method="post" action="${pageContext.request.contextPath}/ControleurPrincipal" class="enligne association">
				<input type="hidden" name="idaction" value="addEmprunt" />
				<input type="hidden" name="cotelivre" value="<c:out value='${livre.cote}'/>" />
				<label>Prêter à
					<select name="numelev" required>
						<option value="">— choisir un élève —</option>
						<c:forEach items="${eleves}" var="e"><option value="<c:out value='${e.num}'/>"><c:out value="${e.nom} (${e.num})" /></option></c:forEach>
					</select>
				</label>
				<button type="submit" class="bouton">Prêter</button>
			</form>
		</c:when>
	</c:choose>
	<app:lien idaction="formupdatelivre" libelle="Modifier" classe="bouton bouton-clair" n1="cotelivre" v1="${livre.cote}" />
	<app:bouton idaction="deleteLivre" libelle="Supprimer" classe="bouton-danger" n1="cotelivre" v1="${livre.cote}" confirmation="Supprimer ce livre et son historique ?" />
	<app:lien idaction="getallLivres" libelle="Retour à la liste" classe="bouton bouton-clair" />
</div>

<h2>Historique des emprunts</h2>
<c:choose>
	<c:when test="${empty historique}"><p class="vide">Ce livre n'a jamais été emprunté.</p></c:when>
	<c:otherwise>
		<table class="tableau">
			<thead><tr><th>Élève</th><th>Emprunté le</th><th>Rendu le</th></tr></thead>
			<tbody>
			<c:forEach items="${historique}" var="h">
				<tr>
					<td><c:choose>
						<c:when test="${empty h.num}"><span class="info">élève supprimé</span></c:when>
						<c:otherwise><app:lien idaction="getelevebynum" libelle="${empty h.nomEleve ? h.num : h.nomEleve}" n1="numelev" v1="${h.num}" /></c:otherwise>
					</c:choose></td>
					<td><fmt:formatDate value="${h.dateEmprunt}" pattern="dd/MM/yyyy HH:mm" /></td>
					<td><c:choose>
						<c:when test="${h.enCours}"><span class="etiquette emprunte">en cours</span></c:when>
						<c:otherwise><fmt:formatDate value="${h.dateRetour}" pattern="dd/MM/yyyy HH:mm" /></c:otherwise>
					</c:choose></td>
				</tr>
			</c:forEach>
			</tbody>
		</table>
	</c:otherwise>
</c:choose>
<jsp:include page="/WEB-INF/vues/pied.jsp" />
