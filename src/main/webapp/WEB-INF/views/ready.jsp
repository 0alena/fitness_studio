<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>

<c:set var="base" value="${pageContext.request.contextPath}/sessions"/>

<!DOCTYPE html>
<html lang="ru">
<head>
    <title>Пора завершить</title>
</head>
<body>

<h1>Пора завершить</h1>

<c:choose>
    <c:when test="${empty sessions}">
        <p>Сейчас нет занятий, которые пора завершить.</p>
    </c:when>

    <c:otherwise>

        <table border="1" cellpadding="6" cellspacing="0">
            <tr>
                <th>№</th>
                <th>Тренировка</th>
                <th>Тренер</th>
                <th>Окончание</th>
                <th>Действие</th>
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

                    <td>${fn:replace(item.endsAt, 'T', ' ')}</td>

                    <td>
                        <form method="post" action="${base}/complete">

                            <input type="hidden"
                                   name="id"
                                   value="${item.id}">

                            <input type="hidden"
                                   name="returnTo"
                                   value="ready">

                            <button type="submit">
                                Завершить
                            </button>

                        </form>
                    </td>
                </tr>

            </c:forEach>
        </table>

    </c:otherwise>
</c:choose>

<p>
    <a href="${base}">Вернуться к списку занятий</a>
</p>

</body>
</html>