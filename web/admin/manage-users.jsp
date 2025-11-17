<%@ page contentType="text/html;charset=UTF-8" %>
<%@ page import="com.college.portal.dao.UserDAO, com.college.portal.model.User, java.util.List" %>

<%
    if (session.getAttribute("user") == null || !"admin".equals(session.getAttribute("role"))) {
        response.sendRedirect(request.getContextPath() + "/login.jsp");
        return;
    }

    UserDAO userDAO = new UserDAO();
    List<User> users = userDAO.getAllUsers();
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Manage Users</title>
    <link rel="stylesheet" href="<%=request.getContextPath()%>/css/style.css">
</head>
<body>
<jsp:include page="header.jsp" />

<div class="container">
    <h2>Manage Users</h2>

    <a href="create-user.jsp" class="btn btn-primary">Create User</a>

    <table class="data-table" style="width:100%; margin-top:15px;">
        <thead>
            <tr>
                <th>ID</th>
                <th>Full name</th>
                <th>Username</th>
                <th>Email</th>
                <th>Role</th>
                <th>Department</th>
                <th>Actions</th>
            </tr>
        </thead>
        <tbody>
        <%
            for (User u : users) {
        %>
            <tr>
                <td><%= u.getUserId() %></td>
                <td><%= u.getFullName() %></td>
                <td><%= u.getUsername() %></td>
                <td><%= u.getEmail() %></td>
                <td><%= u.getRole() %></td>
                <td><%= u.getDepartment() %></td>
                <td>
                    <a href="edit-user.jsp?userId=<%=u.getUserId()%>" class="btn btn-small">Edit</a>
                    <form action="<%=request.getContextPath()%>/UserServlet" method="post" style="display:inline;">
                        <input type="hidden" name="action" value="delete">
                        <input type="hidden" name="userId" value="<%=u.getUserId()%>">
                        <button class="btn btn-danger" onclick="return confirm('Delete user?')">Delete</button>
                    </form>
                </td>
            </tr>
        <%
            }
        %>
        </tbody>
    </table>
</div>

<jsp:include page="footer.jsp" />
</body>
</html>