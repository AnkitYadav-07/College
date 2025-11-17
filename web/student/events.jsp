<%@ page contentType="text/html" pageEncoding="UTF-8" %>
<%@ page import="com.college.portal.dao.*, com.college.portal.model.*, java.util.*" %>
<%
    if (session == null || session.getAttribute("user") == null || 
        !"student".equalsIgnoreCase(String.valueOf(session.getAttribute("role")))) {
        response.sendRedirect("../login.jsp");
        return;
    }

    Integer userId = (Integer) session.getAttribute("userId");
    EventDAO eventDAO = new EventDAO();
    EventRegistrationDAO eventRegDAO = new EventRegistrationDAO();

    // Get search parameters
    String searchKeyword = request.getParameter("search");
    String filterCategory = request.getParameter("category");
    String filterDepartment = request.getParameter("department");
    String filterDateFrom = request.getParameter("dateFrom");
    String filterDateTo = request.getParameter("dateTo");

    List<Event> upcomingEvents;
    
    // Apply search/filter if parameters exist
    if ((searchKeyword != null && !searchKeyword.trim().isEmpty()) ||
        (filterCategory != null && !filterCategory.isEmpty()) ||
        (filterDepartment != null && !filterDepartment.isEmpty()) ||
        (filterDateFrom != null && !filterDateFrom.isEmpty()) ||
        (filterDateTo != null && !filterDateTo.isEmpty())) {
        upcomingEvents = eventDAO.searchEvents(searchKeyword, filterCategory, filterDepartment, filterDateFrom, filterDateTo);
    } else {
        upcomingEvents = eventDAO.getUpcomingEvents();
    }

    List<EventRegistration> myRegistrations = eventRegDAO.getStudentRegistrations(userId);
    Set<Integer> registeredEventIds = new HashSet<>();
    for (EventRegistration reg : myRegistrations) {
        registeredEventIds.add(reg.getEventId());
    }
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Events - Student Portal</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/student.css">
</head>
<body>
    <%@ include file="header.jsp" %>

    <div class="container main-content">
        <h1>Available Events</h1>

        <% if (request.getParameter("success") != null) { %>
            <div class="alert alert-success"><%= request.getParameter("success") %></div>
        <% } else if (request.getParameter("error") != null) { %>
            <div class="alert alert-error"><%= request.getParameter("error") %></div>
        <% } %>

        <!-- Search and Filter Section -->
        <div class="search-filter-container" style="background: #fff; padding: 20px; border-radius: 10px; margin-bottom: 20px; box-shadow: 0 2px 10px rgba(0,0,0,0.1);">
            <form action="events.jsp" method="get">
                <div class="form-row">
                    <div class="form-group" style="flex: 2;">
                        <label for="search">Search Events</label>
                        <input type="text" id="search" name="search" placeholder="Search by title or description..." value="<%= searchKeyword != null ? searchKeyword : "" %>">
                    </div>
                    
                    <div class="form-group">
                        <label for="category">Category</label>
                        <select id="category" name="category">
                            <option value="">All Categories</option>
                            <option value="Technical" <%= "Technical".equals(filterCategory) ? "selected" : "" %>>Technical</option>
                            <option value="Cultural" <%= "Cultural".equals(filterCategory) ? "selected" : "" %>>Cultural</option>
                            <option value="Workshop" <%= "Workshop".equals(filterCategory) ? "selected" : "" %>>Workshop</option>
                            <option value="Seminar" <%= "Seminar".equals(filterCategory) ? "selected" : "" %>>Seminar</option>
                            <option value="Sports" <%= "Sports".equals(filterCategory) ? "selected" : "" %>>Sports</option>
                        </select>
                    </div>
                    
                    <div class="form-group">
                        <label for="department">Department</label>
                        <select id="department" name="department">
                            <option value="">All Departments</option>
                            <option value="Computer Science" <%= "Computer Science".equals(filterDepartment) ? "selected" : "" %>>Computer Science</option>
                            <option value="Electronics" <%= "Electronics".equals(filterDepartment) ? "selected" : "" %>>Electronics</option>
                            <option value="Mechanical" <%= "Mechanical".equals(filterDepartment) ? "selected" : "" %>>Mechanical</option>
                            <option value="Civil" <%= "Civil".equals(filterDepartment) ? "selected" : "" %>>Civil</option>
                            <option value="All Departments" <%= "All Departments".equals(filterDepartment) ? "selected" : "" %>>All Departments</option>
                        </select>
                    </div>
                </div>
                
                <div class="form-row">
                    <div class="form-group">
                        <label for="dateFrom">Date From</label>
                        <input type="date" id="dateFrom" name="dateFrom" value="<%= filterDateFrom != null ? filterDateFrom : "" %>">
                    </div>
                    
                    <div class="form-group">
                        <label for="dateTo">Date To</label>
                        <input type="date" id="dateTo" name="dateTo" value="<%= filterDateTo != null ? filterDateTo : "" %>">
                    </div>
                    
                    <div class="form-group" style="display: flex; align-items: flex-end; gap: 10px;">
                        <button type="submit" class="btn btn-primary">Search</button>
                        <a href="events.jsp" class="btn btn-secondary">Clear</a>
                    </div>
                </div>
            </form>
        </div>

        <!-- Upcoming Events Section -->
        <div class="events-section">
            <h2>Upcoming Events</h2>

            <% if (upcomingEvents == null || upcomingEvents.isEmpty()) { %>
                <p class="no-data">No events found matching your criteria.</p>
            <% } else { %>
                <div class="events-grid">
                    <% for (Event event : upcomingEvents) { %>
                        <div class="event-card">
                            <div class="event-header">
                                <h3><%= event.getTitle() %></h3>
                                <span class="badge category-<%= event.getCategory().toLowerCase() %>">
                                    <%= event.getCategory() %>
                                </span>
                            </div>

                            <div class="event-details">
                                <p><strong>Date:</strong> <%= event.getEventDate() %></p>
                                <p><strong>Time:</strong> <%= event.getEventTime() %></p>
                                <p><strong>Venue:</strong> <%= event.getVenue() %></p>
                                <p><strong>Department:</strong> <%= event.getDepartment() %></p>
                                <p><strong>Description:</strong> <%= event.getDescription() %></p>

                                <div class="capacity-info">
                                    <span class="participants">
                                        <%= event.getCurrentParticipants() %> / <%= event.getMaxParticipants() %> registered
                                    </span>
                                    <%
                                        int available = event.getMaxParticipants() - event.getCurrentParticipants();
                                        if (available <= 0) {
                                    %>
                                        <span class="capacity-full">(Capacity Full)</span>
                                    <% } else { %>
                                        <span class="capacity-available">(<%= available %> seats available)</span>
                                    <% } %>
                                </div>
                            </div>

                            <div class="event-actions">
                                <% if (registeredEventIds.contains(event.getEventId())) { %>
                                    <form action="${pageContext.request.contextPath}/EventServlet" method="post" style="display:inline;">
                                        <input type="hidden" name="action" value="unregister">
                                        <input type="hidden" name="eventId" value="<%= event.getEventId() %>">
                                        <button type="submit" class="btn btn-danger">Unregister</button>
                                    </form>
                                    <span class="registered-badge">✓ Registered</span>
                                <% } else if (event.getCurrentParticipants() >= event.getMaxParticipants()) { %>
                                    <button class="btn btn-disabled" disabled>Capacity Full</button>
                                <% } else { %>
                                    <form action="${pageContext.request.contextPath}/EventServlet" method="post" style="display:inline;">
                                        <input type="hidden" name="action" value="register">
                                        <input type="hidden" name="eventId" value="<%= event.getEventId() %>">
                                        <button type="submit" class="btn btn-primary">Register</button>
                                    </form>
                                <% } %>
                            </div>
                        </div>
                    <% } %>
                </div>
            <% } %>
        </div>

        <!-- My Registrations Section -->
        <div class="registrations-section" style="margin-top: 40px;">
            <h2>My Registered Events</h2>

            <% if (myRegistrations == null || myRegistrations.isEmpty()) { %>
                <p class="no-data">You haven't registered for any events yet.</p>
            <% } else { %>
                <table class="data-table">
                    <thead>
                        <tr>
                            <th>Event Title</th>
                            <th>Date</th>
                            <th>Time</th>
                            <th>Venue</th>
                            <th>Status</th>
                            <th>Registered On</th>
                        </tr>
                    </thead>
                    <tbody>
                        <% for (EventRegistration reg : myRegistrations) { 
                               Event event = eventDAO.getEventById(reg.getEventId());
                        %>
                            <tr>
                                <td><%= event != null ? event.getTitle() : "N/A" %></td>
                                <td><%= event != null ? event.getEventDate() : "N/A" %></td>
                                <td><%= event != null ? event.getEventTime() : "N/A" %></td>
                                <td><%= event != null ? event.getVenue() : "N/A" %></td>
                                <td><span class="badge status-<%= reg.getStatus().toLowerCase() %>"><%= reg.getStatus() %></span></td>
                                <td><%= reg.getRegistrationDate() %></td>
                            </tr>
                        <% } %>
                    </tbody>
                </table>
            <% } %>
        </div>
    </div>

    <%@ include file="footer.jsp" %>
</body>
</html>