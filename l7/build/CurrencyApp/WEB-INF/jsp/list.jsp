<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/jspf/top.jspf" %>

<h1><fmt:message key="title.list"/></h1>

<c:choose>
    <c:when test="${empty rates}">
        <p class="muted"><fmt:message key="msg.noData"/></p>
    </c:when>
    <c:otherwise>
        <table>
            <thead>
            <tr>
                <th><fmt:message key="col.code"/></th>
                <th><fmt:message key="col.name"/></th>
                <th class="num"><fmt:message key="col.nominal"/></th>
                <th class="num"><fmt:message key="col.rate"/></th>
                <th><fmt:message key="col.date"/></th>
                <th></th>
            </tr>
            </thead>
            <tbody>
            <c:forEach var="r" items="${rates}">
                <tr>
                    <td><b><c:out value="${r.currency.code}"/></b></td>
                    <td><c:out value="${r.currency.name}"/></td>
                    <td class="num">${r.nominal}</td>
                    <td class="num"><fmt:formatNumber value="${r.rate}" minFractionDigits="4"
                                                      maxFractionDigits="4" groupingUsed="false"/></td>
                    <td>${r.rateDate}</td>
                    <td><a href="${ctx}/app?action=history&amp;currencyId=${r.currency.id}"><fmt:message key="link.history"/></a></td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </c:otherwise>
</c:choose>
<p class="muted"><fmt:message key="note.demo"/></p>

<%@ include file="/WEB-INF/jspf/bottom.jspf" %>
