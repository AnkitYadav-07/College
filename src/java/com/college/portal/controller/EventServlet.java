package com.college.portal.controller;

import com.college.portal.dao.EventDAO;
import com.college.portal.dao.EventRegistrationDAO;
import com.college.portal.model.Event;
import com.college.portal.service.EventNotificationService;
import java.io.IOException;
import java.sql.Date;
import java.sql.Time;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet("/EventServlet")
public class EventServlet extends HttpServlet {

    private EventDAO eventDAO = new EventDAO();
    private EventRegistrationDAO eventRegDAO = new EventRegistrationDAO();
    private EventNotificationService notificationService = new EventNotificationService();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getParameter("action");

        switch (action) {
            case "create": createEvent(request, response); break;
            case "update": updateEvent(request, response); break;
            case "delete": deleteEvent(request, response); break;
            case "register": registerForEvent(request, response); break;
            case "unregister": unregisterFromEvent(request, response); break;
            case "archive": archiveEvent(request, response); break;
            case "unarchive": unarchiveEvent(request, response); break;
        }
    }

    // ============================================================
    // CREATE EVENT
    // ============================================================
    private void createEvent(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession();
        Integer userId = (Integer) session.getAttribute("userId");

        if (userId == null) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        Event event = new Event();
        event.setTitle(request.getParameter("title"));
        event.setDescription(request.getParameter("description"));
        event.setEventDate(Date.valueOf(request.getParameter("eventDate")));
        event.setEventTime(Time.valueOf(request.getParameter("eventTime") + ":00"));
        event.setVenue(request.getParameter("venue"));
        event.setCategory(request.getParameter("category"));
        event.setDepartment(request.getParameter("department"));
        event.setMaxParticipants(Integer.parseInt(request.getParameter("maxParticipants")));
        event.setCreatedBy(userId);
        event.setOrganizerId(userId);

        if (eventDAO.createEvent(event)) {
            response.sendRedirect(request.getContextPath() + "/faculty/manage-events.jsp?success=Event created successfully");
        } else {
            response.sendRedirect(request.getContextPath() + "/faculty/create-event.jsp?error=Failed to create event");
        }
    }

    // ============================================================
    // UPDATE EVENT
    // ============================================================
    private void updateEvent(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Event event = new Event();
        event.setEventId(Integer.parseInt(request.getParameter("eventId")));
        event.setTitle(request.getParameter("title"));
        event.setDescription(request.getParameter("description"));
        event.setEventDate(Date.valueOf(request.getParameter("eventDate")));
        event.setEventTime(Time.valueOf(request.getParameter("eventTime") + ":00"));
        event.setVenue(request.getParameter("venue"));
        event.setCategory(request.getParameter("category"));
        event.setDepartment(request.getParameter("department"));
        event.setMaxParticipants(Integer.parseInt(request.getParameter("maxParticipants")));

        if (eventDAO.updateEvent(event)) {
            response.sendRedirect(request.getContextPath() + "/admin/manage-events.jsp?success=Event updated successfully");
        } else {
            response.sendRedirect(request.getContextPath() + "/admin/manage-events.jsp?error=Failed to update event");
        }
    }

    // ============================================================
    // DELETE EVENT
    // ============================================================
    private void deleteEvent(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        int eventId = Integer.parseInt(request.getParameter("eventId"));

        if (eventDAO.deleteEvent(eventId)) {
            response.sendRedirect(request.getContextPath() + "/admin/manage-events.jsp?success=Event deleted successfully");
        } else {
            response.sendRedirect(request.getContextPath() + "/admin/manage-events.jsp?error=Failed to delete event");
        }
    }

    // ============================================================
    // REGISTER STUDENT
    // ============================================================
    private void registerForEvent(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession();
        Integer userId = (Integer) session.getAttribute("userId");

        if (userId == null) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        int eventId = Integer.parseInt(request.getParameter("eventId"));

        if (eventRegDAO.isRegistered(eventId, userId)) {
            response.sendRedirect(request.getContextPath() + "/student/events.jsp?error=Already registered.");
            return;
        }

        if (eventRegDAO.registerForEvent(eventId, userId)) {
            response.sendRedirect(request.getContextPath() + "/student/events.jsp?success=Registered successfully!");
        } else {
            response.sendRedirect(request.getContextPath() + "/student/events.jsp?error=Failed to register.");
        }
    }

    // ============================================================
    // UNREGISTER STUDENT
    // ============================================================
    private void unregisterFromEvent(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession();
        Integer userId = (Integer) session.getAttribute("userId");

        if (userId == null) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        int eventId = Integer.parseInt(request.getParameter("eventId"));

        if (eventRegDAO.unregisterFromEvent(eventId, userId)) {
            response.sendRedirect(request.getContextPath() + "/student/events.jsp?success=Unregistered successfully!");
        } else {
            response.sendRedirect(request.getContextPath() + "/student/events.jsp?error=Failed to unregister.");
        }
    }

    // ============================================================
    // ARCHIVE EVENT
    // ============================================================
    private void archiveEvent(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        int eventId = Integer.parseInt(request.getParameter("eventId"));

        if (eventDAO.archiveEvent(eventId)) {
            response.sendRedirect(request.getContextPath() + "/admin/manage-events.jsp?success=Event archived successfully");
        } else {
            response.sendRedirect(request.getContextPath() + "/admin/manage-events.jsp?error=Failed to archive event");
        }
    }

    // ============================================================
    // UNARCHIVE EVENT
    // ============================================================
    private void unarchiveEvent(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        int eventId = Integer.parseInt(request.getParameter("eventId"));

        if (eventDAO.unarchiveEvent(eventId)) {
            response.sendRedirect(request.getContextPath() + "/admin/manage-events.jsp?success=Event unarchived successfully");
        } else {
            response.sendRedirect(request.getContextPath() + "/admin/manage-events.jsp?error=Failed to unarchive event");
        }
    }
}