<%@ page contentType="text/html" pageEncoding="UTF-8"%>
<%
    if (session.getAttribute("user") == null || !"faculty".equals(session.getAttribute("role"))) {
        response.sendRedirect("../login.jsp");
        return;
    }
%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Create News</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/faculty.css">
</head>
<body>
    <jsp:include page="header.jsp" />

    <div class="container main-content">
        <h1>Create News/Announcement</h1>

        <% if (request.getParameter("error") != null) { %>
            <div class="alert alert-error"><%= request.getParameter("error") %></div>
        <% } %>

        <form action="${pageContext.request.contextPath}/NewsServlet" method="post" class="form-container">
            <input type="hidden" name="action" value="create">

            <div class="form-group">
                <label for="title">News Title *</label>
                <input type="text" id="title" name="title" required>
            </div>

            <div class="form-group">
                <label for="content">Content *</label>
                <textarea id="content" name="content" rows="8" required></textarea>
            </div>

            <div class="form-row">
                <div class="form-group">
                    <label for="category">Category *</label>
                    <select id="category" name="category" required>
                        <option value="">Select Category</option>
                        <option value="Academic">Academic</option>
                        <option value="General">General</option>
                        <option value="Placement">Placement</option>
                        <option value="Exam">Exam</option>
                        <option value="Holiday">Holiday</option>
                    </select>
                </div>

                <div class="form-group">
                    <label for="department">Department *</label>
                    <select id="department" name="department" required>
                        <option value="">Select Department</option>
                        <option value="Computer Science">Computer Science</option>
                        <option value="Electronics">Electronics</option>
                        <option value="Mechanical">Mechanical</option>
                        <option value="Civil">Civil</option>
                        <option value="All Departments">All Departments</option>
                    </select>
                </div>
            </div>

            <div class="form-group">
                <label for="priority">Priority *</label>
                <select id="priority" name="priority" required>
                    <option value="">Select Priority</option>
                    <option value="low">Low</option>
                    <option value="medium">Medium</option>
                    <option value="high">High</option>
                </select>
            </div>

            <div class="form-actions">
                <button type="submit" class="btn btn-primary">Publish News</button>
                <a href="manage-news.jsp" class="btn btn-secondary">Cancel</a>
            </div>
        </form>
    </div>
</body>
</html>
