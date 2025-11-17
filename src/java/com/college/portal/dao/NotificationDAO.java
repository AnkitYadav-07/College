package com.college.portal.dao;

import com.college.portal.model.Notification;
import com.college.portal.util.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class NotificationDAO {
    
    /**
     * Save notification to database
     */
    public boolean saveNotification(Notification notification) {
        String query = "INSERT INTO notifications (userid, message, type, isread, createdat) " +
                       "VALUES (?, ?, ?, ?, NOW())";
        
        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, notification.getUserId());
            stmt.setString(2, notification.getMessage());
            stmt.setString(3, notification.getType());
            stmt.setBoolean(4, notification.isRead());
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Get unread notifications for a user
     */
    public List<Notification> getUnreadNotifications(int userId) {
        List<Notification> notifications = new ArrayList<>();
        String query = "SELECT * FROM notifications WHERE userid = ? AND isread = 0 " +
                       "ORDER BY createdat DESC LIMIT 10";
        
        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                Notification notif = new Notification();
                notif.setNotificationId(rs.getInt("notificationid"));
                notif.setUserId(rs.getInt("userid"));
                notif.setMessage(rs.getString("message"));
                notif.setType(rs.getString("type"));
                notif.setRead(rs.getBoolean("isread"));
                notif.setCreatedAt(rs.getTimestamp("createdat"));
                notifications.add(notif);
            }
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return notifications;
    }
    
    /**
     * Mark notification as read
     */
    public boolean markAsRead(int notificationId) {
        String query = "UPDATE notifications SET isread = 1 WHERE notificationid = ?";
        
        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, notificationId);
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
