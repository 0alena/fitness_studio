<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>

<c:set var="base" value="${pageContext.request.contextPath}/sessions"/>

<!DOCTYPE html>
<html lang="ru">
<head>
    <title>Поиск занятий</title>
</head>
<body>

<h1>Поиск занятий</h1>

<form method="get" action="${base}/search">

    <input type="text"
           name="name"
           value="${fn:escapeXml(query)}"
           placeholder="Название тренировки"
           required>

    <button type="submit">Найти</button>

</form>

<c:if test="${not empty query}">

    <c:choose>
        <c:when test="${empty sessions}">
            <p>
                По запросу «<c:out value="${query}"/>»
                ничего не найдено.
            </p>
        </c:when>

        <c:otherwise>

            <p>Найдено занятий — ${fn:length(sessions)}</p>

            <table border="1" cellpadding="6" cellspacing="0">
                <tr>
                    <th>№</th>
                    <th>Тренировка</th>
                    <th>Тренер</th>
                    <th>Начало</th>
                    <th>Окончание</th>
                    <th>Статус</th>
                </tr>

                <c:forEach var="item"
                           items="${sessions}"
                           varStatus="row">

                    <tr>
                        <td>${row.count}</td>

                        <td>
                            <c:out value="${item.workoutType.name}"/>
                        </td>

                        <td>
                            <c:out value="${item.trainer.fullName}"/>
                        </td>

                        <td>${fn:replace(item.startsAt, 'T', ' ')}</td>

                        <td>${fn:replace(item.endsAt, 'T', ' ')}</td>

                        <td>${item.status}</td>
                    </tr>

                </c:forEach>
            </table>

        </c:otherwise>
    </c:choose>

</c:if>

<p>
    <a href="${base}">Вернуться к списку занятий</a>
</p>

</body>
</html>