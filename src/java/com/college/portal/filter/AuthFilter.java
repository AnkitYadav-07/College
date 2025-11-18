package com.college.portal.filter;

import java.io.IOException;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebFilter(filterName = "AuthFilter",
        urlPatterns = {"/admin/*", "/faculty/*", "/student/*"})
public class AuthFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) throws ServletException { }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;

        HttpSession session = req.getSession(false);
        String requestURI = req.getRequestURI();

        // User not logged in?
        if (session == null || session.getAttribute("user") == null) {
            res.sendRedirect(req.getContextPath() + "/login.jsp");
            return;
        }

        String userRole = ((String) session.getAttribute("role")).toLowerCase();  
        String requestedRole = extractRole(requestURI);

        // ALLOW ADMINS FULL ACCESS
        if (userRole.equals("admin")) {
            chain.doFilter(request, response);
            return;
        }

        // Allow faculty to access admin news pages
        if (userRole.equals("faculty") && requestURI.contains("/admin/manage-news.jsp")) {
            chain.doFilter(request, response);
            return;
        }

        // Normal role check
        if (!userRole.equals(requestedRole)) {
            res.sendRedirect(req.getContextPath() + "/error.jsp");
            return;
        }

        chain.doFilter(request, response);
    }

    @Override
    public void destroy() { }

    private String extractRole(String uri) {
        if (uri.contains("/admin/")) return "admin";
        if (uri.contains("/faculty/")) return "faculty";
        if (uri.contains("/student/")) return "student";
        return null;
    }
}
