<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/jspf/top.jspf" %>

<h1><fmt:message key="title.history"/></h1>

<c:choose>
    <c:when test="${empty currencies}">
        <p class="muted"><fmt:message key="msg.noCurrencies"/></p>
        <p><a href="${ctx}/app?action=addCurrencyForm"><fmt:message key="nav.addCurrency"/></a></p>
    </c:when>
    <c:otherwise>
        <form method="get" action="${ctx}/app" class="filter">
            <input type="hidden" name="action" value="history">
            <label><fmt:message key="label.currency"/>
                <select name="currencyId">
                    <c:forEach var="c" items="${currencies}">
                        <option value="${c.id}" ${c.id == selectedCurrencyId ? 'selected' : ''}>
                            <c:out value="${c.code}"/> - <c:out value="${c.name}"/>
                        </option>
                    </c:forEach>
                </select>
            </label>
            <label><fmt:message key="label.dateFrom"/>
                <input type="date" name="from" value="${from}">
            </label>
            <label><fmt:message key="label.dateTo"/>
                <input type="date" name="to" value="${to}">
            </label>
            <button type="submit"><fmt:message key="btn.show"/></button>
        </form>

        <c:if test="${not empty currency}">
            <h2><c:out value="${currency.code}"/> - <c:out value="${currency.name}"/></h2>
            <c:choose>
                <c:when test="${empty rates}">
                    <p class="muted"><fmt:message key="msg.noRates"/></p>
                </c:when>
                <c:otherwise>
                    <table>
                        <thead>
                        <tr>
                            <th><fmt:message key="col.date"/></th>
                            <th class="num"><fmt:message key="col.nominal"/></th>
                            <th class="num"><fmt:message key="col.rate"/></th>
                            <th></th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach var="r" items="${rates}">
                            <tr>
                                <td>${r.rateDate}</td>
                                <td class="num">${r.nominal}</td>
                                <td class="num"><fmt:formatNumber value="${r.rate}" minFractionDigits="4"
                                                                  maxFractionDigits="4" groupingUsed="false"/></td>
                                <td>
                                    <form method="post" action="${ctx}/app" class="inline"
                                          onsubmit="return confirm('<fmt:message key="confirm.delete"/>');">
                                        <input type="hidden" name="action" value="deleteRate">
                                        <input type="hidden" name="id" value="${r.id}">
                                        <input type="hidden" name="currencyId" value="${currency.id}">
                                        <button type="submit" class="danger"><fmt:message key="btn.delete"/></button>
                                    </form>
                                </td>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </table>

                    <c:if test="${not empty stats}">
                        <div class="stats">
                            <b><fmt:message key="stat.title"/></b>
                            <ul>
                                <li><fmt:message key="stat.count"/>: ${stats.count}</li>
                                <li><fmt:message key="stat.min"/>: <fmt:formatNumber value="${stats.min}"
                                        minFractionDigits="4" maxFractionDigits="6" groupingUsed="false"/></li>
                                <li><fmt:message key="stat.max"/>: <fmt:formatNumber value="${stats.max}"
                                        minFractionDigits="4" maxFractionDigits="6" groupingUsed="false"/></li>
                                <li><fmt:message key="stat.avg"/>: <fmt:formatNumber value="${stats.avg}"
                                        minFractionDigits="4" maxFractionDigits="6" groupingUsed="false"/></li>
                            </ul>
                        </div>
                    </c:if>
                </c:otherwise>
            </c:choose>
        </c:if>
    </c:otherwise>
</c:choose>

<%@ include file="/WEB-INF/jspf/bottom.jspf" %>
