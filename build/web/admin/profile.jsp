<%@ page contentType="text/html" pageEncoding="UTF-8"%>
<%@ page import="com.college.portal.model.*" %>
<%
    if (session.getAttribute("user") == null || !"admin".equals(session.getAttribute("role"))) {
        response.sendRedirect("../login.jsp");
        return;
    }
    User user = (User) session.getAttribute("user");
%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Profile - Admin</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/admin.css">
</head>
<body>
    <%@ include file="header.jsp" %>

    <div class="container main-content">
        <h1>Admin Profile</h1>

        <% if (request.getParameter("success") != null) { %>
            <div class="alert alert-success"><%= request.getParameter("success") %></div>
        <% } else if (request.getParameter("error") != null) { %>
            <div class="alert alert-error"><%= request.getParameter("error") %></div>
        <% } %>

        <div class="profile-card">
            <h3>Administrator Information</h3>
            <form action="${pageContext.request.contextPath}/ProfileServlet" method="post" class="form-container">
                <input type="hidden" name="action" value="update">

                <div class="form-group">
                    <label>Username:</label>
                    <input type="text" value="<%= user.getUsername() %>" disabled>
                    <small>Username cannot be changed</small>
                </div>

                <div class="form-group">
                    <label for="fullName">Full Name:</label>
                    <input type="text" id="fullName" name="fullName" value="<%= user.getFullName() %>" required>
                </div>

                <div class="form-group">
                    <label for="email">Email:</label>
                    <input type="email" id="email" name="email" value="<%= user.getEmail() %>" required>
                </div>

                <div class="form-group">
                    <label for="phone">Phone:</label>
                    <input type="tel" id="phone" name="phone" value="<%= user.getPhone() %>" required minlength="10">
                </div>

                <div class="form-group">
                    <label>Role:</label>
                    <input type="text" value="<%= user.getRole() %>" disabled>
                </div>

                <div class="form-group">
                    <label for="department">Department:</label>
                    <select id="department" name="department" required>
                        <option value="">Select Department</option>
                        <option value="Computer Science" <%= "Computer Science".equals(user.getDepartment()) ? "selected" : "" %>>Computer Science</option>
                        <option value="Electronics" <%= "Electronics".equals(user.getDepartment()) ? "selected" : "" %>>Electronics</option>
                        <option value="Mechanical" <%= "Mechanical".equals(user.getDepartment()) ? "selected" : "" %>>Mechanical</option>
                        <option value="Civil" <%= "Civil".equals(user.getDepartment()) ? "selected" : "" %>>Civil</option>
                        <option value="All Departments" <%= "All Departments".equals(user.getDepartment()) ? "selected" : "" %>>All Departments</option>
                    </select>
                </div>

                <div class="form-actions">
                    <button type="submit" class="btn btn-primary">Update Profile</button>
                </div>
            </form>
        </div>

        <div class="profile-card" style="margin-top: 30px;">
            <h3>Change Password</h3>
            <form action="${pageContext.request.contextPath}/ProfileServlet" method="post" class="form-container">
                <input type="hidden" name="action" value="changePassword">

                <div class="form-group">
                    <label for="currentPassword">Current Password:</label>
                    <input type="password" id="currentPassword" name="currentPassword" required>
                </div>

                <div class="form-group">
                    <label for="newPassword">New Password:</label>
                    <input type="password" id="newPassword" name="newPassword" required minlength="6">
                </div>

                <div class="form-group">
                    <label for="confirmPassword">Confirm New Password:</label>
                    <input type="password" id="confirmPassword" name="confirmPassword" required minlength="6">
                </div>

                <div class="form-actions">
                    <button type="submit" class="btn btn-primary">Change Password</button>
                </div>
            </form>
        </div>
    </div>

    <%@ include file="footer.jsp" %>
</body>
</html>