package ru.vsu.cs.emtsevaai.task1.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/sessions")
public class TrainingSessionListServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        setUtf8(response);

        request.setAttribute("sessions", sessionService.getAllSessions());

        request.getRequestDispatcher("/WEB-INF/views/list.jsp")
                .forward(request, response);
    }
}