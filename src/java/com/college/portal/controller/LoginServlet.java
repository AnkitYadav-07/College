package com.college.portal.controller;

import com.college.portal.dao.UserDAO;
import com.college.portal.model.User;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/LoginServlet")
public class LoginServlet extends HttpServlet {

    private UserDAO userDAO = new UserDAO();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String username = request.getParameter("username");
        String password = request.getParameter("password");

        // Validate empty fields
        if (username == null || username.trim().isEmpty() ||
            password == null || password.trim().isEmpty()) {

            request.setAttribute("error", "Username and password are required.");
            request.getRequestDispatcher("/login.jsp").forward(request, response);
            return;
        }

        // Validate user
        User user = userDAO.validateUser(username, password);

        if (user != null) {

            // Create session
            HttpSession session = request.getSession(true);

            // Store full user object and common fields
            session.setAttribute("user", user);
            session.setAttribute("userId", user.getUserId());
            session.setAttribute("username", user.getUsername());
            session.setAttribute("fullName", user.getFullName());
            session.setAttribute("role", user.getRole());
            session.setAttribute("department", user.getDepartment());

            // 30 minutes session timeout
            session.setMaxInactiveInterval(30 * 60);

            // Route based on role
            String role = user.getRole();

            if ("admin".equals(role)) {
                response.sendRedirect(request.getContextPath() + "/admin/dashboard.jsp");
                return;
            }

            if ("faculty".equals(role)) {
                response.sendRedirect(request.getContextPath() + "/faculty/dashboard.jsp");
                return;
            }

            if ("student".equals(role)) {
                response.sendRedirect(request.getContextPath() + "/student/dashboard.jsp");
                return;
            }

            // If role is something unexpected
            request.setAttribute("error", "Unrecognized user role.");
            request.getRequestDispatcher("/login.jsp").forward(request, response);

        } else {
            // Invalid credentials
            request.setAttribute("error", "Invalid username or password.");
            request.getRequestDispatcher("/login.jsp").forward(request, response);
        }
    }
}