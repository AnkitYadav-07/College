<%@ page contentType="text/html;charset=UTF-8" %>
<%@ page import="com.college.portal.dao.*, com.college.portal.model.*" %>

<%
    String role = (String) session.getAttribute("role");
    if (role == null || !"admin".equals(role)) {
        response.sendRedirect("../login.jsp");
        return;
    }

    int eventId = Integer.parseInt(request.getParameter("eventId"));
    EventDAO dao = new EventDAO();
    Event event = dao.getEventById(eventId);
%>

<!DOCTYPE html>
<html>
<head>
    <title>Edit Event</title>
    <link rel="stylesheet" href="<%=request.getContextPath()%>/assets/css/style.css">
</head>
<style>/* ================================
   GLOBAL RESET
================================ */
* {
    margin: 0;
    padding: 0;
    box-sizing: border-box;
    font-family: "Segoe UI", sans-serif;
}

body {
    background: #f4f6f8;
    color: #333;
}

/* ================================
   MAIN CONTAINER (White Box)
================================ */
.container {
    max-width: 1200px;
    margin: 30px auto;
    background: #fff;
    padding: 25px;
    border-radius: 12px;
    box-shadow: 0 2px 12px rgba(0,0,0,0.1);
}

/* ================================
   HEADINGS
================================ */
h2 {
    font-size: 26px;
    margin-bottom: 15px;
    display: flex;
    align-items: center;
    gap: 10px;
}

h2 i {
    color: #007bff;
}

/* ================================
   TABLE STYLING
================================ */
table {
    width: 100%;
    border-collapse: collapse;
    margin-top: 20px;
}

th {
    background: #007bff;
    color: white;
    padding: 12px;
    text-align: center;
    font-size: 15px;
}

td {
    padding: 12px;
    border-bottom: 1px solid #ddd;
    text-align: center;
    font-size: 14px;
}

tr:hover {
    background: #f8f9ff;
}

/* ================================
   BUTTONS
================================ */
.btn {
    padding: 7px 12px;
    border-radius: 6px;
    color: white;
    text-decoration: none;
    font-size: 13px;
    cursor: pointer;
    border: none;
    display: inline-flex;
    align-items: center;
    gap: 6px;
}

.btn i { font-size: 13px; }

/* BUTTON COLORS */
.btn-edit      { background: #007bff; }
.btn-info      { background: #17a2b8; }
.btn-warning   { background: #ffc107; color: black; }
.btn-danger    { background: #dc3545; }
.btn-success   { background: #28a745; }
.btn-primary   { background: #007bff; }

/* Hover Effects */
.btn:hover {
    opacity: 0.85;
    transform: scale(1.03);
    transition: 0.2s;
}

/* ================================
   ALERT MESSAGES
================================ */
.alert {
    padding: 12px;
    border-radius: 6px;
    text-align: center;
    margin-bottom: 12px;
    font-size: 15px;
}

.alert.success {
    background: #d4edda;
    color: #155724;
}

.alert.error {
    background: #f8d7da;
    color: #721c24;
}

/* ================================
   FORM STYLING (Edit Event, Create Event)
================================ */
form {
    margin-top: 20px;
    display: flex;
    flex-direction: column;
    gap: 15px;
}

label {
    font-weight: bold;
    font-size: 14px;
}

input, textarea, select {
    padding: 10px;
    font-size: 15px;
    border-radius: 6px;
    border: 1px solid #bbb;
    width: 100%;
}

textarea {
    height: 120px;
    resize: vertical;
}

/* FORM BUTTONS */
form .btn {
    width: fit-content;
}

/* ================================
   MODAL FOR MISSING PAGES
================================ */
#missingModal {
    position: fixed;
    inset: 0;
    display: none;
    background: rgba(0,0,0,0.55);
    justify-content: center;
    align-items: flex-start;
    padding-top: 100px;
}

#missingModal .modal-box {
    width: 500px;
    background: white;
    padding: 20px;
    border-radius: 10px;
    animation: fadeIn 0.25s ease;
}

@keyframes fadeIn {
    from { opacity: 0; transform: translateY(-20px); }
    to   { opacity: 1; transform: translateY(0); }
}

#missingClose {
    background: #007bff;
}

/* ================================
   EXTRA SPACING FOR ADMIN PAGES
================================ */
.actions-cell {
    display: flex;
    flex-wrap: wrap;
    gap: 6px;
    justify-content: center;
}
</style>
<body>

<div class="container">
    <h2>Edit Event</h2>

    <form action="<%=request.getContextPath()%>/EventServlet" method="post">
        <input type="hidden" name="action" value="update">
        <input type="hidden" name="eventId" value="<%=event.getEventId()%>">

        <label>Event Title</label>
        <input type="text" name="title" value="<%=event.getTitle()%>" required>

        <label>Date</label>
        <input type="date" name="date" value="<%=event.getEventDate()%>" required>

        <label>Time</label>
        <input type="time" name="time" value="<%=event.getEventTime()%>" required>

        <label>Venue</label>
        <input type="text" name="venue" value="<%=event.getVenue()%>" required>

        <label>Department</label>
        <input type="text" name="department" value="<%=event.getDepartment()%>" required>

        <label>Description</label>
        <textarea name="description" required><%=event.getDescription()%></textarea>

        <label>Max Participants</label>
        <input type="number" name="maxParticipants" value="<%=event.getMaxParticipants()%>" required>

        <button type="submit" class="btn btn-success">Save Changes</button>
        <a href="manage-events.jsp" class="btn btn-danger">Cancel</a>
    </form>

</div>

</body>
</html>