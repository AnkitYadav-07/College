<%@ page contentType="text/html" pageEncoding="UTF-8" %>
<%@ page import="com.college.portal.dao.*, com.college.portal.model.*, java.util.*" %>

<%
    // Session Validation
    Integer userId = (Integer) session.getAttribute("userId");
    String role = (String) session.getAttribute("role");

    if (userId == null || !"faculty".equalsIgnoreCase(role)) {
        response.sendRedirect(request.getContextPath() + "/login.jsp");
        return;
    }

    // Validate eventId
    int eventId = 0;
    try {
        eventId = Integer.parseInt(request.getParameter("eventId"));
    } catch (Exception ex) {
        eventId = 0;
    }

    EventDAO eventDAO = new EventDAO();
    EventRegistrationDAO eventRegDAO = new EventRegistrationDAO();

    Event event = eventDAO.getEventById(eventId);

    // Event not found
    if (event == null) {
        request.setAttribute("error", "Event not found.");
    }

    // Security: only organizer can view registrations
    if (event != null && event.getOrganizerId() != userId) {
        request.setAttribute("error", "Unauthorized access.");
        event = null;
    }

    List<EventRegistration> registrations =
        (event != null) ? eventRegDAO.getEventRegistrations(eventId) : new ArrayList<>();
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Event Registrations</title>

    <link rel="stylesheet" href="<%=request.getContextPath()%>/css/style.css">
    <link rel="stylesheet" href="<%=request.getContextPath()%>/css/faculty.css">

    <style>
        table { width:100%; border-collapse: collapse; margin-top:20px; }
        th, td { border:1px solid #ccc; padding:10px; }
        th { background:#f1f1f1; }
        .btn { padding:6px 12px; border-radius:5px; color:#fff; text-decoration:none; }
        .btn-secondary { background:#6c757d; }
        .btn-csv { background:#ff9800; }
        .btn-attend { background:#28a745; }
        .badge { padding:5px 10px; border-radius:4px; }
        .status-registered { background:#007bff; color:white; }
        .status-attended { background:#28a745; color:white; }
        .status-cancelled { background:#dc3545; color:white; }
    </style>
</head>

<body>

<%@ include file="header.jsp" %>

<div class="container main-content">

    <% if (request.getAttribute("error") != null) { %>
        <h3 class="alert alert-error"><%= request.getAttribute("error") %></h3>
        <a href="manage-events.jsp" class="btn btn-secondary">Back</a>
        </div>
    </body>
    </html>
    <% return; } %>

    <h1>Registrations for: <%= event.getTitle() %></h1>

    <p>
        <b>Date:</b> <%= event.getEventDate() %>&nbsp;&nbsp;
        <b>Time:</b> <%= event.getEventTime() %>&nbsp;&nbsp;
        <b>Venue:</b> <%= event.getVenue() %>&nbsp;&nbsp;
        <b>Capacity:</b> <%= event.getMaxParticipants() %>
    </p>

    <hr>

    <!-- CSV DOWNLOAD BUTTON -->
    <p>
        <a href="<%=request.getContextPath()%>/AttendanceReportServlet?eventId=<%=event.getEventId()%>"
           class="btn btn-csv">Download CSV</a>
    </p>

    <% if (registrations.isEmpty()) { %>
        <p>No registrations yet for this event.</p>
    <% } else { %>

    <h3>Total Registered: <%= registrations.size() %></h3>

    <table class="data-table">
        <thead>
        <tr>
            <th>#</th>
            <th>Student Name</th>
            <th>Email</th>
            <th>Status</th>
            <th>Registered On</th>
            <th>Mark Attendance</th>
        </tr>
        </thead>

        <tbody>
        <%
            int index = 1;
            for (EventRegistration reg : registrations) {
        %>
            <tr>
                <td><%= index++ %></td>

                <td><%= reg.getStudentName() != null ? reg.getStudentName() : "N/A" %></td>
                <td><%= reg.getStudentEmail() != null ? reg.getStudentEmail() : "N/A" %></td>

                <td>
                    <span class="badge status-<%= reg.getStatus().toLowerCase() %>">
                        <%= reg.getStatus() %>
                    </span>
                </td>

                <td><%= reg.getRegistrationDate() %></td>

                <td>
                    <% if (!"attended".equalsIgnoreCase(reg.getStatus())) { %>

                        <form action="<%=request.getContextPath()%>/MarkAttendanceServlet" method="post">
                            <input type="hidden" name="registrationId" value="<%= reg.getRegistrationId() %>">
                            <input type="hidden" name="eventId" value="<%= event.getEventId() %>">
                            <button class="btn btn-attend">Mark Attended</button>
                        </form>

                    <% } else { %>
                        ✔ Attended
                    <% } %>
                </td>
            </tr>
        <% } %>
        </tbody>
    </table>

    <% } %>

    <p style="margin-top:20px;">
        <a href="manage-events.jsp" class="btn btn-secondary">Back to Events</a>
    </p>

</div>

<%@ include file="footer.jsp" %>

</body>
</html>