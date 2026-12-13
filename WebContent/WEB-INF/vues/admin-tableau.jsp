<%@ page contentType="text/html;charset=UTF-8" %>
<jsp:include page="/WEB-INF/vues/entete.jsp" />
<h1>Tableau de bord</h1>
<p class="info">Vue d'ensemble de l'école, réservée à l'administrateur.</p>
<div class="barre">
	<app:lien idaction="admincomptes" libelle="Gérer les comptes" classe="bouton" />
	<app:lien idaction="formaddeleve" libelle="+ Élève" classe="bouton bouton-clair" />
	<app:lien idaction="formaddchambre" libelle="+ Chambre" classe="bouton bouton-clair" />
	<app:lien idaction="formaddlivre" libelle="+ Livre" classe="bouton bouton-clair" />
	<app:lien idaction="formadduv" libelle="+ UV" classe="bouton bouton-clair" />
	<app:lien idaction="formaddinscription" libelle="+ Inscription" classe="bouton bouton-clair" />
</div>

<%-- chiffres clés : calculés par StatistiquesDAO, pourcentages calculés par AdminMetier --%>
<div class="kpis">
	<div class="kpi">
		<span class="kpi-libelle">Élèves</span>
		<span class="kpi-valeur"><c:out value="${chiffres.nbEleves}" /></span>
		<span class="kpi-detail"><c:out value="${chiffres.elevesSansChambre}" /> sans chambre</span>
	</div>
	<div class="kpi">
		<span class="kpi-libelle">Places occupées</span>
		<span class="kpi-valeur"><c:out value="${chiffres.nbPlacesOccupees}" /> / <c:out value="${chiffres.nbPlaces}" /></span>
		<div class="jauge" role="progressbar" aria-valuenow="${tauxOccupation}" aria-valuemin="0" aria-valuemax="100"><span style="width: ${tauxOccupation}%"></span></div>
		<span class="kpi-detail"><c:out value="${tauxOccupation}" /> % d'occupation ·
			<c:out value="${chiffres.nbChambresOccupees}" /> chambre(s) occupée(s) sur <c:out value="${chiffres.nbChambres}" /></span>
	</div>
	<div class="kpi">
		<span class="kpi-libelle">Loyers des chambres occupées</span>
		<span class="kpi-valeur"><fmt:formatNumber value="${chiffres.loyersEncaisses}" maxFractionDigits="2" /></span>
		<span class="kpi-detail">somme des prix</span>
	</div>
	<div class="kpi">
		<span class="kpi-libelle">Livres empruntés</span>
		<span class="kpi-valeur"><c:out value="${chiffres.nbLivresEmpruntes}" /> / <c:out value="${chiffres.nbLivres}" /></span>
		<div class="jauge" role="progressbar" aria-valuenow="${tauxEmprunt}" aria-valuemin="0" aria-valuemax="100"><span style="width: ${tauxEmprunt}%"></span></div>
		<span class="kpi-detail"><c:out value="${tauxEmprunt}" /> % du fonds</span>
	</div>
	<div class="kpi">
		<span class="kpi-libelle">UV / inscriptions</span>
		<span class="kpi-valeur"><c:out value="${chiffres.nbUvs}" /> / <c:out value="${chiffres.nbInscriptions}" /></span>
		<span class="kpi-detail"><c:out value="${chiffres.notesManquantes}" /> note(s) à saisir</span>
	</div>
	<div class="kpi">
		<span class="kpi-libelle">Moyenne générale</span>
		<span class="kpi-valeur"><c:choose>
			<c:when test="${empty chiffres.moyenneGenerale}">–</c:when>
			<c:otherwise><fmt:formatNumber value="${chiffres.moyenneGenerale}" maxFractionDigits="2" /> / 20</c:otherwise>
		</c:choose></span>
		<span class="kpi-detail">sur les notes saisies</span>
	</div>
	<div class="kpi">
		<span class="kpi-libelle">Comptes</span>
		<span class="kpi-valeur"><c:out value="${chiffres.nbComptes}" /></span>
		<span class="kpi-detail">dont <c:out value="${chiffres.nbAdmins}" /> administrateur(s)</span>
	</div>
</div>

<h2>Résultats par UV</h2>
<c:choose>
<c:when test="${empty resultatsUv}"><p class="vide">Aucune UV.</p></c:when>
<c:otherwise>
<table class="tableau">
	<thead><tr><th>UV</th><th>Coordinateur</th><th>Inscrits / places</th><th>Remplissage</th><th>Moyenne</th><th>Min</th><th>Max</th></tr></thead>
	<tbody>
	<c:forEach items="${resultatsUv}" var="r">
		<tr>
			<td><app:lien idaction="getuvbycode" libelle="${r.code}" n1="codeuv" v1="${r.code}" /></td>
			<td><c:out value="${r.coord}" /></td>
			<td><c:out value="${r.nbInscrits}" /><c:if test="${not empty r.capacite}"> / <c:out value="${r.capacite}" /></c:if></td>
			<td><c:choose>
				<c:when test="${empty r.remplissage}"><span class="info">pas de limite</span></c:when>
				<c:when test="${r.remplissage >= 100}"><span class="etiquette retard">complète</span></c:when>
				<c:otherwise><c:out value="${r.remplissage}" /> %</c:otherwise>
			</c:choose></td>
			<td><c:choose><c:when test="${empty r.moyenne}">–</c:when><c:otherwise><fmt:formatNumber value="${r.moyenne}" maxFractionDigits="2" /></c:otherwise></c:choose></td>
			<td><c:choose><c:when test="${empty r.noteMin}">–</c:when><c:otherwise><fmt:formatNumber value="${r.noteMin}" maxFractionDigits="2" /></c:otherwise></c:choose></td>
			<td><c:choose><c:when test="${empty r.noteMax}">–</c:when><c:otherwise><fmt:formatNumber value="${r.noteMax}" maxFractionDigits="2" /></c:otherwise></c:choose></td>
		</tr>
	</c:forEach>
	</tbody>
</table>
</c:otherwise>
</c:choose>

<h2>Meilleurs élèves</h2>
<c:choose>
<c:when test="${empty meilleursEleves}"><p class="vide">Aucune note saisie pour l'instant.</p></c:when>
<c:otherwise>
<table class="tableau">
	<thead><tr><th>Rang</th><th>Élève</th><th>Moyenne</th><th>Notes</th></tr></thead>
	<tbody>
	<c:forEach items="${meilleursEleves}" var="m" varStatus="rang">
		<tr>
			<td><c:out value="${rang.count}" /></td>
			<td><app:lien idaction="getelevebynum" libelle="${m.nom}" n1="numelev" v1="${m.num}" /></td>
			<td><fmt:formatNumber value="${m.moyenne}" maxFractionDigits="2" /></td>
			<td><c:out value="${m.nbNotes}" /></td>
		</tr>
	</c:forEach>
	</tbody>
</table>
</c:otherwise>
</c:choose>

<h2>Emprunts de plus de <c:out value="${joursAvantRetard}" /> jours</h2>
<c:choose>
<c:when test="${empty retards}"><p class="vide">Aucun emprunt en retard.</p></c:when>
<c:otherwise>
<table class="tableau">
	<thead><tr><th>Cote</th><th>Titre</th><th>Emprunteur</th><th>Emprunté le</th><th>Durée</th></tr></thead>
	<tbody>
	<c:forEach items="${retards}" var="l">
		<tr>
			<td><app:lien idaction="getlivrebycote" libelle="${l.cote}" n1="cotelivre" v1="${l.cote}" /></td>
			<td><c:out value="${l.titre}" /></td>
			<td><app:lien idaction="getelevebynum" libelle="${empty l.nom ? l.num : l.nom}" n1="numelev" v1="${l.num}" /></td>
			<td><fmt:formatDate value="${l.datepret}" pattern="dd/MM/yyyy" /></td>
			<td><span class="etiquette retard"><c:out value="${l.jours}" /> jours</span></td>
		</tr>
	</c:forEach>
	</tbody>
</table>
</c:otherwise>
</c:choose>
<jsp:include page="/WEB-INF/vues/pied.jsp" />
