package com.college.portal.controller;

import com.college.portal.dao.EventDAO;
import com.college.portal.dao.EventRegistrationDAO;
import com.college.portal.model.Event;
import com.college.portal.model.EventRegistration;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/AttendanceReportServlet")
public class AttendanceReportServlet extends HttpServlet {

    private EventRegistrationDAO eventRegDAO = new EventRegistrationDAO();
    private EventDAO eventDAO = new EventDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession();

        // Session validation
        Integer sessionUserId = (Integer) session.getAttribute("userId");
        String role = (String) session.getAttribute("role");

        if (sessionUserId == null || role == null) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Please login to continue.");
            return;
        }

        // Read event ID
        int eventId;
        try {
            eventId = Integer.parseInt(request.getParameter("eventId"));
        } catch (Exception e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid event ID.");
            return;
        }

        // Fetch the event
        Event event = eventDAO.getEventById(eventId);
        if (event == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Event not found.");
            return;
        }

        // ========================= ACCESS CONTROL =========================
        boolean isAdmin = "admin".equalsIgnoreCase(role);
        boolean isFacultyOrganizer = "faculty".equalsIgnoreCase(role) 
                && event.getOrganizerId() == sessionUserId;

        if (!isAdmin && !isFacultyOrganizer) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, 
                "You are not allowed to access this report.");
            return;
        }
        // ==================================================================

        // Load registrations
        List<EventRegistration> registrations = eventRegDAO.getEventRegistrations(eventId);

        // Prepare CSV response
        response.setContentType("text/csv;charset=UTF-8");
        String fileName = ("attendance_" + event.getTitle() + "_" + System.currentTimeMillis())
                .replaceAll("[^a-zA-Z0-9_]", "_");

        response.setHeader("Content-Disposition", 
                "attachment; filename=\"" + fileName + ".csv\"");

        PrintWriter writer = response.getWriter();

        // CSV Header
        writer.println("\"Registration ID\",\"Event ID\",\"Event Title\",\"Student ID\","
                     + "\"Student Name\",\"Email\",\"Status\",\"Registration Date\"");

        // Data rows
        for (EventRegistration reg : registrations) {

            String studentName = reg.getStudentName() != null ? escape(reg.getStudentName()) : "N/A";
            String email = reg.getStudentEmail() != null ? escape(reg.getStudentEmail()) : "N/A";

            writer.printf("\"%d\",\"%d\",\"%s\",\"%d\",\"%s\",\"%s\",\"%s\",\"%s\"%n",
                    reg.getRegistrationId(),
                    reg.getEventId(),
                    escape(event.getTitle()),
                    reg.getUserId(),
                    studentName,
                    email,
                    escape(reg.getStatus()),
                    reg.getRegistrationDate() != null 
                        ? reg.getRegistrationDate().toString() : "N/A"
            );
        }

        writer.flush();
        writer.close();
    }

    // Escape CSV values
    private String escape(String value) {
        if (value == null) return "";
        return value.replace("\"", "\"\"");
    }
}