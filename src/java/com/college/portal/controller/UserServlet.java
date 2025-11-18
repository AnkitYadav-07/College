package com.college.portal.controller;

import com.college.portal.dao.UserDAO;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/UserServlet")
public class UserServlet extends HttpServlet {

    private UserDAO userDAO = new UserDAO();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getParameter("action");

        if ("delete".equals(action)) {
            int userId = Integer.parseInt(request.getParameter("userId"));

            boolean deleted = userDAO.deleteUser(userId);

            if (deleted) {
                response.sendRedirect(request.getContextPath() + "/admin/manage-users.jsp");
            } else {
                response.sendRedirect(request.getContextPath() + "/error.jsp");
            }
        }
    }
}