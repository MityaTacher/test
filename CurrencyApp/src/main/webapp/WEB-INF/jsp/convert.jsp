<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/jspf/top.jspf" %>

<h1><fmt:message key="title.convert"/></h1>

<form method="get" action="${ctx}/app" class="card">
    <input type="hidden" name="action" value="convert">

    <label><fmt:message key="label.amount"/>
        <input type="text" name="amount" inputmode="decimal" required placeholder="100"
               value="<c:out value="${param.amount}"/>">
    </label>

    <label><fmt:message key="label.from"/>
        <select name="from">
            <option value="RUB" ${fromCode == 'RUB' ? 'selected' : ''}>RUB</option>
            <c:forEach var="c" items="${currencies}">
                <option value="${c.code}" ${fromCode == c.code ? 'selected' : ''}>
                    <c:out value="${c.code}"/> - <c:out value="${c.name}"/>
                </option>
            </c:forEach>
        </select>
    </label>

    <label><fmt:message key="label.to"/>
        <select name="to">
            <option value="RUB" ${toCode == 'RUB' ? 'selected' : ''}>RUB</option>
            <c:forEach var="c" items="${currencies}">
                <option value="${c.code}" ${toCode == c.code ? 'selected' : ''}>
                    <c:out value="${c.code}"/> - <c:out value="${c.name}"/>
                </option>
            </c:forEach>
        </select>
    </label>

    <button type="submit"><fmt:message key="btn.convert"/></button>
</form>

<c:if test="${not empty result}">
    <div class="result">
        <fmt:message key="convert.result"/>:
        <b><fmt:formatNumber value="${amountValue}" maxFractionDigits="8" groupingUsed="false"/>
            <c:out value="${fromCode}"/> =
            <fmt:formatNumber value="${result}" minFractionDigits="2" maxFractionDigits="4" groupingUsed="false"/>
            <c:out value="${toCode}"/></b>
    </div>
</c:if>

<%@ include file="/WEB-INF/jspf/bottom.jspf" %>
