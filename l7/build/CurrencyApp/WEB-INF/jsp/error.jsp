<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%-- Страница ошибок: вызывается контейнером по настройкам error-page в web.xml.
     Сведения об ошибке берутся из pageContext.errorData. --%>
<c:set var="pageTitleKey" value="title.error" scope="request"/>
<%@ include file="/WEB-INF/jspf/top.jspf" %>

<h1><fmt:message key="error.heading"/></h1>
<div class="error">
    <p><fmt:message key="error.status"/>: <b>${pageContext.errorData.statusCode}</b></p>
    <p><fmt:message key="error.uri"/>: <c:out value="${pageContext.errorData.requestURI}"/></p>
    <p>
        <c:choose>
            <c:when test="${pageContext.errorData.statusCode == 404}"><fmt:message key="error.text404"/></c:when>
            <c:otherwise><fmt:message key="error.text500"/></c:otherwise>
        </c:choose>
    </p>
</div>
<p><a href="${ctx}/app"><fmt:message key="error.back"/></a></p>

<%@ include file="/WEB-INF/jspf/bottom.jspf" %>
