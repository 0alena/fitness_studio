package ru.vsu.cs.emtsevaai.task1.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ru.vsu.cs.emtsevaai.task1.entity.enums.TrainingLevel;
import ru.vsu.cs.emtsevaai.task1.ex.AppException;
import ru.vsu.cs.emtsevaai.task1.ex.ValidationException;
import ru.vsu.cs.emtsevaai.task1.service.dto.CreateTrainingSessionRequest;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;

@WebServlet("/sessions/new")
public class TrainingSessionAddServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        showForm(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        try {
            CreateTrainingSessionRequest data =
                    new CreateTrainingSessionRequest(
                            trainerService.getTrainer(
                                    parseUuid(field(request, "trainerId"))
                            ),
                            workoutTypeService.getWorkoutType(
                                    parseUuid(field(request, "workoutTypeId"))
                            ),
                            LocalDateTime.parse(field(request, "startsAt")),
                            LocalDateTime.parse(field(request, "endsAt")),
                            TrainingLevel.valueOf(field(request, "level")),
                            Integer.parseInt(field(request, "capacity"))
                    );

            sessionService.createSession(data);

            response.sendRedirect(request.getContextPath() + "/sessions");
            return;

        } catch (AppException e) {
            request.setAttribute("error", e.getMessage());

        } catch (DateTimeParseException e) {
            request.setAttribute(
                    "error",
                    "Проверьте дату и время занятия."
            );

        } catch (NumberFormatException e) {
            request.setAttribute(
                    "error",
                    "Укажите целое число мест."
            );

        } catch (IllegalArgumentException e) {
            request.setAttribute(
                    "error",
                    "Выберите уровень подготовки."
            );
        }

        showForm(request, response);
    }

    private void showForm(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        setUtf8(response);

        request.setAttribute("trainers", trainerService.getAllTrainers());

        request.setAttribute(
                "workoutTypes",
                workoutTypeService.getAllWorkoutTypes()
        );

        request.setAttribute("levels", TrainingLevel.values());

        request.getRequestDispatcher("/WEB-INF/views/form.jsp")
                .forward(request, response);
    }

    private String field(HttpServletRequest request, String name) {
        String value = request.getParameter(name);

        if (value == null || value.isBlank()) {
            throw new ValidationException("Заполните все поля.");
        }

        return value.strip();
    }
}