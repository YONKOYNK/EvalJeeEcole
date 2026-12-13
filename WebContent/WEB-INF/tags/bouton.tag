<%@ tag language="java" pageEncoding="UTF-8" body-content="empty" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="droits" uri="/WEB-INF/droits.tld" %>
<%@ attribute name="idaction" required="true" %>
<%@ attribute name="libelle" required="true" %>
<%@ attribute name="classe" required="false" %>
<%@ attribute name="confirmation" required="false" %>
<%@ attribute name="n1" required="false" %>
<%@ attribute name="v1" required="false" %>
<%@ attribute name="n2" required="false" %>
<%@ attribute name="v2" required="false" %>
<%--
  Bouton qui envoie une action du contrôleur en POST (obligatoire pour les suppressions).
  Les paramètres passent dans des champs cachés : rien n'apparaît dans l'adresse du navigateur.
  Exemple : <app:bouton idaction="deleteEleve" libelle="Supprimer" n1="numelev" v1="${e.num}" confirmation="Supprimer cet élève ?"/>
  Le bouton n'est pas affiché si l'utilisateur connecté n'a pas le droit d'exécuter l'action (classe metier.Droits).
--%>
<c:if test="${droits:autorise(sessionScope.utilisateur, idaction)}">
<c:url var="adresse" value="/ControleurPrincipal" />
<form method="post" action="<c:out value='${adresse}'/>" class="enligne"
	<c:if test="${not empty confirmation}">data-confirm="<c:out value='${confirmation}'/>" onsubmit="return confirm(this.dataset.confirm);"</c:if>>
	<input type="hidden" name="idaction" value="<c:out value='${idaction}'/>" />
	<c:if test="${not empty n1}"><input type="hidden" name="<c:out value='${n1}'/>" value="<c:out value='${v1}'/>" /></c:if>
	<c:if test="${not empty n2}"><input type="hidden" name="<c:out value='${n2}'/>" value="<c:out value='${v2}'/>" /></c:if>
	<button type="submit" class="<c:out value='${empty classe ? "bouton" : classe}'/>"><c:out value="${libelle}" /></button>
</form>
</c:if>
