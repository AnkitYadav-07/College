<%@ page contentType="text/html" pageEncoding="UTF-8"%>
<%@ page import="com.college.portal.dao.*, com.college.portal.model.*, java.util.*" %>
<%
    if (session.getAttribute("user") == null || !"student".equals(session.getAttribute("role"))) {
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
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Past Events - Student Portal</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/student.css">
</head>
<body>
    <%@ include file="header.jsp" %>
    
    <div class="container main-content">
        <h1>Past Events</h1>
        <p class="subtitle">Events that have already occurred</p>
        
        <div class="events-section">
            <% if (archivedEvents.isEmpty()) { %>
                <p class="no-data">No past events available.</p>
            <% } else { %>
                <p class="stats">Total Past Events: <strong><%= archivedEvents.size() %></strong></p>
                
                <div class="events-grid">
                    <% for (Event event : archivedEvents) { %>
                        <div class="event-card archived">
                            <div class="event-header">
                                <h3><%= event.getTitle() %></h3>
                                <span class="badge badge-archived">Archived</span>
                            </div>
                            
                            <div class="event-details">
                                <p><strong>Date:</strong> <%= event.getEventDate() %></p>
                                <p><strong>Time:</strong> <%= event.getEventTime() %></p>
                                <p><strong>Venue:</strong> <%= event.getVenue() %></p>
                                <p><strong>Category:</strong> <span class="badge category-<%= event.getCategory().toLowerCase() %>"><%= event.getCategory() %></span></p>
                                <p><strong>Department:</strong> <%= event.getDepartment() %></p>
                                <p><strong>Description:</strong> <%= event.getDescription() %></p>
                                
                                <div class="capacity-info">
                                    <span class="participants"><%= event.getCurrentParticipants() %> students attended</span>
                                </div>
                            </div>
                        </div>
                    <% } %>
                </div>
            <% } %>
        </div>
    </div>
    
    <%@ include file="footer.jsp" %>
</body>
</html>