<%@ tag pageEncoding="UTF-8" body-content="empty" description="Inscrits / capacité d'une UV, avec une étiquette « complète » quand il n'y a plus de place" %>
<%@ attribute name="uv" required="true" type="com.crea.jee.models.Uv" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:choose>
	<c:when test="${empty uv.capacite}"><c:out value="${uv.nbInscrits}" /> <span class="info">(pas de limite)</span></c:when>
	<c:when test="${uv.complete}"><c:out value="${uv.nbInscrits} / ${uv.capacite}" /> <span class="etiquette retard">complète</span></c:when>
	<c:otherwise><c:out value="${uv.nbInscrits} / ${uv.capacite}" /> <span class="etiquette libre"><c:out value="${uv.placesRestantes}" /> libre(s)</span></c:otherwise>
</c:choose>
