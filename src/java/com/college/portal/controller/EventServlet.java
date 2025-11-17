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

        HttpSession session = request.getSession();
        String action = request.getParameter("action");

        if ("create".equals(action)) {
            createEvent(request, response);
        } else if ("update".equals(action)) {
            updateEvent(request, response);
        } else if ("delete".equals(action)) {
            deleteEvent(request, response);
        } else if ("register".equals(action)) {
            registerForEvent(request, response);
        } else if ("unregister".equals(action)) {
            unregisterFromEvent(request, response);
        } else if ("archive".equals(action)) {
            archiveEvent(request, response);
        } else if ("unarchive".equals(action)) {
            unarchiveEvent(request, response);
        }
    }

    // ============================= CREATE EVENT ==============================
    private void createEvent(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession();
        Integer userId = (Integer) session.getAttribute("userId");

        if (userId == null) {
            response.sendRedirect("../login.jsp");
            return;
        }

        String title = request.getParameter("title");
        String description = request.getParameter("description");
        String eventDate = request.getParameter("eventDate");
        String eventTime = request.getParameter("eventTime");
        String venue = request.getParameter("venue");
        String category = request.getParameter("category");
        String department = request.getParameter("department");
        int maxParticipants = Integer.parseInt(request.getParameter("maxParticipants"));

        Event event = new Event();
        event.setTitle(title);
        event.setDescription(description);
        event.setEventDate(Date.valueOf(eventDate));
        event.setEventTime(Time.valueOf(eventTime + ":00"));
        event.setVenue(venue);
        event.setCategory(category);
        event.setDepartment(department);
        event.setMaxParticipants(maxParticipants);
        event.setCreatedBy(userId);
        event.setOrganizerId(userId);

        if (eventDAO.createEvent(event)) {
            // Send notification emails to relevant students
            try {
                notificationService.notifyEventCreated(event);
            } catch (Exception e) {
                System.err.println("Error sending notifications: " + e.getMessage());
            }

            response.sendRedirect(request.getContextPath() + "/faculty/manage-events.jsp?..."); 
        } else {
            response.sendRedirect("../faculty/create-event.jsp?error=Failed to create event");
        }
    }

    // ============================= UPDATE EVENT ==============================
    private void updateEvent(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int eventId = Integer.parseInt(request.getParameter("eventId"));
        String title = request.getParameter("title");
        String description = request.getParameter("description");
        String eventDate = request.getParameter("eventDate");
        String eventTime = request.getParameter("eventTime");
        String venue = request.getParameter("venue");
        String category = request.getParameter("category");
        String department = request.getParameter("department");
        int maxParticipants = Integer.parseInt(request.getParameter("maxParticipants"));
        String status = request.getParameter("status");

        Event event = new Event();
        event.setEventId(eventId);
        event.setTitle(title);
        event.setDescription(description);
        event.setEventDate(Date.valueOf(eventDate));
        event.setEventTime(Time.valueOf(eventTime + ":00"));
        event.setVenue(venue);
        event.setCategory(category);
        event.setDepartment(department);
        event.setMaxParticipants(maxParticipants);
        event.setStatus(status);

        if (eventDAO.updateEvent(event)) {
            response.sendRedirect(request.getContextPath() + "/faculty/manage-events.jsp?success=Event created successfully and notifications sent!");
        } else {
            response.sendRedirect("faculty/manage-events.jsp?error=Failed to update event");
        }
    }

    // ============================= DELETE EVENT ==============================
    private void deleteEvent(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int eventId = Integer.parseInt(request.getParameter("eventId"));

        if (eventDAO.deleteEvent(eventId)) {
            response.sendRedirect("faculty/manage-events.jsp?success=Event deleted successfully");
        } else {
            response.sendRedirect("faculty/manage-events.jsp?error=Failed to delete event");
        }
    }

    // ============================= REGISTER EVENT ==============================
    private void registerForEvent(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        Integer userId = (Integer) session.getAttribute("userId");

        if (userId == null) {
            response.sendRedirect("../login.jsp");
            return;
        }

        int eventId = Integer.parseInt(request.getParameter("eventId"));

        // Check if already registered
        if (eventRegDAO.isRegistered(eventId, userId)) {
            response.sendRedirect("../student/events.jsp?error=You are already registered for this event.");
            return;
        }

        // Try to register
        if (eventRegDAO.registerForEvent(eventId, userId)) {
            response.sendRedirect("../student/events.jsp?success=Successfully registered for event!");
        } else {
            response.sendRedirect(request.getContextPath() + "/student/events.jsp?error=Registration failed. Please try again.");
        }
    }

    // ============================= UNREGISTER EVENT ==============================
    private void unregisterFromEvent(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        Integer userId = (Integer) session.getAttribute("userId");

        if (userId == null) {
            response.sendRedirect("../login.jsp");
            return;
        }

        int eventId = Integer.parseInt(request.getParameter("eventId"));

        if (eventRegDAO.unregisterFromEvent(eventId, userId)) {
            response.sendRedirect("../student/events.jsp?success=Successfully unregistered from event!");
        } else {
            response.sendRedirect("../student/events.jsp?error=Unregistration failed. Please try again.");
        }
    }

    // ============================= ARCHIVE EVENT ==============================
    private void archiveEvent(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession();

        // Only admins or faculty can archive
        String role = (String) session.getAttribute("role");
        if (!"admin".equals(role) && !"faculty".equals(role)) {
            response.sendRedirect("../login.jsp");
            return;
        }

        int eventId = Integer.parseInt(request.getParameter("eventId"));

        if (eventDAO.archiveEvent(eventId)) {
            response.sendRedirect("../admin/manage-events.jsp?success=Event archived successfully.");
        } else {
            response.sendRedirect("../admin/manage-events.jsp?error=Failed to archive event.");
        }
    }

    // ============================= UNARCHIVE EVENT ==============================
    private void unarchiveEvent(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession();

        // Only admins or faculty can unarchive
        String role = (String) session.getAttribute("role");
        if (!"admin".equals(role) && !"faculty".equals(role)) {
            response.sendRedirect("../login.jsp");
            return;
        }

        int eventId = Integer.parseInt(request.getParameter("eventId"));

        if (eventDAO.unarchiveEvent(eventId)) {
            response.sendRedirect("../admin/archived-events.jsp?success=Event unarchived successfully.");
        } else {
            response.sendRedirect("../admin/archived-events.jsp?error=Failed to unarchive event.");
        }
    }
}