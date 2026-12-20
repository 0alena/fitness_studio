<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>

<c:set var="base" value="${pageContext.request.contextPath}/sessions"/>

<!DOCTYPE html>
<html lang="ru">
<head>
    <title>Занятия фитнес-студии</title>
</head>
<body>

<h1>Занятия фитнес-студии</h1>

<c:if test="${not empty error}">
    <p style="color: red;">
        <c:out value="${error}"/>
    </p>
</c:if>

<c:choose>
    <c:when test="${empty sessions}">
        <p>Пока нет ни одного занятия.</p>
    </c:when>

    <c:otherwise>
        <table border="1" cellpadding="6" cellspacing="0">
            <tr>
                <th>№</th>
                <th>Тренировка</th>
                <th>Тренер</th>
                <th>Начало</th>
                <th>Окончание</th>
                <th>Уровень</th>
                <th>Мест</th>
                <th>Статус</th>
                <th>Действия</th>
            </tr>

            <c:forEach var="item" items="${sessions}" varStatus="row">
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

                    <td>${item.requiredLevel}</td>

                    <td>${item.capacity}</td>

                    <td>${item.status}</td>

                    <td>
                        <c:if test="${item.status eq 'PLANNED'}">
                            <form method="post"
                                  action="${base}/complete"
                                  style="display:inline">

                                <input type="hidden"
                                       name="id"
                                       value="${item.id}">

                                <button type="submit">
                                    Завершить
                                </button>
                            </form>
                        </c:if>

                        <form method="post"
                              action="${base}/delete"
                              style="display:inline"
                              onsubmit="return confirm('Удалить занятие?')">

                            <input type="hidden"
                                   name="id"
                                   value="${item.id}">

                            <button type="submit">
                                Удалить
                            </button>
                        </form>
                    </td>
                </tr>
            </c:forEach>
        </table>
    </c:otherwise>
</c:choose>

<p>
    <a href="${base}/new">Добавить занятие</a> |
    <a href="${base}/ready">Пора завершить</a> |
    <a href="${base}/search">Поиск</a>
</p>

</body>
</html>