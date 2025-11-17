<%@ page contentType="text/html" pageEncoding="UTF-8"%>
<header>
    <nav class="navbar">
        <div class="container">
            <div class="logo">
                <h2>College Portal - Student</h2>
            </div>
            <ul class="nav-menu">
                <li><a href="dashboard.jsp">Dashboard</a></li>
                <li><a href="events.jsp">Events</a></li>
                <li><a href="news.jsp">News</a></li>
                <li><a href="profile.jsp">Profile</a></li>
                <li><a href="${pageContext.request.contextPath}/LogoutServlet">Logout</a></li>
            </ul>
        </div>
    </nav>
</header>
