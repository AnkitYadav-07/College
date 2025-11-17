<%@ page contentType="text/html" pageEncoding="UTF-8"%>
<%@ page import="com.college.portal.dao.*, com.college.portal.model.*, java.util.*" %>
<%
    if (session.getAttribute("user") == null || !"faculty".equals(session.getAttribute("role"))) {
        response.sendRedirect("../login.jsp");
        return;
    }
    String fullName = (String) session.getAttribute("fullName");

    EventDAO eventDAO = new EventDAO();
    NewsDAO newsDAO = new NewsDAO();

    List<Event> events = eventDAO.getAllEvents();
    List<News> newsList = newsDAO.getAllNews();
%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Faculty Dashboard</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/faculty.css">
</head>
<body>
    <jsp:include page="header.jsp" />

    <div class="dashboard-container">
        <h1>Welcome, <%= fullName %>!</h1>

        <div class="dashboard-grid">
            <div class="dashboard-card">
                <h3>Total Events</h3>
                <p class="count"><%= events.size() %></p>
                <a href="manage-events.jsp" class="btn">Manage Events</a>
            </div>

            <div class="dashboard-card">
                <h3>Total News</h3>
                <p class="count"><%= newsList.size() %></p>
                <a href="manage-news.jsp" class="btn">Manage News</a>
            </div>
        </div>

        <div class="quick-actions">
            <h2>Quick Actions</h2>
            <div class="action-buttons">
                <a href="create-event.jsp" class="btn btn-primary">Create New Event</a>
                <a href="create-news.jsp" class="btn btn-primary">Create News</a>
            </div>
        </div>
    </div>
</body>
</html>
