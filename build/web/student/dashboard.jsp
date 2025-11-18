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

    <style>
        /* Clickable card styling */
        .card-link {
            text-decoration: none;
            color: inherit;
            display: block;
        }
        .card-link:hover {
            transform: scale(1.03);
            transition: 0.2s ease;
        }

        /* Modern Section Title */
        .section-title {
            font-size: 24px;
            font-weight: 600;
            margin-bottom: 15px;
            border-left: 4px solid #4a90e2;
            padding-left: 10px;
        }

        /* Grid Layout */
        .events-grid {
            display: grid;
            grid-template-columns: repeat(auto-fill, minmax(260px, 1fr));
            gap: 20px;
            margin-bottom: 20px;
        }

        /* Event Card */
        .event-card {
            background: #fff;
            border-radius: 10px;
            overflow: hidden;
            box-shadow: 0 2px 10px rgba(0,0,0,0.1);
            transition: all 0.25s ease;
        }
        .event-card:hover {
            transform: translateY(-5px);
            box-shadow: 0 4px 14px rgba(0,0,0,0.15);
        }

        /* Event Image */
        .event-image img {
            width: 100%;
            height: 150px;
            object-fit: cover;
        }

        .event-info {
            padding: 15px;
        }

        .event-title {
            margin: 0 0 8px 0;
            font-size: 18px;
            font-weight: 600;
        }

        .event-meta {
            color: #555;
            font-size: 14px;
            margin-bottom: 12px;
            line-height: 1.5;
        }

        .small-btn {
            padding: 6px 12px;
            font-size: 14px;
        }

        .view-all-btn {
            display: inline-block;
            margin-top: 10px;
        }
    </style>
</head>
<body>
    <jsp:include page="header.jsp" />

    <div class="dashboard-container">
        <h1>Welcome, <%= fullName %>!</h1>

        <div class="dashboard-grid">

            <!-- CLICKABLE CARD 1 -->
            <a href="events.jsp" class="dashboard-card card-link">
                <h3>Upcoming Events</h3>
                <p class="count"><%= upcomingEvents.size() %></p>
            </a>

            <!-- CLICKABLE CARD 2 -->
            <a href="my-registrations.jsp" class="dashboard-card card-link">
                <h3>My Registrations</h3>
                <p class="count"><%= myEvents.size() %></p>
            </a>

            <!-- CLICKABLE CARD 3 -->
            <a href="news.jsp" class="dashboard-card card-link">
                <h3>Latest News</h3>
                <p class="count"><%= newsList.size() %></p>
            </a>
        </div>

        <!-- ============================= -->
        <!--      MODERN UPCOMING EVENTS   -->
        <!-- ============================= -->
        <div class="content-section">
            <h2 class="section-title">Upcoming Events</h2>

            <div class="events-grid">
                <% 
                int count = 0;
                for (Event event : upcomingEvents) {
                    if (count >= 4) break;
                    count++;
                %>

                <div class="event-card">
                    <div class="event-image">
                        <img src="${pageContext.request.contextPath}/images/event-default.jpg" alt="Event">
                    </div>

                    <div class="event-info">
                        <h3 class="event-title"><%= event.getTitle() %></h3>

                        <p class="event-meta">
                            📅 <%= event.getEventDate() %><br>
                            📍 <%= event.getVenue() %>
                        </p>

                        <a href="events.jsp" class="btn small-btn">View Details</a>
                    </div>
                </div>

                <% } %>
            </div>

            <a href="events.jsp" class="btn btn-primary view-all-btn">View All Events</a>
        </div>

        <!-- Past Events Card -->
        <div class="dashboard-card">
            <h3>Past Events</h3>
            <p>View events you may have missed or already attended.</p>
            <a href="archived-events.jsp" class="btn btn-primary">View Past Events</a>
        </div>

        <!-- ============================= -->
        <!--          LATEST NEWS          -->
        <!-- ============================= -->
        <div class="content-section">
            <h2 class="section-title">Latest News</h2>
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