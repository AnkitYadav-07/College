<%@ page contentType="text/html" pageEncoding="UTF-8"%>
<header>
    <nav class="navbar">
        <div class="container">
            <div class="logo">
                <h2>College Portal - Admin</h2>
            </div>
            <ul class="nav-menu">
                <li><a href="dashboard.jsp">Dashboard</a></li>
                <li><a href="manage-users.jsp">Users</a></li>
                <li><a href="manage-events.jsp">Events</a></li>
                <li><a href="manage-news.jsp">News</a></li>
                <li><a href="archived-events.jsp">Archives</a></li>
                <li><a href="${pageContext.request.contextPath}/LogoutServlet">Logout</a></li>
            </ul>
        </div>
    </nav>
</header>