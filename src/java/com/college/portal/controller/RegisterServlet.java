package com.college.portal.controller;

import com.college.portal.dao.UserDAO;
import com.college.portal.model.User;
import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/RegisterServlet")
public class RegisterServlet extends HttpServlet {

    private UserDAO userDAO = new UserDAO();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String username    = request.getParameter("username");
        String password    = request.getParameter("password");
        String email       = request.getParameter("email");
        String fullName    = request.getParameter("fullName");
        String phone       = request.getParameter("phone");
        String role        = request.getParameter("role");
        String department  = request.getParameter("department");

        StringBuilder errors = new StringBuilder();

        // BASIC VALIDATION
        if (username == null || username.trim().length() < 3)
            errors.append("Username must be at least 3 characters. ");

        if (password == null || password.trim().length() < 6)
            errors.append("Password must be at least 6 characters. ");

        if (email == null || !email.contains("@"))
            errors.append("Valid email is required. ");

        if (fullName == null || fullName.trim().isEmpty())
            errors.append("Full name is required. ");

        if (phone == null || phone.trim().length() < 10)
            errors.append("Valid phone number is required. ");

        if (role == null || role.equals("Select Role"))
            errors.append("Role must be selected. ");

        if (department == null || department.equals("Select Department"))
            errors.append("Department must be selected. ");

        // CHECK UNIQUE USERNAME/EMAIL
        if (userDAO.isUsernameExists(username.trim()))
            errors.append("Username already exists. ");

        if (userDAO.isEmailExists(email.trim()))
            errors.append("Email already registered. ");

        // IF ERROR → RETURN TO REGISTER PAGE
        if (errors.length() > 0) {
            request.setAttribute("error", errors.toString());
            request.getRequestDispatcher("register.jsp").forward(request, response);
            return;
        }

        // PREPARE USER OBJECT
        User user = new User();
        user.setUsername(username.trim());
        user.setPassword(password);
        user.setEmail(email.trim());
        user.setFullName(fullName.trim());
        user.setPhone(phone.trim());
        user.setRole(role.toLowerCase());
        user.setDepartment(department);

        // REGISTER USER
        if (userDAO.registerUser(user)) {
            request.setAttribute("success", "Registration successful! Please log in.");
            request.getRequestDispatcher("login.jsp").forward(request, response);
        } else {
            request.setAttribute("error", "Registration failed. Try again.");
            request.getRequestDispatcher("register.jsp").forward(request, response);
        }
    }
}