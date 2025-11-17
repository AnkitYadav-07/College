package com.college.portal.controller;

import com.college.portal.dao.EventDAO;
import com.college.portal.dao.EventRegistrationDAO;
import com.college.portal.model.Event;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

@WebServlet("/MarkAttendanceServlet")
public class MarkAttendanceServlet extends HttpServlet {

    private final EventRegistrationDAO eventRegDAO = new EventRegistrationDAO();
    private final EventDAO eventDAO = new EventDAO();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        int userId = (Integer) session.getAttribute("userId");
        String role = (String) session.getAttribute("role");

        int registrationId;
        int eventId;
        try {
            registrationId = Integer.parseInt(request.getParameter("registrationId"));
            eventId = Integer.parseInt(request.getParameter("eventId"));
        } catch (Exception ex) {
            response.sendRedirect(request.getContextPath() + "/error.jsp?msg=Invalid parameters");
            return;
        }

        Event event = eventDAO.getEventById(eventId);
        if (event == null) {
            response.sendRedirect(request.getContextPath() + "/error.jsp?msg=Event not found");
            return;
        }

        // Only admin or the event organizer (faculty) can mark attendance
        if ("faculty".equalsIgnoreCase(role) && event.getOrganizerId() != userId) {
            response.sendRedirect(request.getContextPath() + "/error.jsp?msg=Unauthorized");
            return;
        }

        boolean ok = eventRegDAO.markAttendance(registrationId);
        String target = (request.getParameter("redirectTo") != null)
                ? request.getParameter("redirectTo")
                : "faculty/view-registrations.jsp";

        if (ok) {
            response.sendRedirect(request.getContextPath() + "/" + target + "?eventId=" + eventId + "&success=Attendance marked");
        } else {
            response.sendRedirect(request.getContextPath() + "/" + target + "?eventId=" + eventId + "&error=Failed to mark attendance");
        }
    }
}