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

    <style>
        /* Make the cards clickable */
        .clickable-card {
            text-decoration: none;
            color: inherit;
            display: block;
            padding: 20px;
            border-radius: 10px;
            background: #ffffff;
            box-shadow: 0 2px 8px rgba(0,0,0,0.1);
            transition: 0.2s ease;
        }

        .clickable-card:hover {
            transform: scale(1.03);
            box-shadow: 0 4px 12px rgba(0,0,0,0.15);
        }

        .clickable-card h3 {
            margin-top: 0;
        }

        .dashboard-grid {
            display: grid;
            grid-template-columns: repeat(2, 1fr);
            gap: 25px;
            margin-top: 30px;
        }

        .count {
            font-size: 32px;
            font-weight: bold;
            margin: 10px 0;
        }
    </style>
</head>

<body>
    <jsp:include page="header.jsp" />

    <div class="dashboard-container">
        <h1>Welcome, <%= fullName %>!</h1>

        <div class="dashboard-grid">

            <!-- CLICKABLE EVENT CARD -->
            <a href="manage-events.jsp" class="clickable-card">
                <h3>Total Events</h3>
                <p class="count"><%= events.size() %></p>
                <p>Click to manage events</p>
            </a>

            <!-- CLICKABLE NEWS CARD -->
            <a href="manage-news.jsp" class="clickable-card">
                <h3>Total News</h3>
                <p class="count"><%= newsList.size() %></p>
                <p>Click to manage news</p>
            </a>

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