<%@ page contentType="text/html" pageEncoding="UTF-8"%>
<%@ page import="com.college.portal.dao.*, com.college.portal.model.*" %>
<%
    if (session.getAttribute("user") == null || !"faculty".equals(session.getAttribute("role"))) {
        response.sendRedirect("../login.jsp");
        return;
    }

    int eventId = 0;
    Event event = null;
    
    if (request.getParameter("eventId") != null) {
        try {
            eventId = Integer.parseInt(request.getParameter("eventId"));
            EventDAO eventDAO = new EventDAO();
            event = eventDAO.getEventById(eventId);
        } catch (NumberFormatException e) {
            response.sendRedirect("manage-events.jsp?error=Invalid event ID");
            return;
        }
    }
    
    if (event == null) {
        response.sendRedirect("manage-events.jsp?error=Event not found");
        return;
    }
%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Edit Event</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/faculty.css">
</head>
<body>
    <jsp:include page="header.jsp" />

    <div class="container main-content">
        <h1>Edit Event</h1>

        <% if (request.getParameter("error") != null) { %>
            <div class="alert alert-error"><%= request.getParameter("error") %></div>
        <% } %>

        <form action="${pageContext.request.contextPath}/EventServlet" method="post" class="form-container">
            <input type="hidden" name="action" value="update">
            <input type="hidden" name="eventId" value="<%= event.getEventId() %>">

            <div class="form-group">
                <label for="title">Event Title *</label>
                <input type="text" id="title" name="title" value="<%= event.getTitle() %>" required>
            </div>

            <div class="form-group">
                <label for="description">Description *</label>
                <textarea id="description" name="description" rows="5" required><%= event.getDescription() %></textarea>
            </div>

            <div class="form-row">
                <div class="form-group">
                    <label for="eventDate">Event Date *</label>
                    <input type="date" id="eventDate" name="eventDate" value="<%= event.getEventDate() %>" required>
                </div>

                <div class="form-group">
                    <label for="eventTime">Event Time *</label>
                    <input type="time" id="eventTime" name="eventTime" value="<%= event.getEventTime() %>" required>
                </div>
            </div>

            <div class="form-group">
                <label for="venue">Venue *</label>
                <input type="text" id="venue" name="venue" value="<%= event.getVenue() %>" required>
            </div>

            <div class="form-row">
                <div class="form-group">
                    <label for="category">Category *</label>
                    <select id="category" name="category" required>
                        <option value="">Select Category</option>
                        <option value="Technical" <%= "Technical".equals(event.getCategory()) ? "selected" : "" %>>Technical</option>
                        <option value="Cultural" <%= "Cultural".equals(event.getCategory()) ? "selected" : "" %>>Cultural</option>
                        <option value="Workshop" <%= "Workshop".equals(event.getCategory()) ? "selected" : "" %>>Workshop</option>
                        <option value="Seminar" <%= "Seminar".equals(event.getCategory()) ? "selected" : "" %>>Seminar</option>
                        <option value="Sports" <%= "Sports".equals(event.getCategory()) ? "selected" : "" %>>Sports</option>
                    </select>
                </div>

                <div class="form-group">
                    <label for="department">Department *</label>
                    <select id="department" name="department" required>
                        <option value="">Select Department</option>
                        <option value="Computer Science" <%= "Computer Science".equals(event.getDepartment()) ? "selected" : "" %>>Computer Science</option>
                        <option value="Electronics" <%= "Electronics".equals(event.getDepartment()) ? "selected" : "" %>>Electronics</option>
                        <option value="Mechanical" <%= "Mechanical".equals(event.getDepartment()) ? "selected" : "" %>>Mechanical</option>
                        <option value="Civil" <%= "Civil".equals(event.getDepartment()) ? "selected" : "" %>>Civil</option>
                        <option value="All Departments" <%= "All Departments".equals(event.getDepartment()) ? "selected" : "" %>>All Departments</option>
                    </select>
                </div>
            </div>

            <div class="form-row">
                <div class="form-group">
                    <label for="maxParticipants">Max Participants *</label>
                    <input type="number" id="maxParticipants" name="maxParticipants" value="<%= event.getMaxParticipants() %>" min="1" required>
                </div>

                <div class="form-group">
                    <label for="status">Status *</label>
                    <select id="status" name="status" required>
                        <option value="upcoming" <%= "upcoming".equals(event.getStatus()) ? "selected" : "" %>>Upcoming</option>
                        <option value="ongoing" <%= "ongoing".equals(event.getStatus()) ? "selected" : "" %>>Ongoing</option>
                        <option value="completed" <%= "completed".equals(event.getStatus()) ? "selected" : "" %>>Completed</option>
                        <option value="cancelled" <%= "cancelled".equals(event.getStatus()) ? "selected" : "" %>>Cancelled</option>
                    </select>
                </div>
            </div>

            <div class="form-actions">
                <button type="submit" class="btn btn-primary">Update Event</button>
                <a href="manage-events.jsp" class="btn btn-secondary">Cancel</a>
            </div>
        </form>
    </div>
</body>
</html>