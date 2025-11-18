package com.college.portal.controller;

import com.college.portal.dao.NewsDAO;
import com.college.portal.model.News;
import com.college.portal.service.NewsNotificationService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

@WebServlet("/NewsServlet")
public class NewsServlet extends HttpServlet {

    private NewsDAO newsDAO = new NewsDAO();
    private NewsNotificationService newsNotificationService = new NewsNotificationService();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("role") == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        String role = session.getAttribute("role").toString();
        String action = request.getParameter("action");

        switch (action) {
            case "create": create(request, response, role); break;
            case "update": update(request, response, role); break;
            case "delete": delete(request, response, role); break;
            case "archive": archive(request, response, role); break;
            case "unarchive": unarchive(request, response, role); break;
        }
    }

    // ========================= CREATE =========================
    private void create(HttpServletRequest request, HttpServletResponse response, String role)
            throws IOException {

        HttpSession session = request.getSession();
        int userId = (int) session.getAttribute("userId");

        News news = new News();
        news.setTitle(request.getParameter("title"));
        news.setContent(request.getParameter("content"));
        news.setCategory(request.getParameter("category"));
        news.setDepartment(request.getParameter("department"));
        news.setPriority(request.getParameter("priority"));
        news.setCreatedBy(userId);

        if (newsDAO.createNews(news)) {
            redirectSuccess(response, role, "News created successfully!");
        } else {
            redirectError(response, role, "Failed to create news.");
        }
    }

    // ========================= UPDATE =========================
    private void update(HttpServletRequest request, HttpServletResponse response, String role)
            throws IOException {

        News news = new News();
        news.setNewsId(Integer.parseInt(request.getParameter("newsId")));
        news.setTitle(request.getParameter("title"));
        news.setContent(request.getParameter("content"));
        news.setCategory(request.getParameter("category"));
        news.setDepartment(request.getParameter("department"));
        news.setPriority(request.getParameter("priority"));

        if (newsDAO.updateNews(news)) {
            redirectSuccess(response, role, "News updated successfully!");
        } else {
            redirectError(response, role, "Failed to update news.");
        }
    }

    // ========================= DELETE =========================
    private void delete(HttpServletRequest request, HttpServletResponse response, String role)
            throws IOException {

        int newsId = Integer.parseInt(request.getParameter("newsId"));

        if (newsDAO.deleteNews(newsId)) {
            redirectSuccess(response, role, "News deleted successfully!");
        } else {
            redirectError(response, role, "Failed to delete news.");
        }
    }

    // ========================= ARCHIVE =========================
    private void archive(HttpServletRequest request, HttpServletResponse response, String role)
            throws IOException {

        int newsId = Integer.parseInt(request.getParameter("newsId"));

        if (newsDAO.archiveNews(newsId)) {
            redirectSuccess(response, role, "News archived successfully!");
        } else {
            redirectError(response, role, "Failed to archive news.");
        }
    }

    // ========================= UNARCHIVE =========================
    private void unarchive(HttpServletRequest request, HttpServletResponse response, String role)
            throws IOException {

        int newsId = Integer.parseInt(request.getParameter("newsId"));

        if (newsDAO.unarchiveNews(newsId)) {
            redirectSuccess(response, role, "News unarchived successfully!");
        } else {
            redirectError(response, role, "Failed to unarchive news.");
        }
    }

    // ========================= REDIRECTION HELPERS =========================

    private void redirectSuccess(HttpServletResponse response, String role, String msg) throws IOException {
        if (role.equals("admin")) {
            response.sendRedirect("admin/manage-news.jsp?success=" + msg);
        } else {
            response.sendRedirect("faculty/manage-news.jsp?success=" + msg);
        }
    }

    private void redirectError(HttpServletResponse response, String role, String msg) throws IOException {
        if (role.equals("admin")) {
            response.sendRedirect("admin/manage-news.jsp?error=" + msg);
        } else {
            response.sendRedirect("faculty/manage-news.jsp?error=" + msg);
        }
    }
}