package ru.vsu.cs.emtsevaai.task1.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ru.vsu.cs.emtsevaai.task1.ex.ValidationException;
import ru.vsu.cs.emtsevaai.task1.factory.FitnessStudioServices;
import ru.vsu.cs.emtsevaai.task1.service.TrainerService;
import ru.vsu.cs.emtsevaai.task1.service.TrainingSessionService;
import ru.vsu.cs.emtsevaai.task1.service.WorkoutTypeService;

import java.io.IOException;
import java.util.UUID;

public abstract class BaseServlet extends HttpServlet {

    protected TrainingSessionService sessionService;
    protected TrainerService trainerService;
    protected WorkoutTypeService workoutTypeService;

    @Override
    public void init() {
        Object attribute = getServletContext()
                .getAttribute(AppContextListener.SERVICES_ATTR);

        if (!(attribute instanceof FitnessStudioServices services)) {
            throw new IllegalStateException(
                    "Сервисы фитнес-студии не найдены в ServletContext"
            );
        }

        sessionService = services.getSessionService();
        trainerService = services.getTrainerService();
        workoutTypeService = services.getWorkoutTypeService();
    }

    protected void setUtf8(HttpServletResponse response) {
        response.setContentType("text/html; charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
    }

    protected UUID parseUuid(String idStr) {
        if (idStr == null || idStr.isBlank()) {
            throw new ValidationException(
                    "Не указан идентификатор"
            );
        }

        try {
            return UUID.fromString(idStr.strip());

        } catch (IllegalArgumentException e) {
            throw new ValidationException(
                    "Некорректный идентификатор"
            );
        }
    }

    protected void forwardWithError(
            HttpServletRequest request,
            HttpServletResponse response,
            String error,
            String view
    ) throws ServletException, IOException {

        setUtf8(response);

        request.setAttribute("error", error);
        request.setAttribute(
                "sessions",
                sessionService.getAllSessions()
        );

        request.getRequestDispatcher(view).forward(request, response);
    }
}