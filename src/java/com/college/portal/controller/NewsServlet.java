package com.college.portal.controller;

import com.college.portal.dao.NewsDAO;
import com.college.portal.model.News;
import com.college.portal.service.NewsNotificationService;
import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet("/NewsServlet")
public class NewsServlet extends HttpServlet {

    private NewsDAO newsDAO = new NewsDAO();
    private NewsNotificationService newsNotificationService = new NewsNotificationService();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getParameter("action");

        if ("create".equals(action)) {
            createNews(request, response);
        } else if ("update".equals(action)) {
            updateNews(request, response);
        } else if ("delete".equals(action)) {
            deleteNews(request, response);
        } else if ("archive".equals(action)) {
            archiveNews(request, response);
        } else if ("unarchive".equals(action)) {
            unarchiveNews(request, response);
        }
    }

    // ============================= CREATE NEWS ==============================
    private void createNews(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession();
        Integer userId = (Integer) session.getAttribute("userId");

        if (userId == null) {
            response.sendRedirect("../login.jsp");
            return;
        }

        String title = request.getParameter("title");
        String content = request.getParameter("content");
        String category = request.getParameter("category");
        String department = request.getParameter("department");
        String priority = request.getParameter("priority");

        News news = new News();
        news.setTitle(title);
        news.setContent(content);
        news.setCategory(category);
        news.setDepartment(department);
        news.setPriority(priority);
        news.setCreatedBy(userId);

        if (newsDAO.createNews(news)) {
            // Send notification emails to relevant users
            try {
                newsNotificationService.notifyNewsPublished(news);
            } catch (Exception e) {
                System.err.println("Error sending news notifications: " + e.getMessage());
            }

            response.sendRedirect("../faculty/manage-news.jsp?success=News published successfully!");
        } else {
            response.sendRedirect("../faculty/create-news.jsp?error=Failed to publish news");
        }
    }

    // ============================= UPDATE NEWS ==============================
    private void updateNews(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        int newsId = Integer.parseInt(request.getParameter("newsId"));
        String title = request.getParameter("title");
        String content = request.getParameter("content");
        String category = request.getParameter("category");
        String department = request.getParameter("department");
        String priority = request.getParameter("priority");

        News news = new News();
        news.setNewsId(newsId);
        news.setTitle(title);
        news.setContent(content);
        news.setCategory(category);
        news.setDepartment(department);
        news.setPriority(priority);

        if (newsDAO.updateNews(news)) {
            response.sendRedirect("faculty/manage-news.jsp?success=News updated successfully");
        } else {
            response.sendRedirect("faculty/manage-news.jsp?error=Failed to update news");
        }
    }

    // ============================= DELETE NEWS ==============================
    private void deleteNews(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        int newsId = Integer.parseInt(request.getParameter("newsId"));

        if (newsDAO.deleteNews(newsId)) {
            response.sendRedirect("faculty/manage-news.jsp?success=News deleted successfully");
        } else {
            response.sendRedirect("faculty/manage-news.jsp?error=Failed to delete news");
        }
    }

    // ============================= ARCHIVE NEWS ==============================
    private void archiveNews(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession();

        // Only admins and faculty can archive
        String role = (String) session.getAttribute("role");
        if (!"admin".equals(role) && !"faculty".equals(role)) {
            response.sendRedirect("../login.jsp");
            return;
        }

        int newsId = Integer.parseInt(request.getParameter("newsId"));

        if (newsDAO.archiveNews(newsId)) {
            response.sendRedirect("../admin/manage-news.jsp?success=News archived successfully.");
        } else {
            response.sendRedirect("../admin/manage-news.jsp?error=Failed to archive news.");
        }
    }

    // ============================= UNARCHIVE NEWS ==============================
    private void unarchiveNews(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession();

        // Only admins and faculty can unarchive
        String role = (String) session.getAttribute("role");
        if (!"admin".equals(role) && !"faculty".equals(role)) {
            response.sendRedirect("../login.jsp");
            return;
        }

        int newsId = Integer.parseInt(request.getParameter("newsId"));

        if (newsDAO.unarchiveNews(newsId)) {
            response.sendRedirect("../admin/archived-news.jsp?success=News unarchived successfully.");
        } else {
            response.sendRedirect("../admin/archived-news.jsp?error=Failed to unarchive news.");
        }
    }
}