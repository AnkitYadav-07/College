<%@ page contentType="text/html" pageEncoding="UTF-8"%>
<%@ page import="com.college.portal.dao.*, com.college.portal.model.*" %>
<%
    if (session.getAttribute("user") == null || !"faculty".equals(session.getAttribute("role"))) {
        response.sendRedirect("../login.jsp");
        return;
    }

    int newsId = 0;
    News news = null;
    
    if (request.getParameter("newsId") != null) {
        try {
            newsId = Integer.parseInt(request.getParameter("newsId"));
            NewsDAO newsDAO = new NewsDAO();
            news = newsDAO.getNewsById(newsId);
        } catch (NumberFormatException e) {
            response.sendRedirect("manage-news.jsp?error=Invalid news ID");
            return;
        }
    }
    
    if (news == null) {
        response.sendRedirect("manage-news.jsp?error=News not found");
        return;
    }
%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Edit News</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/faculty.css">
</head>
<body>
    <jsp:include page="header.jsp" />

    <div class="container main-content">
        <h1>Edit News/Announcement</h1>

        <% if (request.getParameter("error") != null) { %>
            <div class="alert alert-error"><%= request.getParameter("error") %></div>
        <% } %>

        <form action="${pageContext.request.contextPath}/NewsServlet" method="post" class="form-container">
            <input type="hidden" name="action" value="update">
            <input type="hidden" name="newsId" value="<%= news.getNewsId() %>">

            <div class="form-group">
                <label for="title">News Title *</label>
                <input type="text" id="title" name="title" value="<%= news.getTitle() %>" required>
            </div>

            <div class="form-group">
                <label for="content">Content *</label>
                <textarea id="content" name="content" rows="8" required><%= news.getContent() %></textarea>
            </div>

            <div class="form-row">
                <div class="form-group">
                    <label for="category">Category *</label>
                    <select id="category" name="category" required>
                        <option value="">Select Category</option>
                        <option value="Academic" <%= "Academic".equals(news.getCategory()) ? "selected" : "" %>>Academic</option>
                        <option value="General" <%= "General".equals(news.getCategory()) ? "selected" : "" %>>General</option>
                        <option value="Placement" <%= "Placement".equals(news.getCategory()) ? "selected" : "" %>>Placement</option>
                        <option value="Exam" <%= "Exam".equals(news.getCategory()) ? "selected" : "" %>>Exam</option>
                        <option value="Holiday" <%= "Holiday".equals(news.getCategory()) ? "selected" : "" %>>Holiday</option>
                    </select>
                </div>

                <div class="form-group">
                    <label for="department">Department *</label>
                    <select id="department" name="department" required>
                        <option value="">Select Department</option>
                        <option value="Computer Science" <%= "Computer Science".equals(news.getDepartment()) ? "selected" : "" %>>Computer Science</option>
                        <option value="Electronics" <%= "Electronics".equals(news.getDepartment()) ? "selected" : "" %>>Electronics</option>
                        <option value="Mechanical" <%= "Mechanical".equals(news.getDepartment()) ? "selected" : "" %>>Mechanical</option>
                        <option value="Civil" <%= "Civil".equals(news.getDepartment()) ? "selected" : "" %>>Civil</option>
                        <option value="All Departments" <%= "All Departments".equals(news.getDepartment()) ? "selected" : "" %>>All Departments</option>
                    </select>
                </div>
            </div>

            <div class="form-group">
                <label for="priority">Priority *</label>
                <select id="priority" name="priority" required>
                    <option value="">Select Priority</option>
                    <option value="low" <%= "low".equals(news.getPriority()) ? "selected" : "" %>>Low</option>
                    <option value="medium" <%= "medium".equals(news.getPriority()) ? "selected" : "" %>>Medium</option>
                    <option value="high" <%= "high".equals(news.getPriority()) ? "selected" : "" %>>High</option>
                </select>
            </div>

            <div class="form-actions">
                <button type="submit" class="btn btn-primary">Update News</button>
                <a href="manage-news.jsp" class="btn btn-secondary">Cancel</a>
            </div>
        </form>
    </div>
</body>
</html>