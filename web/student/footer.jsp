<%@ page contentType="text/html" pageEncoding="UTF-8" %>
<footer class="site-footer">
    <div class="footer-container">
        <div class="footer-left">
            <h4>College Event & News Portal</h4>
            <p>Your one-stop destination to stay updated with campus events, news, and announcements.</p>
        </div>

        <div class="footer-center">
            <ul class="footer-links">
                <li><a href="${pageContext.request.contextPath}/student/dashboard.jsp">Dashboard</a></li>
                <li><a href="${pageContext.request.contextPath}/student/events.jsp">Events</a></li>
                <li><a href="${pageContext.request.contextPath}/student/news.jsp">News</a></li>
                <li><a href="${pageContext.request.contextPath}/logout.jsp">Logout</a></li>
            </ul>
        </div>

        <div class="footer-right">
            <h4>Contact Us</h4>
            <p>Email: support@collegeportal.edu.in</p>
            <p>Phone: +91 98765 43210</p>
        </div>
    </div>

    <div class="footer-bottom">
        <p>&copy; <%= java.time.Year.now() %> College Event & News Portal. All Rights Reserved.</p>
    </div>
</footer>

<!-- Optional: Add your JS files here -->
<script src="${pageContext.request.contextPath}/js/main.js"></script>