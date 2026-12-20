package ru.vsu.cs.emtsevaai.task1.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/sessions/ready")
public class TrainingSessionReadyServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        setUtf8(response);

        request.setAttribute(
                "sessions",
                sessionService.findReadyToComplete()
        );

        request.getRequestDispatcher("/WEB-INF/views/ready.jsp")
                .forward(request, response);
    }
}