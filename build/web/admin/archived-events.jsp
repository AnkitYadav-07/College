<%@ page contentType="text/html" pageEncoding="UTF-8"%>
<%@ page import="com.college.portal.dao.*, com.college.portal.model.*, java.util.*" %>

<%
    // ADMIN ONLY
    if (session.getAttribute("user") == null || !"admin".equals(session.getAttribute("role"))) {
        response.sendRedirect("../login.jsp");
        return;
    }

    EventDAO eventDAO = new EventDAO();
    List<Event> archivedEvents = eventDAO.getArchivedEvents();
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Archived Events - Admin Portal</title>

    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/admin.css">

    <style>
        table { width:100%; border-collapse:collapse; margin-top:20px; }
        th, td { padding:10px; border:1px solid #ccc; text-align:center; }
        th { background:#007bff; color:white; }
        .btn { padding:6px 10px; border-radius:4px; color:white; text-decoration:none; }
        .btn-primary { background:#007bff; }
        .btn-info { background:#17a2b8; }
        .btn-warning { background:#ffc107; color:black; }
        .btn-secondary { background:#6c757d; }
        .badge { padding:5px 8px; border-radius:4px; }
    </style>
</head>

<body>

<jsp:include page="header.jsp" />

<div class="container main-content">

    <h1>Archived Events</h1>

    <% if (request.getParameter("success") != null) { %>
        <div class="alert alert-success"><%= request.getParameter("success") %></div>
    <% } %>

    <% if (request.getParameter("error") != null) { %>
        <div class="alert alert-error"><%= request.getParameter("error") %></div>
    <% } %>

    <div style="margin-bottom: 15px;">
        <span>Total Archived Events: <strong><%= archivedEvents.size() %></strong></span>
        <a href="manage-events.jsp" class="btn btn-secondary" style="float:right;">Back to Active Events</a>
    </div>

    <% if (archivedEvents.isEmpty()) { %>

        <p>No archived events found.</p>

    <% } else { %>

    <table>
        <thead>
        <tr>
            <th>ID</th>
            <th>Title</th>
            <th>Date</th>
            <th>Time</th>
            <th>Venue</th>
            <th>Category</th>
            <th>Department</th>
            <th>Participants</th>
            <th>Actions</th>
        </tr>
        </thead>

        <tbody>
        <% for (Event event : archivedEvents) { %>

        <tr>
            <td><%= event.getEventId() %></td>
            <td><%= event.getTitle() %></td>
            <td><%= event.getEventDate() %></td>
            <td><%= event.getEventTime() %></td>
            <td><%= event.getVenue() %></td>

            <td>
                <span class="badge category-<%= event.getCategory().toLowerCase() %>">
                    <%= event.getCategory() %>
                </span>
            </td>

            <td><%= event.getDepartment() %></td>

            <td><%= event.getCurrentParticipants() %> / <%= event.getMaxParticipants() %></td>

            <td>

                <!-- View Registrations -->
                <a href="view-registrations.jsp?eventId=<%=event.getEventId()%>"
                   class="btn btn-info">View</a>

                <!-- CSV Download -->
                <a href="<%=request.getContextPath()%>/AttendanceReportServlet?eventId=<%=event.getEventId()%>"
                   class="btn btn-warning">CSV</a>

                <!-- Restore -->
                <form action="${pageContext.request.contextPath}/EventServlet" method="post" style="display:inline;">
                    <input type="hidden" name="action" value="unarchive">
                    <input type="hidden" name="eventId" value="<%= event.getEventId() %>">
                    <button type="submit" class="btn btn-primary">Restore</button>
                </form>

            </td>
        </tr>

        <% } %>
        </tbody>

    </table>

    <% } %>

</div>

<jsp:include page="footer.jsp" />

</body>
</html>