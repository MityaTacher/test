<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/jspf/top.jspf" %>

<h1><fmt:message key="title.addRate"/></h1>

<c:choose>
    <c:when test="${empty currencies}">
        <p class="muted"><fmt:message key="msg.noCurrencies"/></p>
        <p><a href="${ctx}/app?action=addCurrencyForm"><fmt:message key="nav.addCurrency"/></a></p>
    </c:when>
    <c:otherwise>
        <form method="post" action="${ctx}/app" class="card">
            <input type="hidden" name="action" value="addRate">

            <label><fmt:message key="label.currency"/>
                <select name="currencyId">
                    <c:forEach var="c" items="${currencies}">
                        <option value="${c.id}" ${c.id == selectedCurrencyId ? 'selected' : ''}>
                            <c:out value="${c.code}"/> - <c:out value="${c.name}"/>
                        </option>
                    </c:forEach>
                </select>
            </label>

            <label><fmt:message key="label.date"/>
                <input type="date" name="date" required
                       value="<c:out value="${empty param.date ? today : param.date}"/>">
            </label>

            <label><fmt:message key="label.nominal"/>
                <input type="number" name="nominal" min="1" max="1000000" required
                       value="<c:out value="${empty param.nominal ? 1 : param.nominal}"/>">
            </label>

            <label><fmt:message key="label.rate"/>
                <input type="text" name="rate" inputmode="decimal" required placeholder="90.5000"
                       value="<c:out value="${param.rate}"/>">
            </label>

            <button type="submit"><fmt:message key="btn.save"/></button>
        </form>
    </c:otherwise>
</c:choose>

<%@ include file="/WEB-INF/jspf/bottom.jspf" %>
