package com.college.portal.util;

import javax.servlet.http.HttpSession;

public class SessionValidator {
    
    public static boolean isLoggedIn(HttpSession session) {
        return session != null && session.getAttribute("user") != null;
    }
    
    public static boolean hasRole(HttpSession session, String requiredRole) {
        if (!isLoggedIn(session)) {
            return false;
        }
        String userRole = (String) session.getAttribute("role");
        return requiredRole.equals(userRole);
    }
    
    public static int getUserId(HttpSession session) {
        if (!isLoggedIn(session)) {
            return -1;
        }
        return (Integer) session.getAttribute("userId");
    }
    
    public static String getUsername(HttpSession session) {
        if (!isLoggedIn(session)) {
            return null;
        }
        return (String) session.getAttribute("username");
    }
    
    public static String getRole(HttpSession session) {
        if (!isLoggedIn(session)) {
            return null;
        }
        return (String) session.getAttribute("role");
    }
}
