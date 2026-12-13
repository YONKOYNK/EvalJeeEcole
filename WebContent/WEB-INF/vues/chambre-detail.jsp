<%@ page contentType="text/html;charset=UTF-8" %>
<jsp:include page="/WEB-INF/vues/entete.jsp" />
<h1>Chambre n° <c:out value="${chambre.no}" /></h1>
<%-- formulaires d'affectation : administrateur seulement (même règle que le contrôleur : metier.Droits) --%>
<c:set var="admin" value="${droits:autorise(sessionScope.utilisateur, 'updateChambreEleve')}" />
<c:url var="controleur" value="/ControleurPrincipal" />

<table class="tableau fiche">
	<tr><th>Numéro</th><td><c:out value="${chambre.no}" /></td></tr>
	<tr><th>Prix</th><td><fmt:formatNumber value="${chambre.prix}" minFractionDigits="2" maxFractionDigits="2" /></td></tr>
	<tr><th>Capacité</th><td><c:out value="${chambre.capacite}" /> place(s)</td></tr>
	<tr><th>Occupation</th><td><app:occupation chambre="${chambre}" /></td></tr>
</table>
<div class="barre">
	<app:lien idaction="formupdatechambre" libelle="Modifier" classe="bouton" n1="nochambre" v1="${chambre.no}" />
	<app:bouton idaction="deleteChambre" libelle="Supprimer" classe="bouton-danger" n1="nochambre" v1="${chambre.no}"
		confirmation="Supprimer cette chambre ? Ses occupants n'auront plus de chambre." />
	<app:lien idaction="getallChambres" libelle="Retour à la liste" classe="bouton bouton-clair" />
</div>

<h2>Occupants</h2>
<c:choose>
	<c:when test="${empty occupants}"><p class="vide">Aucun occupant : la chambre est libre.</p></c:when>
	<c:otherwise>
		<div class="defilement">
		<table class="tableau">
			<thead><tr><th>Élève</th><th>Âge</th><c:if test="${admin}"><th>Action</th></c:if></tr></thead>
			<tbody>
			<c:forEach items="${occupants}" var="o">
				<tr>
					<td><app:lien idaction="getelevebynum" libelle="${o.nom} (${o.num})" n1="numelev" v1="${o.num}" /></td>
					<td><c:out value="${o.age}" /></td>
					<c:if test="${admin}"><td class="actions">
						<form method="post" action="<c:out value='${controleur}'/>" class="enligne" onsubmit="return confirm('Retirer cet élève de la chambre ?');">
							<input type="hidden" name="idaction" value="updateChambreEleve" />
							<input type="hidden" name="numelev" value="<c:out value='${o.num}'/>" />
							<input type="hidden" name="nochambre" value="" />
							<input type="hidden" name="retour" value="chambre" />
							<button type="submit" class="bouton bouton-clair">Retirer</button>
						</form>
					</td></c:if>
				</tr>
			</c:forEach>
			</tbody>
		</table>
		</div>
	</c:otherwise>
</c:choose>
<c:if test="${admin}">
	<c:choose>
		<c:when test="${chambre.complete}"><p class="info">La chambre est complète : retirez un occupant ou augmentez sa capacité pour en ajouter un.</p></c:when>
		<c:when test="${empty elevesSansChambre}"><p class="info">Tous les élèves ont déjà une chambre.</p></c:when>
		<c:otherwise>
			<form method="post" action="<c:out value='${controleur}'/>" class="association">
				<input type="hidden" name="idaction" value="updateChambreEleve" />
				<input type="hidden" name="nochambre" value="<c:out value='${chambre.no}'/>" />
				<input type="hidden" name="retour" value="chambre" />
				<label>Affecter un élève sans chambre
					<select name="numelev" required>
						<option value="">— élève —</option>
						<c:forEach items="${elevesSansChambre}" var="e"><option value="<c:out value='${e.num}'/>"><c:out value="${e.nom} (${e.num})" /></option></c:forEach>
					</select>
				</label>
				<button type="submit" class="bouton">Affecter</button>
			</form>
		</c:otherwise>
	</c:choose>
</c:if>
<jsp:include page="/WEB-INF/vues/pied.jsp" />
