<%@ page contentType="text/html" pageEncoding="UTF-8"%>
<%@ page import="com.college.portal.dao.*, com.college.portal.model.*, java.util.*" %>
<%
    if (session.getAttribute("user") == null || !"admin".equals(session.getAttribute("role"))) {
        response.sendRedirect("../login.jsp");
        return;
    }
    
    NewsDAO newsDAO = new NewsDAO();
    List<News> archivedNews = newsDAO.getArchivedNews();
%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Archived News - Admin Portal</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/admin.css">
</head>
<body>
    <%@ include file="header.jsp" %>
    
    <div class="container main-content">
        <h1>Archived News & Announcements</h1>
        
        <% if (request.getParameter("success") != null) { %>
            <div class="alert alert-success"><%= request.getParameter("success") %></div>
        <% } %>
        
        <% if (request.getParameter("error") != null) { %>
            <div class="alert alert-error"><%= request.getParameter("error") %></div>
        <% } %>
        
        <div class="archive-header">
            <p class="stats">Total Archived News: <strong><%= archivedNews.size() %></strong></p>
            <a href="manage-news.jsp" class="btn btn-secondary">Back to Active News</a>
        </div>
        
        <% if (archivedNews.isEmpty()) { %>
            <p class="no-data">No archived news found.</p>
        <% } else { %>
            <table class="data-table">
                <thead>
                    <tr>
                        <th>News ID</th>
                        <th>Title</th>
                        <th>Category</th>
                        <th>Priority</th>
                        <th>Department</th>
                        <th>Created Date</th>
                        <th>Actions</th>
                    </tr>
                </thead>
                <tbody>
                    <% for (News news : archivedNews) { %>
                        <tr>
                            <td><%= news.getNewsId() %></td>
                            <td><%= news.getTitle() %></td>
                            <td><span class="badge"><%= news.getCategory() %></span></td>
                            <td><span class="badge priority-<%= news.getPriority().toLowerCase() %>"><%= news.getPriority() %></span></td>
                            <td><%= news.getDepartment() %></td>
                            <td><%= news.getCreatedAt() %></td>
                            <td>
                                <form action="${pageContext.request.contextPath}/NewsServlet" method="post" style="display:inline;">
                                    <input type="hidden" name="action" value="unarchive">
                                    <input type="hidden" name="newsId" value="<%= news.getNewsId() %>">
                                    <button type="submit" class="btn btn-small btn-primary">Restore</button>
                                </form>
                            </td>
                        </tr>
                    <% } %>
                </tbody>
            </table>
        <% } %>
    </div>
    
    <%@ include file="footer.jsp" %>
</body>
</html>