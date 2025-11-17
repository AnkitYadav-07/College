<%@ page contentType="text/html" pageEncoding="UTF-8"%>
<%@ page import="com.college.portal.dao.*, com.college.portal.model.*, java.util.*" %>
<%
    if (session.getAttribute("user") == null || !"faculty".equals(session.getAttribute("role"))) {
        response.sendRedirect("../login.jsp");
        return;
    }

    NewsDAO newsDAO = new NewsDAO();
    List<News> newsList = newsDAO.getAllNews();
%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Manage News</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/faculty.css">
</head>
<body>
    <jsp:include page="header.jsp" />

    <div class="container main-content">
        <h1>Manage News & Announcements</h1>

        <% if (request.getParameter("success") != null) { %>
            <div class="alert alert-success"><%= request.getParameter("success") %></div>
        <% } %>

        <% if (request.getParameter("error") != null) { %>
            <div class="alert alert-error"><%= request.getParameter("error") %></div>
        <% } %>

        <div class="actions-bar">
            <a href="create-news.jsp" class="btn btn-primary">+ Create News</a>
        </div>

        <table class="data-table">
            <thead>
                <tr>
                    <th>ID</th>
                    <th>Title</th>
                    <th>Category</th>
                    <th>Department</th>
                    <th>Priority</th>
                    <th>Created By</th>
                    <th>Date</th>
                    <th>Actions</th>
                </tr>
            </thead>
            <tbody>
                <% for (News news : newsList) { %>
                <tr>
                    <td><%= news.getNewsId() %></td>
                    <td><%= news.getTitle() %></td>
                    <td><%= news.getCategory() %></td>
                    <td><%= news.getDepartment() %></td>
                    <td><span class="badge badge-<%= news.getPriority() %>"><%= news.getPriority() %></span></td>
                    <td><%= news.getCreatedByName() %></td>
                    <td><%= news.getCreatedAt() %></td>
                    <td>
    <a href="edit-news.jsp?newsId=<%= news.getNewsId() %>" class="btn btn-small btn-primary">Edit</a>
    <form action="${pageContext.request.contextPath}/NewsServlet" method="post" style="display:inline;">
        <input type="hidden" name="action" value="delete">
        <input type="hidden" name="newsId" value="<%= news.getNewsId() %>">
        <button type="submit" class="btn btn-small btn-danger"
                onclick="return confirm('Are you sure you want to delete this news?')">
            Delete
        </button>
    </form>
</td>

                </tr>
                <% } %>
            </tbody>
        </table>
    </div>
</body>
</html>
