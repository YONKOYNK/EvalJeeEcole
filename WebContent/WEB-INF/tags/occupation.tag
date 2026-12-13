<%@ tag pageEncoding="UTF-8" body-content="empty" description="Occupants / capacité d'une chambre, avec une étiquette libre, n place(s) ou complète" %>
<%@ attribute name="chambre" required="true" type="com.crea.jee.models.Chambre" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:out value="${chambre.nbOccupants} / ${chambre.capacite}" />
<c:choose>
	<c:when test="${chambre.complete}"><span class="etiquette retard">complète</span></c:when>
	<c:when test="${chambre.libre}"><span class="etiquette libre">libre</span></c:when>
	<c:otherwise><span class="etiquette libre"><c:out value="${chambre.placesLibres}" /> place(s)</span></c:otherwise>
</c:choose>
