<%@ tag language="java" pageEncoding="UTF-8" body-content="empty" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="droits" uri="/WEB-INF/droits.tld" %>
<%@ attribute name="idaction" required="true" %>
<%@ attribute name="libelle" required="true" %>
<%@ attribute name="classe" required="false" %>
<%@ attribute name="n1" required="false" %>
<%@ attribute name="v1" required="false" %>
<%@ attribute name="n2" required="false" %>
<%@ attribute name="v2" required="false" %>
<%--
  Lien vers une action du contrôleur : <app:lien idaction="getallEleves" libelle="Tous les élèves"/>
  Jusqu'à deux paramètres supplémentaires (n1/v1 et n2/v2). Les valeurs sont encodées automatiquement.
  Le lien n'est pas affiché si l'utilisateur connecté n'a pas le droit d'exécuter l'action (classe metier.Droits).
--%>
<c:if test="${droits:autorise(sessionScope.utilisateur, idaction)}">
<c:url var="adresse" value="/ControleurPrincipal">
	<c:param name="idaction" value="${idaction}" />
	<c:if test="${not empty n1}"><c:param name="${n1}" value="${v1}" /></c:if>
	<c:if test="${not empty n2}"><c:param name="${n2}" value="${v2}" /></c:if>
</c:url>
<a href="<c:out value='${adresse}'/>" class="<c:out value='${empty classe ? "lien" : classe}'/>"><c:out value="${libelle}" /></a>
</c:if>
