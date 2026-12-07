<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <title>Лабораторная работа №6. Вариант 12</title>
    <style>
        body { font-family: Arial, sans-serif; max-width: 560px; margin: 40px auto; padding: 0 16px; }
        h1 { font-size: 22px; }
        label { display: block; margin-top: 14px; font-weight: bold; }
        input[type=number] { width: 120px; padding: 6px; font-size: 16px; }
        small { color: #666; }
        button { margin-top: 20px; padding: 8px 20px; font-size: 16px; cursor: pointer; }
        .error { background: #fde8e8; border: 1px solid #e0a0a0; color: #a00000; padding: 10px; margin-bottom: 10px; }
    </style>
</head>
<body>
<h1>Вывод yjrgddgSFSFSFFS фрагментов текста шрифтами различного размера</h1>

<% if (request.getAttribute("error") != null) { %>
    <div class="error">${error}</div>
<% } %>

<form action="${pageContext.request.contextPath}/FontTextServlet" method="post">
    <label for="fontSize">Размер шрифта первой строки (px)</label>
    <input type="number" id="fontSize" name="fontSize" min="8" max="72"
           value="${empty formFontSize ? 14 : formFontSize}" required>
    <small>от 8 до 72</small>

    <label for="lines">Количество строк</label>
    <input type="number" id="lines" name="lines" min="1" max="50"
           value="${empty formLines ? 10 : formLines}" required>
    <small>от 1 до 50</small>

    <label for="step">Шаг увеличения шрифта на каждой строке (px)</label>
    <input type="number" id="step" name="step" min="0" max="10"
           value="${empty formStep ? 2 : formStep}" required>
    <small>0 - все строки одного размера</small>

    <div><button type="submit">Показать</button></div>
</form>
</body>
</html>
