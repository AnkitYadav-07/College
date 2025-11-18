<%@ page contentType="text/html" pageEncoding="UTF-8"%>
<%@ page import="com.college.portal.dao.*, com.college.portal.model.*, java.util.*" %>

<%
    if (session.getAttribute("user") == null || !"student".equals(session.getAttribute("role"))) {
        response.sendRedirect("login.jsp");
        return;
    }

    Integer userId = (Integer) session.getAttribute("userId");

    EventDAO eventDAO = new EventDAO();

    List<Event> registeredEvents = eventDAO.getUserRegisteredEvents(userId);
    List<Event> pastEvents = eventDAO.getUserPastEvents(userId); // Make sure this method exists
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>My Registered Events</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/student.css">

    <style>
        .event-box {
            background: #fff;
            padding: 15px;
            margin-bottom: 15px;
            border-radius: 8px;
            border-left: 5px solid #4a90e2;
            box-shadow: 0 2px 6px rgba(0,0,0,0.1);
        }

        .event-box h3 {
            margin: 0;
            font-size: 20px;
        }

        .event-box small {
            color: #666;
            font-size: 14px;
        }

        .section-title {
            margin-top: 30px;
            font-size: 22px;
            font-weight: bold;
            border-bottom: 3px solid #4a90e2;
            display: inline-block;
            padding-bottom: 5px;
        }

        .details-box {
            display: none;
            background: #f8f8f8;
            padding: 10px;
            margin-top: 10px;
            border-radius: 6px;
            border: 1px solid #ddd;
            animation: slide 0.3s ease;
        }

        @keyframes slide {
            from { opacity: 0; transform: translateY(-10px); }
            to { opacity: 1; transform: translateY(0); }
        }

        .toggle-btn {
            cursor: pointer;
        }
    </style>

</head>
<body>

<jsp:include page="header.jsp" />

<div class="dashboard-container">

    <h1>My Registered Events</h1>

    <!-- ========================================================= -->
    <!--            UPCOMING / ACTIVE REGISTERED EVENTS            -->
    <!-- ========================================================= -->
    <h2 class="section-title">Upcoming & Active Events</h2>

    <%
    if (registeredEvents == null || registeredEvents.isEmpty()) {
    %>
        <p>You have not registered for any upcoming events.</p>
    <%
    } else {
        for (Event event : registeredEvents) {
    %>

    <div class="event-box">
        <h3><%= event.getTitle() %></h3>
        <small>
            Date: <%= event.getEventDate() %> |
            Venue: <%= event.getVenue() %>
        </small>
        <br><br>

        <button class="btn btn-small toggle-btn" data-id="<%= event.getEventId() %>">View Details</button>

        <div class="details-box" id="details-<%= event.getEventId() %>">
            <p><strong>Description:</strong> <%= event.getDescription() %></p>
            <p><strong>Organizer:</strong> <%= event.getOrganizerName() %></p>
            <p><strong>Max Participants:</strong> <%= event.getMaxParticipants() %></p>
            <p><strong>Current Participants:</strong> <%= event.getCurrentParticipants() %></p>
        </div>
    </div>

    <%
        }
    }
    %>


    <!-- ========================================================= -->
    <!--                     PAST EVENTS SECTION                   -->
    <!-- ========================================================= -->
    <h2 class="section-title">Past Events You Participated In</h2>

    <%
    if (pastEvents == null || pastEvents.isEmpty()) {
    %>
        <p>You have not participated in any past events.</p>
    <%
    } else {
        for (Event event : pastEvents) {
    %>

    <div class="event-box" style="border-left-color:#999;">
        <h3><%= event.getTitle() %></h3>
        <small>
            Date: <%= event.getEventDate() %> |
            Venue: <%= event.getVenue() %>
        </small>
        <br><br>

        <button class="btn btn-small toggle-btn" data-id="<%= event.getEventId() %>">View Summary</button>

        <div class="details-box" id="details-<%= event.getEventId() %>">
            <p><strong>Description:</strong> <%= event.getDescription() %></p>
            <p><strong>Organizer:</strong> <%= event.getOrganizerName() %></p>
            <p><strong>Status:</strong> Completed</p>
        </div>
    </div>

    <%
        }
    }
    %>

</div>

<!-- ========================================================= -->
<!--                   SLIDE-DOWN TOGGLE SCRIPT                -->
<!-- ========================================================= -->
<script>
document.querySelectorAll(".toggle-btn").forEach(btn => {
    btn.addEventListener("click", () => {
        let id = btn.getAttribute("data-id");
        let box = document.getElementById("details-" + id);

        if (box.style.display === "block") {
            box.style.display = "none";
            btn.innerText = "View Details";
        } else {
            box.style.display = "block";
            btn.innerText = "Hide Details";
        }
    });
});
</script>

</body>
</html>