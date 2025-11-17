<%@ page contentType="text/html" pageEncoding="UTF-8"%>
<%@ page import="com.college.portal.dao.*, com.college.portal.model.*, java.util.*" %>
<%
    if (session.getAttribute("user") == null || !"student".equals(session.getAttribute("role"))) {
        response.sendRedirect("../login.jsp");
        return;
    }
    String fullName = (String) session.getAttribute("fullName");
    Integer userId = (Integer) session.getAttribute("userId");

    EventDAO eventDAO = new EventDAO();
    NewsDAO newsDAO = new NewsDAO();

    List<Event> upcomingEvents = eventDAO.getUpcomingEvents();
    List<News> newsList = newsDAO.getAllNews();
    List<Event> myEvents = eventDAO.getUserRegisteredEvents(userId);
%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Student Dashboard</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/student.css">
</head>
<body>
    <jsp:include page="header.jsp" />

    <div class="dashboard-container">
        <h1>Welcome, <%= fullName %>!</h1>

        <div class="dashboard-grid">
            <div class="dashboard-card">
                <h3>Upcoming Events</h3>
                <p class="count"><%= upcomingEvents.size() %></p>
            </div>

            <div class="dashboard-card">
                <h3>My Registrations</h3>
                <p class="count"><%= myEvents.size() %></p>
            </div>

            <div class="dashboard-card">
                <h3>Latest News</h3>
                <p class="count"><%= newsList.size() %></p>
            </div>
        </div>

        <div class="content-section">
            <h2>Upcoming Events</h2>
            <div class="events-list">
                <% 
                int count = 0;
                for (Event event : upcomingEvents) {
                    if (count >= 5) break;
                    count++;
                %>
                <div class="event-item">
                    <h4><%= event.getTitle() %></h4>
                    <p><strong>Date:</strong> <%= event.getEventDate() %> | <strong>Venue:</strong> <%= event.getVenue() %></p>
                    <a href="events.jsp" class="btn btn-small">View Details</a>
                </div>
                <% } %>
            </div>
            <a href="events.jsp" class="btn btn-primary">View All Events</a>
        </div>
            
            <div class="dashboard-card">
    <h3>Past Events</h3>
    <p>View events you may have missed or already attended.</p>
    <a href="archived-events.jsp" class="btn btn-primary">View Past Events</a>
</div>

        <div class="content-section">
            <h2>Latest News</h2>
            <div class="news-list">
                <% 
                count = 0;
                for (News news : newsList) {
                    if (count >= 5) break;
                    count++;
                %>
                <div class="news-item">
                    <h4><%= news.getTitle() %></h4>
                    <p><%= news.getContent().substring(0, Math.min(news.getContent().length(), 100)) %>...</p>
                    <span class="badge"><%= news.getPriority() %></span>
                </div>
                <% } %>
            </div>
            <a href="news.jsp" class="btn btn-primary">View All News</a>
        </div>
    </div>
</body>
</html>
