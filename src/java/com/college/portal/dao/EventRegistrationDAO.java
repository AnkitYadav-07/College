package com.college.portal.dao;

import com.college.portal.model.EventRegistration;
import com.college.portal.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EventRegistrationDAO {

    /** Register a student for an event (transaction-safe) */
    public boolean registerForEvent(int eventId, int userId) {

        String insertQuery = "INSERT INTO event_registrations (event_id, user_id, status, registration_date) "
                + "VALUES (?, ?, 'registered', CURRENT_TIMESTAMP)";

        String updateQuery = "UPDATE events SET current_participants = COALESCE(current_participants,0) + 1 "
                + "WHERE event_id = ?";

        try (Connection conn = DatabaseConnection.getConnection()) {

            conn.setAutoCommit(false);

            try (PreparedStatement insertStmt = conn.prepareStatement(insertQuery)) {
                insertStmt.setInt(1, eventId);
                insertStmt.setInt(2, userId);
                if (insertStmt.executeUpdate() <= 0) {
                    conn.rollback();
                    return false;
                }
            }

            try (PreparedStatement updateStmt = conn.prepareStatement(updateQuery)) {
                updateStmt.setInt(1, eventId);
                updateStmt.executeUpdate();
            }

            conn.commit();
            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }


    /** Unregister a student */
    public boolean unregisterFromEvent(int eventId, int userId) {

        String deleteQuery = "DELETE FROM event_registrations WHERE event_id = ? AND user_id = ?";
        String updateQuery = "UPDATE events SET current_participants = GREATEST(COALESCE(current_participants,0)-1,0) "
                + "WHERE event_id = ?";

        try (Connection conn = DatabaseConnection.getConnection()) {

            conn.setAutoCommit(false);

            try (PreparedStatement deleteStmt = conn.prepareStatement(deleteQuery)) {
                deleteStmt.setInt(1, eventId);
                deleteStmt.setInt(2, userId);

                if (deleteStmt.executeUpdate() <= 0) {
                    conn.rollback();
                    return false;
                }
            }

            try (PreparedStatement updateStmt = conn.prepareStatement(updateQuery)) {
                updateStmt.setInt(1, eventId);
                updateStmt.executeUpdate();
            }

            conn.commit();
            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }


    /** Check if student is registered */
    public boolean isRegistered(int eventId, int userId) {

        String query = "SELECT 1 FROM event_registrations WHERE event_id = ? AND user_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, eventId);
            stmt.setInt(2, userId);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }


    /** Admin: Get all event registrations */
    public List<EventRegistration> getEventRegistrations(int eventId) {

        List<EventRegistration> regs = new ArrayList<>();

        String query =
                "SELECT er.registration_id, er.event_id, er.user_id, er.registration_date, er.status, "
                        + "u.fullname AS student_name, u.email AS student_email, "
                        + "e.title AS event_title "
                        + "FROM event_registrations er "
                        + "JOIN users u ON er.user_id = u.user_id "
                        + "JOIN events e ON er.event_id = e.event_id "
                        + "WHERE er.event_id = ? "
                        + "ORDER BY er.registration_date DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, eventId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    EventRegistration r = new EventRegistration();
                    r.setRegistrationId(rs.getInt("registration_id"));
                    r.setEventId(rs.getInt("event_id"));
                    r.setUserId(rs.getInt("user_id"));
                    r.setRegistrationDate(rs.getTimestamp("registration_date"));
                    r.setStatus(rs.getString("status"));
                    r.setStudentName(rs.getString("student_name"));
                    r.setStudentEmail(rs.getString("student_email"));
                    r.setEventTitle(rs.getString("event_title"));
                    regs.add(r);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return regs;
    }


    /** Student: Get user's registered events */
    public List<EventRegistration> getStudentRegistrations(int userId) {

        List<EventRegistration> regs = new ArrayList<>();

        String query =
                "SELECT er.registration_id, er.event_id, er.user_id, er.registration_date, er.status, "
                        + "e.title AS event_title, e.event_date, e.event_time, e.venue, e.category "
                        + "FROM event_registrations er "
                        + "JOIN events e ON er.event_id = e.event_id "
                        + "WHERE er.user_id = ? AND er.status != 'cancelled' "
                        + "ORDER BY e.event_date ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, userId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    EventRegistration r = new EventRegistration();
                    r.setRegistrationId(rs.getInt("registration_id"));
                    r.setEventId(rs.getInt("event_id"));
                    r.setUserId(rs.getInt("user_id"));
                    r.setRegistrationDate(rs.getTimestamp("registration_date"));
                    r.setStatus(rs.getString("status"));
                    r.setEventTitle(rs.getString("event_title"));
                    regs.add(r);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return regs;
    }


    /** Mark attendance */
    public boolean markAttendance(int registrationId) {

        String query = "UPDATE event_registrations SET status = 'attended' WHERE registration_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, registrationId);
            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }


    /** Cancel registration */
    public boolean cancelRegistration(int registrationId) {

        String query = "UPDATE event_registrations SET status = 'cancelled' WHERE registration_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, registrationId);
            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }


    /** Count active registrations */
    public int getRegistrationCount(int eventId) {

        String query = "SELECT COUNT(*) AS cnt FROM event_registrations "
                + "WHERE event_id = ? AND status != 'cancelled'";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, eventId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return rs.getInt("cnt");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0;
    }
}