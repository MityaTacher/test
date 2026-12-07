<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/jspf/top.jspf" %>

<h1><fmt:message key="title.addCurrency"/></h1>

<form method="post" action="${ctx}/app" class="card">
    <input type="hidden" name="action" value="addCurrency">

    <label><fmt:message key="label.code"/>
        <input type="text" name="code" maxlength="3" required pattern="[A-Za-z]{3}" placeholder="USD"
               value="<c:out value="${param.code}"/>">
    </label>

    <label><fmt:message key="label.name"/>
        <input type="text" name="name" maxlength="100" required
               value="<c:out value="${param.name}"/>">
    </label>

    <button type="submit"><fmt:message key="btn.add"/></button>
</form>

<%@ include file="/WEB-INF/jspf/bottom.jspf" %>
