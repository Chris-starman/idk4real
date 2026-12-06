package com.example;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.UUID;
import java.util.logging.ConsoleHandler;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

@WebServlet("/process")
public class ProcessServlet extends HttpServlet {

    private static final Logger LOGGER = Logger.getLogger(ProcessServlet.class.getName());

    @Override
    public void init() throws ServletException {
        super.init();

        Level configuredLevel = Level.INFO;
        String levelName = System.getenv("APP_LOG_LEVEL");
        if (levelName != null && !levelName.isBlank()) {
            try {
                configuredLevel = Level.parse(levelName.trim().toUpperCase());
            } catch (IllegalArgumentException exception) {
                getServletContext().log("Invalid APP_LOG_LEVEL; using INFO", exception);
            }
        }

        for (var handler : LOGGER.getHandlers()) {
            LOGGER.removeHandler(handler);
            handler.close();
        }
        ConsoleHandler consoleHandler = new ConsoleHandler();
        consoleHandler.setLevel(configuredLevel);
        consoleHandler.setFormatter(new SimpleFormatter());
        LOGGER.setUseParentHandlers(false);
        LOGGER.addHandler(consoleHandler);
        LOGGER.setLevel(configuredLevel);
        LOGGER.info("Application event logging initialized at level " + configuredLevel.getName());
    }

    // MUST BE PUBLIC: Changing this from protected to public allows your test to call it
    @Override
    public void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String requestId = UUID.randomUUID().toString();
        long startedAt = System.nanoTime();
        LOGGER.info(() -> "requestId=" + requestId + " event=form_submission_received method=POST");

        String name = request.getParameter("username");
        if (name == null || name.trim().isEmpty()) {
            ApplicationMetrics.recordInvalidInput();
            LOGGER.warning(() -> "requestId=" + requestId + " event=input_validation_failed reason=missing_or_blank_username");
            name = "Anonymous";
        }

        request.setAttribute("usernameAttr", name);
        RequestDispatcher dispatcher = request.getRequestDispatcher("/result.jsp");
        try {
            dispatcher.forward(request, response);
            long durationNanos = System.nanoTime() - startedAt;
            ApplicationMetrics.recordSubmissionSuccess(durationNanos);
            long durationMs = durationNanos / 1_000_000;
            LOGGER.info(() -> "requestId=" + requestId + " event=result_forwarded outcome=success durationMs=" + durationMs);
        } catch (ServletException | IOException exception) {
            ApplicationMetrics.recordSubmissionFailure(System.nanoTime() - startedAt);
            LOGGER.log(Level.SEVERE,
                    "requestId=" + requestId + " event=result_forwarded outcome=failure", exception);
            throw exception;
        }
    }

    // Optional: Standard practice to forward GET requests to the POST handler or index
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doPost(request, response);
    }
}
