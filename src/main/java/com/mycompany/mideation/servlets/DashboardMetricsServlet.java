package com.mycompany.mideation.servlets;

import com.google.gson.Gson;
import com.mycompany.mideation.monitoring.AppEventRegistry;
import com.mycompany.mideation.monitoring.AppSessionTracker;
import com.mycompany.mideation.monitoring.DashboardDatabaseReader;
import com.mycompany.mideation.monitoring.RuntimeMetricsService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

@WebServlet("/api/dashboard-metrics")
public class DashboardMetricsServlet extends HttpServlet {

    private final Gson gson = new Gson();
    private final DashboardDatabaseReader databaseReader = new DashboardDatabaseReader();
    private final RuntimeMetricsService runtimeMetricsService = new RuntimeMetricsService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        HttpSession session = req.getSession(false);

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("database", databaseReader.readSummary());
        payload.put("runtime", runtimeMetricsService.collect());
        payload.put("activeSessions", AppSessionTracker.getActiveSessions());
        payload.put("currentUser", session == null ? null : session.getAttribute("user"));
        payload.put("events", AppEventRegistry.recentEvents());

        resp.getWriter().write(gson.toJson(payload));
    }
}
