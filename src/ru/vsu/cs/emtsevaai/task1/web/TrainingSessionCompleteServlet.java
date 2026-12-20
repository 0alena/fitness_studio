package ru.vsu.cs.emtsevaai.task1.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ru.vsu.cs.emtsevaai.task1.ex.AppException;

import java.io.IOException;
import java.util.UUID;

@WebServlet("/sessions/complete")
public class TrainingSessionCompleteServlet extends BaseServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        try {
            UUID id = parseUuid(request.getParameter("id"));

            sessionService.completeSession(id);

            String path = "ready".equals(request.getParameter("returnTo"))
                    ? "/sessions/ready"
                    : "/sessions";

            response.sendRedirect(request.getContextPath() + path);

        } catch (AppException e) {
            forwardWithError(
                    request,
                    response,
                    e.getMessage(),
                    "/WEB-INF/views/list.jsp"
            );
        }
    }
}