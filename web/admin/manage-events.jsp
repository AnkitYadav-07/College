<%@ page contentType="text/html;charset=UTF-8" %>
<%@ page import="com.college.portal.dao.*, com.college.portal.model.*, java.util.*" %>

<%
    // ADMIN ONLY
    String role = (String) session.getAttribute("role");
    if (role == null || !"admin".equals(role)) {
        response.sendRedirect("../login.jsp");
        return;
    }

    EventDAO eventDAO = new EventDAO();
    List<Event> events = eventDAO.getAllEvents(); // ADMIN must see ALL events
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Admin - Manage Events</title>

    <link rel="stylesheet" href="<%=request.getContextPath()%>/assets/css/style.css">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">

    <style>
        body { background:#f4f6f8; font-family:'Segoe UI'; }
        .container { max-width:1200px; margin:30px auto; background:#fff; padding:25px;
                     border-radius:10px; box-shadow:0 0 10px rgba(0,0,0,0.1); }
        table { width:100%; border-collapse:collapse; margin-top:15px; }
        th, td { padding:12px; border-bottom:1px solid #ddd; text-align:center; }
        th { background:#007BFF; color:white; }
        tr:hover { background:#f9f9f9; }
        .btn { padding:6px 10px; border-radius:6px; font-size:12px; color:white; text-decoration:none; }
        .btn-edit { background:#007bff; }
        .btn-info { background:#17a2b8; }
        .btn-warning { background:#ffc107; color:black; }
        .btn-danger { background:#dc3545; }
        .btn-success { background:#28a745; }
        .alert { margin:10px 0; padding:12px; border-radius:6px; text-align:center;}
        .success { background:#d4edda; color:#155724; }
        .error { background:#f8d7da; color:#721c24; }
    </style>
</head>

<body>

<div class="container">
    <h2><i class="fa-solid fa-calendar-days"></i> Manage All Events</h2>

    <% if (request.getParameter("success") != null) { %>
        <div class="alert success"><%=request.getParameter("success")%></div>
    <% } %>

    <% if (request.getParameter("error") != null) { %>
        <div class="alert error"><%=request.getParameter("error")%></div>
    <% } %>

    <table>
        <thead>
        <tr>
            <th>ID</th>
            <th>Title</th>
            <th>Department</th>
            <th>Date</th>
            <th>Time</th>
            <th>Venue</th>
            <th>Participants</th>
            <th>Archived?</th>
            <th>Actions</th>
        </tr>
        </thead>

        <tbody>
        <%
            if (events == null || events.isEmpty()) {
        %>
            <tr><td colspan="9">No events found.</td></tr>
        <%
            } else {
                for (Event event : events) {
        %>
        <tr>
            <td><%= event.getEventId() %></td>
            <td><%= event.getTitle() %></td>
            <td><%= event.getDepartment() %></td>
            <td><%= event.getEventDate() %></td>
            <td><%= event.getEventTime() %></td>
            <td><%= event.getVenue() %></td>

            <td><%= event.getCurrentParticipants() %> / <%= event.getMaxParticipants() %></td>

            <td><%= event.isArchived() ? "Yes" : "No" %></td>

            <td>

                <!-- EDIT -->
                <a href="edit-event.jsp?eventId=<%=event.getEventId()%>" class="btn btn-edit">
                    <i class="fa fa-edit"></i> Edit
                </a>

                <!-- VIEW REGISTRATIONS -->
                <a href="view-registrations.jsp?eventId=<%=event.getEventId()%>" class="btn btn-info">
                    <i class="fa fa-users"></i> View (<%=event.getCurrentParticipants()%>)
                </a>

                <!-- DOWNLOAD CSV -->
                <a href="<%=request.getContextPath()%>/AttendanceReportServlet?eventId=<%=event.getEventId()%>"
                   class="btn btn-warning">
                    <i class="fa fa-download"></i> CSV
                </a>

                <!-- ARCHIVE / UNARCHIVE -->
                <% if (!event.isArchived()) { %>
                    <form action="<%=request.getContextPath()%>/EventServlet" method="post" style="display:inline;">
                        <input type="hidden" name="action" value="archive">
                        <input type="hidden" name="eventId" value="<%=event.getEventId()%>">
                        <button class="btn btn-warning">
                            <i class="fa fa-box-archive"></i> Archive
                        </button>
                    </form>
                <% } else { %>
                    <form action="<%=request.getContextPath()%>/EventServlet" method="post" style="display:inline;">
                        <input type="hidden" name="action" value="unarchive">
                        <input type="hidden" name="eventId" value="<%=event.getEventId()%>">
                        <button class="btn btn-success">
                            <i class="fa fa-box-open"></i> Unarchive
                        </button>
                    </form>
                <% } %>

                <!-- DELETE -->
                <form action="<%=request.getContextPath()%>/EventServlet" method="post" style="display:inline;">
                    <input type="hidden" name="action" value="delete">
                    <input type="hidden" name="eventId" value="<%= event.getEventId() %>">
                    <button type="submit" class="btn btn-danger"
                        onclick="return confirm('Are you sure you want to delete this event?');">
                        <i class="fa fa-trash"></i> Delete
                    </button>
                </form>

            </td>
        </tr>

        <%
                }
            }
        %>
        </tbody>

    </table>

</div>

</body>
</html>