<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, lab6.TextFragment" %>
<%
    @SuppressWarnings("unchecked")
    List<TextFragment> fragments = (List<TextFragment>) request.getAttribute("fragments");
    if (fragments == null) {            // страницу открыли напрямую, минуя сервлет
        response.sendRedirect(request.getContextPath() + "/index.jsp");
        return;
    }
%>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <title>Результат</title>
    <style>
        body { font-family: "Times New Roman", serif; margin: 30px auto; max-width: 1100px; padding: 0 16px; }
        .params { font-family: Arial, sans-serif; font-size: 14px; color: #444; margin-bottom: 16px; }
        .note { font-family: Arial, sans-serif; font-size: 14px; color: #8a5a00; background: #fff4dd;
                border: 1px solid #e6c98a; padding: 8px; margin-bottom: 16px; }
        .frag { margin: 4px 0; line-height: 1.2; }
        .size { font-family: Arial, sans-serif; font-size: 11px; color: #999; margin-right: 8px; }
        a { font-family: Arial, sans-serif; }
    </style>
</head>
<body>
<div class="params">
    Размер шрифта первой строки: <b>${fontSize} px</b>,
    строк: <b><%= fragments.size() %></b>,
    шаг увеличения: <b>${step} px</b>
</div>

<% if (request.getAttribute("note") != null) { %>
    <div class="note">${note}</div>
<% } %>

<% for (TextFragment f : fragments) { %>
    <div class="frag" style="font-size: <%= f.getFontSize() %>px;">
        <span class="size"><%= f.getFontSize() %>px</span><%= f.getHtmlText() %>
    </div>
<% } %>

<p><a href="${pageContext.request.contextPath}/index.jsp">&larr; Назад к форме</a></p>
</body>
</html>
