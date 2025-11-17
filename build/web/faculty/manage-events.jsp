<%@ page contentType="text/html" pageEncoding="UTF-8"%>
<%@ page import="com.college.portal.dao.*, com.college.portal.model.*, java.util.*" %>

<%
    // Session Validation
    Integer userId = (Integer) session.getAttribute("userId");
    String role = (String) session.getAttribute("role");

    if (userId == null || !"faculty".equalsIgnoreCase(role)) {
        response.sendRedirect(request.getContextPath() + "/login.jsp");
        return;
    }

    EventDAO eventDAO = new EventDAO();
    List<Event> allEvents = eventDAO.getAllEvents();

    // Filter only events created by this faculty
    List<Event> events = new ArrayList<>();
    for (Event e : allEvents) {
        if (e.getOrganizerId() == userId) {
            events.add(e);
        }
    }
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Manage Events</title>

    <link rel="stylesheet" href="<%=request.getContextPath()%>/css/style.css">
    <link rel="stylesheet" href="<%=request.getContextPath()%>/css/faculty.css">

    <style>
        .btn { padding: 6px 10px; border-radius: 5px; color: #fff; text-decoration: none; }
        .btn-primary { background:#007bff; }
        .btn-info { background:#17a2b8; }
        .btn-danger { background:#dc3545; }
        .btn-archive { background:#6c757d; }
        .btn-unarchive { background:#28a745; }
        .btn-csv { background:#ff9800; }
        .btn-small { padding:5px 8px; font-size:13px; }

        table { width:100%; border-collapse: collapse; margin-top:20px; }
        th, td { padding: 10px; border: 1px solid #ccc; }
        th { background:#f1f1f1; }
    </style>
</head>

<body>

<jsp:include page="header.jsp" />

<div class="container main-content">

    <h1>Manage My Events</h1>

    <% if (request.getParameter("success") != null) { %>
        <div class="alert alert-success"><%= request.getParameter("success") %></div>
    <% } %>

    <% if (request.getParameter("error") != null) { %>
        <div class="alert alert-error"><%= request.getParameter("error") %></div>
    <% } %>

    <div class="actions-bar">
        <a href="create-event.jsp" class="btn btn-primary">+ Create New Event</a>
    </div>

    <% if (events.isEmpty()) { %>
        <p>You have not created any events yet.</p>
    <% } else { %>

    <table class="data-table">
        <thead>
            <tr>
                <th>ID</th>
                <th>Title</th>
                <th>Date/Time</th>
                <th>Venue</th>
                <th>Category</th>
                <th>Participants</th>
                <th>Status</th>
                <th>Actions</th>
            </tr>
        </thead>

        <tbody>
            <% for (Event event : events) { %>
            <tr>
                <td><%= event.getEventId() %></td>

                <td><%= event.getTitle() %></td>

                <td>
                    <%= event.getEventDate() %>
                    <br>
                    <%= event.getEventTime() %>
                </td>

                <td><%= event.getVenue() %></td>

                <td><%= event.getCategory() %></td>

                <td><%= event.getCurrentParticipants() %> / <%= event.getMaxParticipants() %></td>

                <td><span class="badge"><%= event.getStatus() %></span></td>

                <td>

                    <!-- Edit -->
                    <a href="edit-event.jsp?eventId=<%=event.getEventId()%>"
                       class="btn btn-small btn-primary">Edit</a>

                    <!-- View Registrations -->
                    <a href="view-registrations.jsp?eventId=<%=event.getEventId()%>"
                       class="btn btn-small btn-info">
                        View Registrations
                    </a>

                    <!-- CSV Download -->
                    <a href="<%=request.getContextPath()%>/AttendanceReportServlet?eventId=<%=event.getEventId()%>"
                       class="btn btn-small btn-csv">
                        CSV
                    </a>

                    <!-- Delete -->
                    <form action="<%=request.getContextPath()%>/EventServlet" method="post" style="display:inline;">
                        <input type="hidden" name="action" value="delete">
                        <input type="hidden" name="eventId" value="<%=event.getEventId()%>">
                        <button class="btn btn-small btn-danger"
                                onclick="return confirm('Delete this event?')">Delete</button>
                    </form>

                    <!-- Archive / Unarchive -->
                    <% if (event.isArchived()) { %>
                        <form action="<%=request.getContextPath()%>/EventServlet" method="post" style="display:inline;">
                            <input type="hidden" name="action" value="unarchive">
                            <input type="hidden" name="eventId" value="<%=event.getEventId()%>">
                            <button class="btn btn-small btn-unarchive">Unarchive</button>
                        </form>
                    <% } else { %>
                        <form action="<%=request.getContextPath()%>/EventServlet" method="post" style="display:inline;">
                            <input type="hidden" name="action" value="archive">
                            <input type="hidden" name="eventId" value="<%=event.getEventId()%>">
                            <button class="btn btn-small btn-archive">Archive</button>
                        </form>
                    <% } %>

                </td>
            </tr>
            <% } %>
        </tbody>
    </table>

    <% } %>

</div>

</body>
</html>