<%@ page contentType="text/html;charset=UTF-8" %>
<jsp:include page="/WEB-INF/vues/entete.jsp" />
<h1>Fiche de l'élève <c:out value="${eleve.nom}" /></h1>
<%-- les formulaires d'association ne sont affichés qu'à l'administrateur (même règle que le contrôleur : metier.Droits) --%>
<c:set var="admin" value="${droits:autorise(sessionScope.utilisateur, 'updateChambreEleve')}" />
<c:url var="controleur" value="/ControleurPrincipal" />

<table class="tableau fiche">
	<tr><th>Numéro</th><td><c:out value="${eleve.num}" /></td></tr>
	<tr><th>Nom</th><td><c:out value="${eleve.nom}" /></td></tr>
	<tr><th>Âge</th><td><c:out value="${eleve.age}" /></td></tr>
	<tr><th>Adresse</th><td><c:out value="${eleve.adresse}" /></td></tr>
</table>
<div class="barre">
	<app:lien idaction="formupdateeleve" libelle="Modifier" classe="bouton" n1="numelev" v1="${eleve.num}" />
	<app:bouton idaction="deleteEleve" libelle="Supprimer" classe="bouton-danger" n1="numelev" v1="${eleve.num}"
		confirmation="Supprimer cet élève ? Sa place en chambre sera libérée, ses livres rendus et ses inscriptions supprimées." />
	<app:lien idaction="getallEleves" libelle="Retour à la liste" classe="bouton bouton-clair" />
</div>

<%-- ===================== Chambre ===================== --%>
<h2>Chambre</h2>
<c:choose>
	<c:when test="${empty chambre}"><p class="vide">Cet élève n'a pas de chambre.</p></c:when>
	<c:otherwise>
		<p>Chambre n° <app:lien idaction="getchambrebyno" libelle="${chambre.no}" n1="nochambre" v1="${chambre.no}" />
			(<fmt:formatNumber value="${chambre.prix}" minFractionDigits="2" maxFractionDigits="2" />) · occupation : <app:occupation chambre="${chambre}" /></p>
		<c:if test="${not empty colocataires}">
			<p>Partagée avec :
				<c:forEach items="${colocataires}" var="co" varStatus="etat"><app:lien idaction="getelevebynum" libelle="${co.nom}" n1="numelev" v1="${co.num}" /><c:if test="${not etat.last}">, </c:if></c:forEach>
			</p>
		</c:if>
	</c:otherwise>
</c:choose>
<c:if test="${admin}">
	<form method="post" action="<c:out value='${controleur}'/>" class="association">
		<input type="hidden" name="idaction" value="updateChambreEleve" />
		<input type="hidden" name="numelev" value="<c:out value='${eleve.num}'/>" />
		<c:choose>
			<c:when test="${empty chambresLibres}"><span class="info">Aucune autre chambre n'a de place libre.</span></c:when>
			<c:otherwise>
				<label><c:out value="${empty chambre ? 'Attribuer la chambre' : 'Changer pour la chambre'}" />
					<select name="nochambre" required>
						<option value="">— chambre avec une place libre —</option>
						<c:forEach items="${chambresLibres}" var="cl"><option value="${cl.no}">n° <c:out value="${cl.no}" /> · <fmt:formatNumber value="${cl.prix}" minFractionDigits="2" maxFractionDigits="2" /> · <c:out value="${cl.placesLibres}" /> place(s) libre(s) sur <c:out value="${cl.capacite}" /></option></c:forEach>
					</select>
				</label>
				<button type="submit" class="bouton"><c:out value="${empty chambre ? 'Attribuer' : 'Changer'}" /></button>
			</c:otherwise>
		</c:choose>
	</form>
	<c:if test="${not empty chambre}">
		<form method="post" action="<c:out value='${controleur}'/>" class="association" onsubmit="return confirm('Retirer cet élève de sa chambre ?');">
			<input type="hidden" name="idaction" value="updateChambreEleve" />
			<input type="hidden" name="numelev" value="<c:out value='${eleve.num}'/>" />
			<input type="hidden" name="nochambre" value="" />
			<button type="submit" class="bouton bouton-clair">Quitter la chambre</button>
		</form>
	</c:if>
</c:if>

<%-- ===================== Livres ===================== --%>
<h2>Livres empruntés</h2>
<c:choose>
	<c:when test="${empty livres}"><p class="vide">Aucun livre emprunté.</p></c:when>
	<c:otherwise>
		<table class="tableau">
			<thead><tr><th>Cote</th><th>Titre</th><th>Emprunté le</th><c:if test="${admin}"><th>Action</th></c:if></tr></thead>
			<tbody>
			<c:forEach items="${livres}" var="l">
				<tr>
					<td><app:lien idaction="getlivrebycote" libelle="${l.cote}" n1="cotelivre" v1="${l.cote}" /></td>
					<td><c:out value="${l.titre}" /></td>
					<td><fmt:formatDate value="${l.datePret}" pattern="dd/MM/yyyy" /></td>
					<c:if test="${admin}"><td class="actions">
						<form method="post" action="<c:out value='${controleur}'/>" class="enligne">
							<input type="hidden" name="idaction" value="updateRetourLivre" />
							<input type="hidden" name="cotelivre" value="<c:out value='${l.cote}'/>" />
							<input type="hidden" name="numelev" value="<c:out value='${eleve.num}'/>" />
							<input type="hidden" name="retour" value="eleve" />
							<button type="submit" class="bouton bouton-clair">Rendre</button>
						</form>
					</td></c:if>
				</tr>
			</c:forEach>
			</tbody>
		</table>
	</c:otherwise>
</c:choose>
<c:if test="${admin}">
	<form method="post" action="<c:out value='${controleur}'/>" class="association">
		<input type="hidden" name="idaction" value="addEmprunt" />
		<input type="hidden" name="numelev" value="<c:out value='${eleve.num}'/>" />
		<input type="hidden" name="retour" value="eleve" />
		<c:choose>
			<c:when test="${empty livresDisponibles}"><span class="info">Aucun livre disponible.</span></c:when>
			<c:otherwise>
				<label>Prêter le livre
					<select name="cotelivre" required>
						<option value="">— livre disponible —</option>
						<c:forEach items="${livresDisponibles}" var="ld"><option value="<c:out value='${ld.cote}'/>"><c:out value="${ld.titre} (${ld.cote})" /></option></c:forEach>
					</select>
				</label>
				<button type="submit" class="bouton">Prêter</button>
			</c:otherwise>
		</c:choose>
	</form>
</c:if>

<%-- ===================== Inscriptions ===================== --%>
<h2>Inscriptions aux UV</h2>
<c:choose>
	<c:when test="${empty inscriptions}"><p class="vide">Aucune inscription.</p></c:when>
	<c:otherwise>
		<table class="tableau">
			<thead><tr><th>UV</th><th>Note</th><c:if test="${admin}"><th>Actions</th></c:if></tr></thead>
			<tbody>
			<c:forEach items="${inscriptions}" var="i">
				<tr>
					<td><app:lien idaction="getuvbycode" libelle="${i.code}" n1="codeuv" v1="${i.code}" /></td>
					<td><c:out value="${i.note}" default="pas encore de note" /></td>
					<c:if test="${admin}"><td class="actions">
						<app:lien idaction="formupdatenote" libelle="Noter" n1="numelev" v1="${i.num}" n2="codeuv" v2="${i.code}" />
						<form method="post" action="<c:out value='${controleur}'/>" class="enligne" onsubmit="return confirm('Désinscrire cet élève de cette UV ?');">
							<input type="hidden" name="idaction" value="deleteInscription" />
							<input type="hidden" name="numelev" value="<c:out value='${i.num}'/>" />
							<input type="hidden" name="codeuv" value="<c:out value='${i.code}'/>" />
							<input type="hidden" name="retour" value="eleve" />
							<button type="submit" class="bouton-danger">Désinscrire</button>
						</form>
					</td></c:if>
				</tr>
			</c:forEach>
			</tbody>
		</table>
	</c:otherwise>
</c:choose>
<c:if test="${admin}">
	<form method="post" action="<c:out value='${controleur}'/>" class="association">
		<input type="hidden" name="idaction" value="addInscription" />
		<input type="hidden" name="numelev" value="<c:out value='${eleve.num}'/>" />
		<input type="hidden" name="retour" value="eleve" />
		<c:choose>
			<c:when test="${empty uvsProposees}"><span class="info">L'élève est inscrit à toutes les UV.</span></c:when>
			<c:otherwise>
				<label>Inscrire à l'UV
					<select name="codeuv" required>
						<option value="">— UV —</option>
						<c:forEach items="${uvsProposees}" var="u"><option value="<c:out value='${u.code}'/>" ${u.complete ? 'disabled' : ''}><c:out value="${u.code}" /><c:if test="${not empty u.capacite}"> (<c:choose><c:when test="${u.complete}">complète</c:when><c:otherwise><c:out value="${u.placesRestantes}" /> place(s) libre(s)</c:otherwise></c:choose>)</c:if></option></c:forEach>
					</select>
				</label>
				<button type="submit" class="bouton">Inscrire</button>
			</c:otherwise>
		</c:choose>
	</form>
</c:if>

<%-- ===================== Historique ===================== --%>
<h2>Historique des emprunts</h2>
<c:choose>
	<c:when test="${empty historique}"><p class="vide">Aucun emprunt enregistré.</p></c:when>
	<c:otherwise>
		<table class="tableau">
			<thead><tr><th>Livre</th><th>Emprunté le</th><th>Rendu le</th></tr></thead>
			<tbody>
			<c:forEach items="${historique}" var="h">
				<tr>
					<td><app:lien idaction="getlivrebycote" libelle="${h.titre} (${h.cote})" n1="cotelivre" v1="${h.cote}" /></td>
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
