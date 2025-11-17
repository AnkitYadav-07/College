<%@ page contentType="text/html" pageEncoding="UTF-8"%>
<%@ page import="com.college.portal.dao.*, com.college.portal.model.*, java.util.*" %>
<%
    if (session.getAttribute("user") == null || !"student".equals(session.getAttribute("role"))) {
        response.sendRedirect("../login.jsp");
        return;
    }

    NewsDAO newsDAO = new NewsDAO();
    
    // Get search/filter parameters
    String searchKeyword = request.getParameter("search");
    String filterCategory = request.getParameter("category");
    String filterPriority = request.getParameter("priority");
    String filterDepartment = request.getParameter("department");
    
    List<News> newsList;
    
    // Apply search/filter if parameters exist
    if ((searchKeyword != null && !searchKeyword.trim().isEmpty()) ||
        (filterCategory != null && !filterCategory.isEmpty()) ||
        (filterPriority != null && !filterPriority.isEmpty()) ||
        (filterDepartment != null && !filterDepartment.isEmpty())) {
        newsList = newsDAO.searchNews(searchKeyword, filterCategory, filterPriority, filterDepartment);
    } else {
        newsList = newsDAO.getAllNews();
    }
%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>News - Student</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/student.css">
</head>
<body>
    <jsp:include page="header.jsp" />

    <div class="container main-content">
        <h1>College News & Announcements</h1>

        <!-- Search and Filter Section -->
        <div class="search-filter-container" style="background: #fff; padding: 20px; border-radius: 10px; margin-bottom: 20px; box-shadow: 0 2px 10px rgba(0,0,0,0.1);">
            <form action="news.jsp" method="get">
                <div class="form-row">
                    <div class="form-group" style="flex: 2;">
                        <label for="search">Search News</label>
                        <input type="text" id="search" name="search" placeholder="Search by title or content..." value="<%= searchKeyword != null ? searchKeyword : "" %>">
                    </div>
                    
                    <div class="form-group">
                        <label for="category">Category</label>
                        <select id="category" name="category">
                            <option value="">All Categories</option>
                            <option value="Academic" <%= "Academic".equals(filterCategory) ? "selected" : "" %>>Academic</option>
                            <option value="General" <%= "General".equals(filterCategory) ? "selected" : "" %>>General</option>
                            <option value="Placement" <%= "Placement".equals(filterCategory) ? "selected" : "" %>>Placement</option>
                            <option value="Exam" <%= "Exam".equals(filterCategory) ? "selected" : "" %>>Exam</option>
                            <option value="Holiday" <%= "Holiday".equals(filterCategory) ? "selected" : "" %>>Holiday</option>
                        </select>
                    </div>
                    
                    <div class="form-group">
                        <label for="priority">Priority</label>
                        <select id="priority" name="priority">
                            <option value="">All Priorities</option>
                            <option value="high" <%= "high".equals(filterPriority) ? "selected" : "" %>>High</option>
                            <option value="medium" <%= "medium".equals(filterPriority) ? "selected" : "" %>>Medium</option>
                            <option value="low" <%= "low".equals(filterPriority) ? "selected" : "" %>>Low</option>
                        </select>
                    </div>
                    
                    <div class="form-group">
                        <label for="department">Department</label>
                        <select id="department" name="department">
                            <option value="">All Departments</option>
                            <option value="Computer Science" <%= "Computer Science".equals(filterDepartment) ? "selected" : "" %>>Computer Science</option>
                            <option value="Electronics" <%= "Electronics".equals(filterDepartment) ? "selected" : "" %>>Electronics</option>
                            <option value="Mechanical" <%= "Mechanical".equals(filterDepartment) ? "selected" : "" %>>Mechanical</option>
                            <option value="Civil" <%= "Civil".equals(filterDepartment) ? "selected" : "" %>>Civil</option>
                            <option value="All Departments" <%= "All Departments".equals(filterDepartment) ? "selected" : "" %>>All Departments</option>
                        </select>
                    </div>
                    
                    <div class="form-group" style="display: flex; align-items: flex-end; gap: 10px;">
                        <button type="submit" class="btn btn-primary">Search</button>
                        <a href="news.jsp" class="btn btn-secondary">Clear</a>
                    </div>
                </div>
            </form>
        </div>

        <div class="news-container">
            <% if (newsList == null || newsList.isEmpty()) { %>
                <p class="no-data">No news found matching your criteria.</p>
            <% } else { %>
                <% for (News news : newsList) { %>
                <div class="news-card">
                    <div class="news-header">
                        <h3><%= news.getTitle() %></h3>
                        <span class="badge badge-<%= news.getPriority() %>"><%= news.getPriority() %></span>
                    </div>
                    <div class="news-body">
                        <p><%= news.getContent() %></p>
                    </div>
                    <div class="news-footer">
                        <small>
                            <strong>Category:</strong> <%= news.getCategory() %> | 
                            <strong>Department:</strong> <%= news.getDepartment() %> | 
                            <strong>Posted by:</strong> <%= news.getCreatedByName() %> | 
                            <strong>Date:</strong> <%= news.getCreatedAt() %>
                        </small>
                    </div>
                </div>
                <% } %>
            <% } %>
        </div>
    </div>
</body>
</html>