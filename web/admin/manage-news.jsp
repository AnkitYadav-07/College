<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ page import="com.college.portal.dao.NewsDAO, com.college.portal.model.News, java.util.List" %>

<%
    // Role check
    String role = (String) session.getAttribute("role");
    if (role == null || (!role.equals("admin") && !role.equals("faculty"))) {
        response.sendRedirect("../login.jsp");
        return;
    }

    NewsDAO newsDAO = new NewsDAO();
    List<News> newsList = newsDAO.getActiveNews(); // Show only active news
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Manage News</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
    <style>
        body {
            background: #f4f6f8;
            font-family: 'Segoe UI', sans-serif;
        }
        .container {
            max-width: 1100px;
            margin: 30px auto;
            background: #fff;
            border-radius: 12px;
            padding: 25px;
            box-shadow: 0 0 10px rgba(0,0,0,0.1);
        }
        h2 {
            color: #333;
            text-align: center;
            margin-bottom: 20px;
        }
        table {
            width: 100%;
            border-collapse: collapse;
            margin-top: 15px;
        }
        th, td {
            padding: 12px;
            border-bottom: 1px solid #ddd;
            text-align: center;
        }
        th {
            background: #007BFF;
            color: #fff;
        }
        tr:hover {
            background-color: #f9f9f9;
        }
        .btn {
            padding: 6px 10px;
            border-radius: 6px;
            text-decoration: none;
            font-size: 13px;
            margin: 2px;
        }
        .btn-warning { background: #ffc107; color: black; }
        .btn-danger { background: #dc3545; color: white; }
        .alert {
            padding: 12px;
            margin: 10px 0;
            border-radius: 6px;
            text-align: center;
        }
        .success { background: #d4edda; color: #155724; }
        .error { background: #f8d7da; color: #721c24; }
    </style>
</head>

<body>
<div class="container">
    <h2><i class="fa-solid fa-newspaper"></i> Manage News</h2>

    <!-- Show success/error messages -->
    <c:if test="${not empty param.success}">
        <div class="alert success">${param.success}</div>
    </c:if>
    <c:if test="${not empty param.error}">
        <div class="alert error">${param.error}</div>
    </c:if>

    <table>
        <thead>
            <tr>
                <th>News ID</th>
                <th>Title</th>
                <th>Category</th>
                <th>Department</th>
                <th>Priority</th>
                <th>Created At</th>
                <th>Actions</th>
            </tr>
        </thead>
        <tbody>
        <%
            if (newsList == null || newsList.isEmpty()) {
        %>
            <tr><td colspan="7">No active news available.</td></tr>
        <%
            } else {
                for (News news : newsList) {
        %>
            <tr>
                <td><%= news.getNewsId() %></td>
                <td><%= news.getTitle() %></td>
                <td><%= news.getCategory() %></td>
                <td><%= news.getDepartment() %></td>
                <td><%= news.getPriority() %></td>
                <td><%= news.getCreatedAt() %></td>
                <td>
                    <!-- Archive Button -->
                    <form action="${pageContext.request.contextPath}/NewsServlet" method="post" style="display:inline;">
                        <input type="hidden" name="action" value="archive">
                        <input type="hidden" name="newsId" value="<%= news.getNewsId() %>">
                        <button type="submit" class="btn btn-warning">
                            <i class="fa fa-box-archive"></i> Archive
                        </button>
                    </form>

                    <!-- Delete Button -->
                    <form action="${pageContext.request.contextPath}/NewsServlet" method="post" style="display:inline;">
                        <input type="hidden" name="action" value="delete">
                        <input type="hidden" name="newsId" value="<%= news.getNewsId() %>">
                        <button type="submit" class="btn btn-danger"
                                onclick="return confirm('Are you sure you want to delete this news?');">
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