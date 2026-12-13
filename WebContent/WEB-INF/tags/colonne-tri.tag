<%@ tag language="java" pageEncoding="UTF-8" body-content="empty" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ attribute name="idaction" required="true" %>
<%@ attribute name="colonne" required="true" %>
<%@ attribute name="libelle" required="true" %>
<%--
  En-tête de colonne triable : <app:colonne-tri idaction="getallEleves" colonne="nom" libelle="Nom"/>
  Lit le tri en cours dans la requête (attributs tri, ordre, q, filtreChambre placés par la couche métier).
  Un clic trie par cette colonne ; un second clic inverse l'ordre. La recherche et le filtre sont conservés.
--%>
<c:set var="actif" value="${requestScope.tri == colonne}" />
<c:set var="croissant" value="${requestScope.ordre != 'desc'}" />
<c:url var="adresse" value="/ControleurPrincipal">
	<c:param name="idaction" value="${idaction}" />
	<c:if test="${not empty requestScope.q}"><c:param name="q" value="${requestScope.q}" /></c:if>
	<c:if test="${not empty requestScope.filtreChambre}"><c:param name="chambre" value="${requestScope.filtreChambre}" /></c:if>
	<c:param name="tri" value="${colonne}" />
	<c:param name="ordre" value="${actif and croissant ? 'desc' : 'asc'}" />
</c:url>
<th aria-sort="${not actif ? 'none' : (croissant ? 'ascending' : 'descending')}">
	<a href="<c:out value='${adresse}'/>" class="tri${actif ? ' tri-actif' : ''}"
		title="Trier par <c:out value='${libelle}'/>"><c:out value="${libelle}" /><span class="fleche" aria-hidden="true">${not actif ? '↕' : (croissant ? '▲' : '▼')}</span></a>
</th>
