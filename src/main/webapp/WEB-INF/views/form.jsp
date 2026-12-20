<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>

<c:set var="base" value="${pageContext.request.contextPath}/sessions"/>

<!DOCTYPE html>
<html lang="ru">
<head>
    <title>Добавить занятие</title>
</head>
<body>

<h1>Добавить занятие</h1>

<c:if test="${not empty error}">
    <p style="color: red;">
        <c:out value="${error}"/>
    </p>
</c:if>

<c:choose>
    <c:when test="${empty trainers or empty workoutTypes}">
        <p>
            Сначала добавьте тренера и вид тренировки
            через консольное меню.
        </p>
    </c:when>

    <c:otherwise>
        <form method="post" action="${base}/new">

            <p>
                <label>Тренер<br>
                    <select name="trainerId" required>

                        <option value="">Выберите тренера</option>

                        <c:forEach var="t" items="${trainers}">
                            <option value="${t.id}"
                                    ${param.trainerId eq t.id.toString() ? 'selected' : ''}>
                                <c:out value="${t.fullName}"/>
                            </option>
                        </c:forEach>

                    </select>
                </label>
            </p>

            <p>
                <label>Вид тренировки<br>
                    <select name="workoutTypeId" required>

                        <option value="">Выберите тренировку</option>

                        <c:forEach var="w" items="${workoutTypes}">
                            <option value="${w.id}"
                                    ${param.workoutTypeId eq w.id.toString() ? 'selected' : ''}>
                                <c:out value="${w.name}"/>
                            </option>
                        </c:forEach>

                    </select>
                </label>
            </p>

            <p>
                <label>Начало занятия<br>
                    <input type="datetime-local"
                           name="startsAt"
                           value="${fn:escapeXml(param.startsAt)}"
                           required>
                </label>
            </p>

            <p>
                <label>Окончание занятия<br>
                    <input type="datetime-local"
                           name="endsAt"
                           value="${fn:escapeXml(param.endsAt)}"
                           required>
                </label>
            </p>

            <p>
                <label>Уровень подготовки<br>
                    <select name="level" required>

                        <c:forEach var="level" items="${levels}">
                            <option value="${level}"
                                    ${param.level eq level.name() ? 'selected' : ''}>
                                ${level}
                            </option>
                        </c:forEach>

                    </select>
                </label>
            </p>

            <p>
                <label>Количество мест<br>
                    <input type="number"
                           name="capacity"
                           min="1"
                           value="${fn:escapeXml(param.capacity)}"
                           required>
                </label>
            </p>

            <p>
                <button type="submit">Добавить</button>
            </p>

        </form>
    </c:otherwise>
</c:choose>

<p>
    <a href="${base}">Вернуться к списку занятий</a>
</p>

</body>
</html>