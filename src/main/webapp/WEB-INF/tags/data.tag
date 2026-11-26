<%@ tag language="java" pageEncoding="UTF-8" body-content="empty" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ attribute name="valor" required="false" %>
<%-- "2026-09-14 17:24:57" -> "14/09/2026 17:24" --%>
<c:if test="${fn:length(valor) ge 16}"><c:out value="${fn:substring(valor, 8, 10)}/${fn:substring(valor, 5, 7)}/${fn:substring(valor, 0, 4)} ${fn:substring(valor, 11, 16)}"/></c:if>
