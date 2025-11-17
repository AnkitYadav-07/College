package com.college.portal.controller;

import com.college.portal.dao.UserDAO;
import com.college.portal.model.User;
import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet("/ProfileServlet")
public class ProfileServlet extends HttpServlet {
    
    private UserDAO userDAO = new UserDAO();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        HttpSession session = request.getSession();
        Integer userId = (Integer) session.getAttribute("userId");
        
        if (userId == null) {
            response.sendRedirect("login.jsp");
            return;
        }
        
        String action = request.getParameter("action");
        
        if ("update".equals(action)) {
            updateProfile(request, response, userId);
        } else if ("changePassword".equals(action)) {
            changePassword(request, response, userId);
        }
    }
    
    // UPDATE USER PROFILE
    private void updateProfile(HttpServletRequest request, HttpServletResponse response, int userId)
            throws ServletException, IOException {
        
        HttpSession session = request.getSession();
        String role = (String) session.getAttribute("role");
        
        String email = request.getParameter("email");
        String fullName = request.getParameter("fullName");
        String phone = request.getParameter("phone");
        String department = request.getParameter("department");
        
        // Validation
        if (email == null || email.trim().isEmpty() || !email.contains("@")) {
            redirectWithMessage(request, response, role, "error", "Valid email is required.");
            return;
        }
        
        if (fullName == null || fullName.trim().isEmpty()) {
            redirectWithMessage(request, response, role, "error", "Full name is required.");
            return;
        }
        
        if (phone == null || phone.trim().isEmpty() || phone.length() < 10) {
            redirectWithMessage(request, response, role, "error", "Valid phone number is required.");
            return;
        }
        
        // Create user object with updated info
        User user = userDAO.getUserById(userId);
        if (user == null) {
            redirectWithMessage(request, response, role, "error", "User not found.");
            return;
        }
        
        user.setEmail(email.trim());
        user.setFullName(fullName.trim());
        user.setPhone(phone.trim());
        user.setDepartment(department);
        
        if (userDAO.updateUser(user)) {
            // Update session attributes
            session.setAttribute("user", user);
            session.setAttribute("fullName", user.getFullName());
            session.setAttribute("department", user.getDepartment());
            
            redirectWithMessage(request, response, role, "success", "Profile updated successfully!");
        } else {
            redirectWithMessage(request, response, role, "error", "Failed to update profile.");
        }
    }
    
    // CHANGE PASSWORD
    private void changePassword(HttpServletRequest request, HttpServletResponse response, int userId)
            throws ServletException, IOException {
        
        HttpSession session = request.getSession();
        String role = (String) session.getAttribute("role");
        
        String currentPassword = request.getParameter("currentPassword");
        String newPassword = request.getParameter("newPassword");
        String confirmPassword = request.getParameter("confirmPassword");
        
        // Validation
        if (currentPassword == null || currentPassword.trim().isEmpty()) {
            redirectWithMessage(request, response, role, "error", "Current password is required.");
            return;
        }
        
        if (newPassword == null || newPassword.trim().isEmpty() || newPassword.length() < 6) {
            redirectWithMessage(request, response, role, "error", "New password must be at least 6 characters.");
            return;
        }
        
        if (!newPassword.equals(confirmPassword)) {
            redirectWithMessage(request, response, role, "error", "New passwords do not match.");
            return;
        }
        
        // Verify current password
        User user = userDAO.getUserById(userId);
        if (user == null) {
            redirectWithMessage(request, response, role, "error", "User not found.");
            return;
        }
        
        if (userDAO.changePassword(userId, currentPassword, newPassword)) {
            redirectWithMessage(request, response, role, "success", "Password changed successfully!");
        } else {
            redirectWithMessage(request, response, role, "error", "Current password is incorrect or update failed.");
        }
    }
    
    // Helper method to redirect with messages
    private void redirectWithMessage(HttpServletRequest request, HttpServletResponse response, 
                                      String role, String type, String message) throws IOException {
        String redirectPath = "";
        
        if ("student".equals(role)) {
            redirectPath = "student/profile.jsp?" + type + "=" + message;
        } else if ("faculty".equals(role)) {
            redirectPath = "faculty/profile.jsp?" + type + "=" + message;
        } else if ("admin".equals(role)) {
            redirectPath = "admin/profile.jsp?" + type + "=" + message;
        } else {
            redirectPath = "login.jsp";
        }
        
        response.sendRedirect(redirectPath);
    }
}