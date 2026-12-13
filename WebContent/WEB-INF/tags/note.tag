<%@ tag pageEncoding="UTF-8" body-content="empty" description="Note sur 20 au format français (14,5 / 20), ou « pas encore de note »" %>
<%@ attribute name="valeur" required="true" type="java.lang.Float" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:choose>
	<c:when test="${empty valeur}"><span class="info">pas encore de note</span></c:when>
	<c:otherwise><fmt:formatNumber value="${valeur}" maxFractionDigits="2" /> / 20</c:otherwise>
</c:choose>
