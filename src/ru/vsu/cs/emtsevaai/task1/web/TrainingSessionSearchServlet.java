package ru.vsu.cs.emtsevaai.task1.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ru.vsu.cs.emtsevaai.task1.entity.TrainingSession;

import java.io.IOException;
import java.util.List;

@WebServlet("/sessions/search")
public class TrainingSessionSearchServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        setUtf8(response);

        String name = request.getParameter("name");
        String query = name == null ? "" : name.strip();

        List<TrainingSession> sessions = query.isEmpty()
                ? List.of()
                : sessionService.findByWorkoutTypeName(query);

        request.setAttribute("sessions", sessions);
        request.setAttribute("query", query);

        request.getRequestDispatcher("/WEB-INF/views/search.jsp")
                .forward(request, response);
    }
}