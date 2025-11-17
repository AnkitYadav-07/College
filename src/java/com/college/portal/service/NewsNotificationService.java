// Create this file: src/java/com/college/portal/service/NewsNotificationService.java

package com.college.portal.service;

import com.college.portal.dao.UserDAO;
import com.college.portal.model.News;
import com.college.portal.model.User;
import com.college.portal.util.NotificationUtil;
import java.util.ArrayList;
import java.util.List;

public class NewsNotificationService {
    
    private UserDAO userDAO = new UserDAO();
    
    /**
     * Send news publication notification
     */
    public void notifyNewsPublished(News news) {
        List<String> recipientEmails = getRecipientsForNews(news);
        
        String subject = "New Announcement: " + news.getTitle();
        String htmlBody = buildNewsNotificationHtml(news);
        
        System.out.println("Sending news notification to " + recipientEmails.size() + " recipients...");
        NotificationUtil.sendBulkEmails(recipientEmails, subject, htmlBody, true);
    }
    
    /**
     * Get recipient emails based on news department
     */
    private List<String> getRecipientsForNews(News news) {
        List<String> emails = new ArrayList<>();
        String department = news.getDepartment();
        
        if ("All Departments".equals(department)) {
            // Send to all users
            List<User> allUsers = userDAO.getAllUsers();
            for (User user : allUsers) {
                if (user.getEmail() != null && !user.getEmail().isEmpty() && 
                    ("student".equals(user.getRole()) || "faculty".equals(user.getRole()))) {
                    emails.add(user.getEmail());
                }
            }
        } else {
            // Send to users in specific department
            List<User> allUsers = userDAO.getAllUsers();
            for (User user : allUsers) {
                if (department.equals(user.getDepartment()) && user.getEmail() != null && 
                    !user.getEmail().isEmpty() && 
                    ("student".equals(user.getRole()) || "faculty".equals(user.getRole()))) {
                    emails.add(user.getEmail());
                }
            }
        }
        
        return emails;
    }
    
    /**
     * Build HTML for news notification
     */
    private String buildNewsNotificationHtml(News news) {
        String priorityColor = "medium".equals(news.getPriority()) ? "#ff8800" : 
                              "high".equals(news.getPriority()) ? "#cc0000" : "#0066cc";
        
        return "<html><body style='font-family: Arial, sans-serif;'>" +
            "<div style='max-width: 600px; margin: 0 auto; padding: 20px; border: 1px solid #ddd; border-radius: 5px;'>" +
            "<h2 style='color: " + priorityColor + ";'>New Announcement</h2>" +
            "<p>Hello,</p>" +
            "<p>A new announcement has been published:</p>" +
            "<div style='background-color: #f5f5f5; padding: 15px; border-left: 4px solid " + priorityColor + "; margin: 20px 0;'>" +
            "<p><strong>Title:</strong> " + news.getTitle() + "</p>" +
            "<p><strong>Category:</strong> " + news.getCategory() + "</p>" +
            "<p><strong>Priority:</strong> <span style='color: " + priorityColor + "; font-weight: bold;'>" + 
            news.getPriority().toUpperCase() + "</span></p>" +
            "<p><strong>Content:</strong></p>" +
            "<p>" + news.getContent().replace("\n", "<br/>") + "</p>" +
            "</div>" +
            "<p style='margin-top: 20px;'>" +
            "<a href='http://yourcollegeportal.com/student/news.jsp' " +
            "style='background-color: " + priorityColor + "; color: white; padding: 10px 20px; text-decoration: none; border-radius: 3px;'>" +
            "View on Portal" +
            "</a>" +
            "</p>" +
            "<p style='color: #666; font-size: 12px; margin-top: 30px;'>" +
            "This is an automated notification from College Event Portal." +
            "</p>" +
            "</div>" +
            "</body></html>";
    }
}