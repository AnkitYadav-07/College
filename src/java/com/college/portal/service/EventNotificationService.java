package com.college.portal.service;

import com.college.portal.dao.UserDAO;
import com.college.portal.dao.UserDAO;
import com.college.portal.model.Event;
import com.college.portal.model.User;
import com.college.portal.util.NotificationUtil;
import java.util.ArrayList;
import java.util.List;

public class EventNotificationService {
    
    private UserDAO userDAO = new UserDAO();
    
    /**
     * Send event creation notification to all relevant students
     */
    public void notifyEventCreated(Event event) {
        List<String> recipientEmails = getRecipientsForEvent(event);
        
        String subject = "New Event: " + event.getTitle();
        String htmlBody = buildEventNotificationHtml(event);
        
        System.out.println("Sending event notification to " + recipientEmails.size() + " recipients...");
        NotificationUtil.sendBulkEmails(recipientEmails, subject, htmlBody, true);
    }
    
    /**
     * Send event update notification
     */
    public void notifyEventUpdated(Event event) {
        List<String> registeredStudents = getRegisteredStudentEmails(event.getEventId());
        
        String subject = "Event Updated: " + event.getTitle();
        String htmlBody = buildEventUpdateHtml(event);
        
        System.out.println("Sending event update to " + registeredStudents.size() + " registered students...");
        NotificationUtil.sendBulkEmails(registeredStudents, subject, htmlBody, true);
    }
    
    /**
     * Send event cancellation notification
     */
    public void notifyEventCancelled(Event event) {
        List<String> registeredStudents = getRegisteredStudentEmails(event.getEventId());
        
        String subject = "Event Cancelled: " + event.getTitle();
        String htmlBody = "<html><body>" +
            "<h3 style='color: #cc0000;'>Event Cancelled</h3>" +
            "<p><strong>" + event.getTitle() + "</strong> scheduled for " + event.getEventDate() + 
            " has been cancelled.</p>" +
            "<p>You have been automatically unregistered from this event.</p>" +
            "<p>For more information, contact the organizer.</p>" +
            "</body></html>";
        
        System.out.println("Sending cancellation notice to " + registeredStudents.size() + " students...");
        NotificationUtil.sendBulkEmails(registeredStudents, subject, htmlBody, true);
    }
    
    /**
     * Send event reminder (run this before event date)
     */
    public void sendEventReminder(Event event) {
        List<String> registeredStudents = getRegisteredStudentEmails(event.getEventId());
        
        String subject = "Reminder: " + event.getTitle() + " is coming up!";
        String htmlBody = "<html><body>" +
            "<h3>Event Reminder</h3>" +
            "<p><strong>" + event.getTitle() + "</strong></p>" +
            "<p><strong>Date:</strong> " + event.getEventDate() + "</p>" +
            "<p><strong>Time:</strong> " + event.getEventTime() + "</p>" +
            "<p><strong>Venue:</strong> " + event.getVenue() + "</p>" +
            "<p><strong>Category:</strong> " + event.getCategory() + "</p>" +
            "<p>We look forward to seeing you there!</p>" +
            "</body></html>";
        
        System.out.println("Sending reminder to " + registeredStudents.size() + " students...");
        NotificationUtil.sendBulkEmails(registeredStudents, subject, htmlBody, true);
    }
    
    /**
     * Get recipient emails based on event department
     */
    private List<String> getRecipientsForEvent(Event event) {
        List<String> emails = new ArrayList<>();
        String department = event.getDepartment();
        
        // Get all students from the event's department
        List<User> students = new ArrayList<>();
        
        if ("All Departments".equals(department)) {
            // Send to all students
            List<User> allUsers = userDAO.getAllUsers();
            for (User user : allUsers) {
                if ("student".equals(user.getRole())) {
                    students.add(user);
                }
            }
        } else {
            // Send to students in specific department
            List<User> allUsers = userDAO.getAllUsers();
            for (User user : allUsers) {
                if ("student".equals(user.getRole()) && department.equals(user.getDepartment())) {
                    students.add(user);
                }
            }
        }
        
        for (User student : students) {
            if (student.getEmail() != null && !student.getEmail().isEmpty()) {
                emails.add(student.getEmail());
            }
        }
        
        return emails;
    }
    
    /**
     * Get emails of students registered for an event
     */
    private List<String> getRegisteredStudentEmails(int eventId) {
        // TODO: Query event_registrations table to get registered student emails
        // For now, returning empty list
        List<String> emails = new ArrayList<>();
        
        /*
        String query = "SELECT u.email FROM event_registrations er " +
                      "JOIN users u ON er.user_id = u.userid " +
                      "WHERE er.event_id = ? AND er.status = 'registered'";
        */
        
        return emails;
    }
    
    /**
     * Build HTML for event creation notification
     */
    private String buildEventNotificationHtml(Event event) {
        return "<html><body style='font-family: Arial, sans-serif;'>" +
            "<div style='max-width: 600px; margin: 0 auto; padding: 20px; border: 1px solid #ddd; border-radius: 5px;'>" +
            "<h2 style='color: #0066cc;'>New Event Announcement</h2>" +
            "<p>Hello,</p>" +
            "<p>We are excited to announce a new event!</p>" +
            "<div style='background-color: #f5f5f5; padding: 15px; border-left: 4px solid #0066cc; margin: 20px 0;'>" +
            "<p><strong>Event Title:</strong> " + event.getTitle() + "</p>" +
            "<p><strong>Date:</strong> " + event.getEventDate() + "</p>" +
            "<p><strong>Time:</strong> " + event.getEventTime() + "</p>" +
            "<p><strong>Venue:</strong> " + event.getVenue() + "</p>" +
            "<p><strong>Category:</strong> " + event.getCategory() + "</p>" +
            "<p><strong>Department:</strong> " + event.getDepartment() + "</p>" +
            "<p><strong>Capacity:</strong> " + event.getMaxParticipants() + " participants</p>" +
            "<p><strong>Description:</strong></p>" +
            "<p>" + (event.getDescription() != null ? event.getDescription() : "N/A") + "</p>" +
            "</div>" +
            "<p style='margin-top: 20px;'>" +
            "<a href='http://yourcollegeportal.com/student/events.jsp' " +
            "style='background-color: #0066cc; color: white; padding: 10px 20px; text-decoration: none; border-radius: 3px;'>" +
            "Register for Event" +
            "</a>" +
            "</p>" +
            "<p style='color: #666; font-size: 12px; margin-top: 30px;'>" +
            "This is an automated notification from College Event Portal. Please do not reply to this email." +
            "</p>" +
            "</div>" +
            "</body></html>";
    }
    
    /**
     * Build HTML for event update notification
     */
    private String buildEventUpdateHtml(Event event) {
        return "<html><body style='font-family: Arial, sans-serif;'>" +
            "<div style='max-width: 600px; margin: 0 auto; padding: 20px; border: 1px solid #ddd; border-radius: 5px;'>" +
            "<h2 style='color: #ff8800;'>Event Update</h2>" +
            "<p>Hello,</p>" +
            "<p>An event you are registered for has been updated:</p>" +
            "<div style='background-color: #f5f5f5; padding: 15px; border-left: 4px solid #ff8800; margin: 20px 0;'>" +
            "<p><strong>Event Title:</strong> " + event.getTitle() + "</p>" +
            "<p><strong>Updated Date:</strong> " + event.getEventDate() + "</p>" +
            "<p><strong>Updated Time:</strong> " + event.getEventTime() + "</p>" +
            "<p><strong>Updated Venue:</strong> " + event.getVenue() + "</p>" +
            "<p>Please check the portal for complete details.</p>" +
            "</div>" +
            "<p style='color: #666; font-size: 12px; margin-top: 30px;'>" +
            "This is an automated notification from College Event Portal." +
            "</p>" +
            "</div>" +
            "</body></html>";
    }
}