<%@ page contentType="text/html" pageEncoding="UTF-8"%>
<%@ page import="com.college.portal.dao.*, com.college.portal.model.*, java.util.*" %>

<%
    // ADMIN ONLY
    if (session.getAttribute("user") == null || !"admin".equals(session.getAttribute("role"))) {
        response.sendRedirect("../login.jsp");
        return;
    }

    String fullName = (String) session.getAttribute("fullName");

    UserDAO userDAO = new UserDAO();
    EventDAO eventDAO = new EventDAO();
    NewsDAO newsDAO = new NewsDAO();

    // User stats
    List<User> allUsers = userDAO.getAllUsers();
    int totalUsers = allUsers.size();
    int totalStudents = userDAO.countUsersByRole("student");
    int totalFaculty = userDAO.countUsersByRole("faculty");
    int totalAdmins = userDAO.countUsersByRole("admin");

    // Event stats
    int totalEvents = eventDAO.getAllEvents().size();
    int totalArchivedEvents = eventDAO.getArchivedEvents().size();
    int totalActiveEvents = eventDAO.getActiveEvents().size();
    List<Event> upcomingEvents = eventDAO.getUpcomingEvents();

    // News stats
    int totalNews = newsDAO.getAllNews().size();
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Admin Dashboard</title>

    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/admin.css">

    <style>
        body { background:#f4f6f8; font-family:'Segoe UI'; }
        .dashboard-container { max-width:1250px; margin:30px auto; }
        .dashboard-title { text-align:center; margin-bottom:20px; }
        .grid { display:grid; grid-template-columns:repeat(4,1fr); gap:20px; }
        .card { background:white; padding:20px; border-radius:10px; box-shadow:0 0 10px rgba(0,0,0,0.1); text-align:center; }
        .card h3 { margin-bottom:10px; }
        .count { font-size:32px; font-weight:bold; margin-top:5px; color:#007bff; }

        .section-header { font-size:20px; margin-top:40px; margin-bottom:15px; }
        table { width:100%; border-collapse:collapse; }
        th, td { padding:10px; text-align:center; border-bottom:1px solid #ddd; }
        th { background:#007bff; color:white; }
        tr:hover { background:#f9f9f9; }
        .btn { padding:8px 14px; background:#007bff; color:white; text-decoration:none; border-radius:5px; margin-right:10px; }
        .btn-secondary { background:#6c757d; }
        .btn-warning { background:#ffc107; color:black; }
        .quick-links a { display:inline-block; margin:6px; }
    </style>
</head>

<body>

<jsp:include page="header.jsp" />

<div class="dashboard-container">

    <h1 class="dashboard-title">Welcome, <%= fullName %> (Admin)</h1>

    <!-- TOP STATISTICS -->
    <h2 class="section-header">System Overview</h2>

    <div class="grid">

        <!-- Total Users -->
        <div class="card">
            <h3>Total Users</h3>
            <div class="count"><%= totalUsers %></div>
        </div>

        <!-- Total Students -->
        <div class="card">
            <h3>Students</h3>
            <div class="count"><%= totalStudents %></div>
        </div>

        <!-- Total Faculty -->
        <div class="card">
            <h3>Faculty</h3>
            <div class="count"><%= totalFaculty %></div>
        </div>

        <!-- Total Admins -->
        <div class="card">
            <h3>Admins</h3>
            <div class="count"><%= totalAdmins %></div>
        </div>

    </div>

    <br><br>

    <!-- EVENT STATISTICS -->
    <h2 class="section-header">Event Statistics</h2>

    <div class="grid">
        <div class="card">
            <h3>Total Events</h3>
            <div class="count"><%= totalEvents %></div>
        </div>

        <div class="card">
            <h3>Active Events</h3>
            <div class="count"><%= totalActiveEvents %></div>
        </div>

        <div class="card">
            <h3>Archived Events</h3>
            <div class="count"><%= totalArchivedEvents %></div>
        </div>

        <div class="card">
            <h3>Total News</h3>
            <div class="count"><%= totalNews %></div>
        </div>
    </div>

    <!-- QUICK LINKS -->
    <h2 class="section-header">Quick Actions</h2>

    <div class="quick-links">
        <a href="manage-users.jsp" class="btn">Manage Users</a>
        <a href="manage-events.jsp" class="btn">Manage Events</a>
        <a href="archived-events.jsp" class="btn btn-secondary">Archived Events</a>
        <a href="manage-news.jsp" class="btn">Manage News</a>
        <a href="archived-news.jsp" class="btn btn-secondary">Archived News</a>
    </div>

    <!-- UPCOMING EVENTS -->
    <h2 class="section-header">Upcoming Events</h2>

    <% if (upcomingEvents == null || upcomingEvents.isEmpty()) { %>

        <p>No upcoming events.</p>

    <% } else { %>

    <table>
        <thead>
        <tr>
            <th>Event</th>
            <th>Date</th>
            <th>Time</th>
            <th>Department</th>
            <th>Participants</th>
        </tr>
        </thead>

        <tbody>
        <% for (Event e : upcomingEvents) { %>
        <tr>
            <td><%= e.getTitle() %></td>
            <td><%= e.getEventDate() %></td>
            <td><%= e.getEventTime() %></td>
            <td><%= e.getDepartment() %></td>
            <td><%= e.getCurrentParticipants() %>/<%= e.getMaxParticipants() %></td>
        </tr>
        <% } %>
        </tbody>

    </table>

    <% } %>

</div>

</body>

</html>