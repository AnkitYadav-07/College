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

/**
 * AuthFilter ensures users are authenticated and have proper role access.
 */
@WebFilter(filterName = "AuthFilter", 
           urlPatterns = {"/admin/*", "/faculty/*", "/student/*"},
           dispatcherTypes = {javax.servlet.DispatcherType.REQUEST})
public class AuthFilter implements Filter {
    
    private FilterConfig filterConfig = null;
    
    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        this.filterConfig = filterConfig;
    }
    
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        
        HttpSession session = httpRequest.getSession(false);
        
        // Extract the requested role from URL path
        String requestURI = httpRequest.getRequestURI();
        String requestedRole = extractRole(requestURI);
        
        // Check if user is logged in
        if (session == null || session.getAttribute("user") == null) {
            httpResponse.sendRedirect(httpRequest.getContextPath() + "/login.jsp");
            return;
        }
        
        // Get user's role from session
        String userRole = (String) session.getAttribute("role");
        
        // Check if user has the correct role for this section
        if (userRole == null || !userRole.equals(requestedRole)) {
            httpResponse.sendError(HttpServletResponse.SC_FORBIDDEN, 
                    "You do not have permission to access this section.");
            return;
        }
        
        // User is authenticated and has correct role, continue
        chain.doFilter(request, response);
    }
    
    @Override
    public void destroy() {
        this.filterConfig = null;
    }
    
    /**
     * Extract role from URI path
     * Examples: /admin/dashboard.jsp -> "admin", /student/events.jsp -> "student"
     */
    private String extractRole(String uri) {
        if (uri.contains("/admin/")) {
            return "admin";
        } else if (uri.contains("/faculty/")) {
            return "faculty";
        } else if (uri.contains("/student/")) {
            return "student";
        }
        return null;
    }
}