<%@ page contentType="text/html;charset=UTF-8" %>
<%@ page import="com.college.portal.dao.*, com.college.portal.model.*, java.util.*" %>

<%
    String role = (String) session.getAttribute("role");
    if (role == null || !"admin".equals(role)) {
        response.sendRedirect("../login.jsp");
        return;
    }

    int eventId = Integer.parseInt(request.getParameter("eventId"));

    EventDAO eventDAO = new EventDAO();
    UserDAO userDAO = new UserDAO();

    Event event = eventDAO.getEventById(eventId);
    List<User> users = eventDAO.getRegisteredUsers(eventId); 
%>

<!DOCTYPE html>
<html>
<head>
    <title>Event Registrations</title>
    <link rel="stylesheet" href="<%=request.getContextPath()%>/assets/css/style.css">
</head>
<style>
    /* ================================
   REGISTRATION PAGE STYLING
================================ */

/* Page container */
.container {
    max-width: 900px;
    margin: 30px auto;
    background: #ffffff;
    padding: 25px;
    border-radius: 12px;
    box-shadow: 0 2px 12px rgba(0,0,0,0.12);
}

/* Title */
.container h2 {
    font-size: 26px;
    margin-bottom: 18px;
    font-weight: 600;
    display: flex;
    align-items: center;
    gap: 10px;
}

/* Table Styling */
table {
    width: 100%;
    border-collapse: collapse;
    margin-top: 20px;
}

thead th {
    background: #007bff;
    color: white;
    padding: 12px;
    text-align: center;
    font-size: 15px;
}

tbody td {
    padding: 12px;
    font-size: 14px;
    text-align: center;
    border-bottom: 1px solid #e4e4e4;
}

/* Hover Row */
tbody tr:hover {
    background: #f5f9ff;
}

/* No data */
.container p {
    font-size: 16px;
    padding: 15px;
    background: #fff7c2;
    border-left: 4px solid #ffcc00;
    border-radius: 6px;
    color: #333;
}

/* Back Button */
.btn-primary {
    background: #007bff;
    padding: 8px 18px;
    border-radius: 6px;
    color: white;
    text-decoration: none;
    font-size: 14px;
    margin-top: 18px;
    display: inline-block;
    transition: 0.2s;
}

.btn-primary:hover {
    transform: scale(1.05);
    background: #0069d9;
}
</style>
<body>
<div class="container">
    <h2>Registrations for: <%=event.getTitle()%></h2>

    <% if (users == null || users.isEmpty()) { %>
        <p>No students have registered yet.</p>
    <% } else { %>

    <table>
        <thead>
        <tr>
            <th>Student ID</th>
            <th>Name</th>
            <th>Email</th>
            <th>Department</th>
        </tr>
        </thead>

        <tbody>
        <% for (User u : users) { %>
            <tr>
                <td><%=u.getUserId()%></td>
                <td><%=u.getFullName()%></td>
                <td><%=u.getEmail()%></td>
                <td><%=u.getDepartment()%></td>
            </tr>
        <% } %>
        </tbody>
    </table>

    <% } %>

    <a href="manage-events.jsp" class="btn btn-primary">Back</a>
</div>
</body>
</html>