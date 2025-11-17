<%@ page contentType="text/html" pageEncoding="UTF-8" %>
<footer class="site-footer">
    <div class="footer-container">
        <div class="footer-left">
            <h4>College Event & News Portal</h4>
            <p>Administrative Portal - Managing campus events and announcements effectively.</p>
        </div>

        <div class="footer-center">
            <ul class="footer-links">
                <li><a href="${pageContext.request.contextPath}/admin/dashboard.jsp">Dashboard</a></li>
                <li><a href="${pageContext.request.contextPath}/admin/manage-users.jsp">Users</a></li>
                <li><a href="${pageContext.request.contextPath}/admin/manage-events.jsp">Events</a></li>
                <li><a href="${pageContext.request.contextPath}/admin/manage-news.jsp">News</a></li>
            </ul>
        </div>

        <div class="footer-right">
            <h4>Admin Support</h4>
            <p>Email: admin@collegeportal.edu.in</p>
            <p>Phone: +91 98765 43210</p>
        </div>
    </div>

    <div class="footer-bottom">
        <p>&copy; <%= java.time.Year.now() %> College Event & News Portal. All Rights Reserved.</p>
    </div>
</footer>

<script src="${pageContext.request.contextPath}/js/script.js"></script>