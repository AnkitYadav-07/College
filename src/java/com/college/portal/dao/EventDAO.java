package com.college.portal.dao;

import com.college.portal.model.Event;
import com.college.portal.model.User;
import com.college.portal.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EventDAO {

    // ========================== CREATE EVENT ==========================
    public boolean createEvent(Event event) {
        String query = "INSERT INTO events (title, description, event_date, event_time, venue, category, department, "
                + "max_participants, created_by, organizer_id) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, event.getTitle());
            stmt.setString(2, event.getDescription());
            stmt.setDate(3, event.getEventDate());
            stmt.setTime(4, event.getEventTime());
            stmt.setString(5, event.getVenue());
            stmt.setString(6, event.getCategory());
            stmt.setString(7, event.getDepartment());
            stmt.setInt(8, event.getMaxParticipants());
            stmt.setInt(9, event.getCreatedBy());
            stmt.setInt(10, event.getOrganizerId());

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // ========================== READ EVENTS ==========================
    public List<Event> getAllEvents() {
        List<Event> events = new ArrayList<>();
        String query = "SELECT e.*, u.fullname AS organizer_name "
                + "FROM events e LEFT JOIN users u ON e.organizer_id = u.userid "
                + "ORDER BY e.event_date DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                events.add(extractEventFromResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return events;
    }

    public List<Event> getUpcomingEvents() {
        List<Event> events = new ArrayList<>();

        String query = "SELECT e.*, u.fullname AS organizer_name "
                + "FROM events e "
                + "LEFT JOIN users u ON e.organizer_id = u.userid "
                + "WHERE e.event_date >= CURDATE() AND e.status = 'upcoming' AND e.archived = FALSE "
                + "ORDER BY e.event_date ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                events.add(extractEventFromResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return events;
    }

    public Event getEventById(int eventId) {
        Event event = null;

        String query = "SELECT e.*, u.fullname AS organizer_name "
                + "FROM events e LEFT JOIN users u ON e.organizer_id = u.userid "
                + "WHERE e.event_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, eventId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    event = extractEventFromResultSet(rs);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return event;
    }

    // ========================== UPDATE EVENT ==========================
    public boolean updateEvent(Event event) {
        String query = "UPDATE events SET title = ?, description = ?, event_date = ?, event_time = ?, venue = ?, "
                + "category = ?, department = ?, max_participants = ?, status = ? "
                + "WHERE event_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, event.getTitle());
            stmt.setString(2, event.getDescription());
            stmt.setDate(3, event.getEventDate());
            stmt.setTime(4, event.getEventTime());
            stmt.setString(5, event.getVenue());
            stmt.setString(6, event.getCategory());
            stmt.setString(7, event.getDepartment());
            stmt.setInt(8, event.getMaxParticipants());
            stmt.setString(9, event.getStatus());
            stmt.setInt(10, event.getEventId());

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // ========================== DELETE EVENT ==========================
    public boolean deleteEvent(int eventId) {
        String query = "DELETE FROM events WHERE event_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, eventId);
            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // ========================== USER REGISTERED EVENTS ==========================
    public List<Event> getUserRegisteredEvents(int userId) {
        List<Event> events = new ArrayList<>();

        String query =
                "SELECT e.*, u.fullname AS organizer_name " +
                        "FROM events e " +
                        "JOIN event_registrations er ON e.event_id = er.event_id " +
                        "LEFT JOIN users u ON e.organizer_id = u.userid " +
                        "WHERE er.user_id = ? " +         // FIXED COLUMN
                        "ORDER BY e.event_date DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, userId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    events.add(extractEventFromResultSet(rs));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return events;
    }

    // ========================== ARCHIVE / UNARCHIVE ==========================
    public boolean archiveEvent(int eventId) {
        String query = "UPDATE events SET archived = TRUE WHERE event_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, eventId);
            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean unarchiveEvent(int eventId) {
        String query = "UPDATE events SET archived = FALSE WHERE event_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, eventId);
            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Event> getArchivedEvents() {
        List<Event> events = new ArrayList<>();

        String query = "SELECT e.*, u.fullname AS organizer_name "
                + "FROM events e LEFT JOIN users u ON e.organizer_id = u.userid "
                + "WHERE e.archived = TRUE ORDER BY e.event_date DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                events.add(extractEventFromResultSet(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return events;
    }

    public List<Event> getActiveEvents() {
        List<Event> events = new ArrayList<>();

        String query = "SELECT e.*, u.fullname AS organizer_name "
                + "FROM events e LEFT JOIN users u ON e.organizer_id = u.userid "
                + "WHERE e.archived = FALSE ORDER BY e.event_date DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                events.add(extractEventFromResultSet(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return events;
    }

    public boolean isEventArchived(int eventId) {
        String query = "SELECT archived FROM events WHERE event_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, eventId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return rs.getBoolean("archived");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    // ========================== SEARCH & FILTER ==========================
    public List<Event> searchEvents(String keyword, String category, String department, String dateFrom, String dateTo) {
        List<Event> events = new ArrayList<>();

        StringBuilder query = new StringBuilder(
                "SELECT e.*, u.fullname AS organizer_name FROM events e " +
                        "LEFT JOIN users u ON e.organizer_id = u.userid " +
                        "WHERE e.archived = FALSE "
        );

        List<String> conditions = new ArrayList<>();

        if (keyword != null && !keyword.trim().isEmpty())
            conditions.add("(e.title LIKE ? OR e.description LIKE ?)");

        if (category != null && !category.trim().isEmpty() && !"All".equalsIgnoreCase(category))
            conditions.add("e.category = ?");

        if (department != null && !department.trim().isEmpty() && !"All Departments".equalsIgnoreCase(department))
            conditions.add("e.department = ?");

        if (dateFrom != null && !dateFrom.trim().isEmpty())
            conditions.add("e.event_date >= ?");

        if (dateTo != null && !dateTo.trim().isEmpty())
            conditions.add("e.event_date <= ?");

        if (!conditions.isEmpty())
            query.append(" AND ").append(String.join(" AND ", conditions));

        query.append(" ORDER BY e.event_date ASC");

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query.toString())) {

            int idx = 1;

            if (keyword != null && !keyword.trim().isEmpty()) {
                String pattern = "%" + keyword.trim() + "%";
                stmt.setString(idx++, pattern);
                stmt.setString(idx++, pattern);
            }

            if (category != null && !category.trim().isEmpty() && !"All".equalsIgnoreCase(category))
                stmt.setString(idx++, category.trim());

            if (department != null && !department.trim().isEmpty() && !"All Departments".equalsIgnoreCase(department))
                stmt.setString(idx++, department.trim());

            if (dateFrom != null && !dateFrom.trim().isEmpty())
                stmt.setDate(idx++, Date.valueOf(dateFrom.trim()));

            if (dateTo != null && !dateTo.trim().isEmpty())
                stmt.setDate(idx++, Date.valueOf(dateTo.trim()));

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    events.add(extractEventFromResultSet(rs));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return events;
    }

    public List<Event> getUserPastEvents(int userId) {
    List<Event> events = new ArrayList<>();
    String query = "SELECT e.* FROM events e " +
                   "JOIN registrations r ON e.event_id = r.event_id " +
                   "WHERE r.user_id = ? AND e.event_date < NOW()";

    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement ps = conn.prepareStatement(query)) {

        ps.setInt(1, userId);
        ResultSet rs = ps.executeQuery();

        while (rs.next()) {
            Event event = new Event();
            event.setEventId(rs.getInt("event_id"));
            event.setTitle(rs.getString("title"));
            event.setVenue(rs.getString("venue"));
            event.setEventDate(rs.getDate("event_date"));
            events.add(event);
        }
    } catch (Exception e) {
        e.printStackTrace();
    }
    return events;
}

    public List<User> getRegisteredUsers(int eventId) {
    List<User> users = new ArrayList<>();

    String query = "SELECT u.* FROM users u " +
                   "JOIN event_registrations er ON u.userid = er.user_id " +
                   "WHERE er.event_id = ?";

    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(query)) {

        stmt.setInt(1, eventId);

        try (ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                User user = new User();
                user.setUserId(rs.getInt("userid"));
                user.setFullName(rs.getString("fullname"));
                user.setEmail(rs.getString("email"));
                user.setDepartment(rs.getString("department"));

                users.add(user);
            }
        }

    } catch (SQLException e) {
        e.printStackTrace();
    }

    return users;
}

    // ========================== HELPER ==========================
    private Event extractEventFromResultSet(ResultSet rs) throws SQLException {

        Event e = new Event();

        e.setEventId(rs.getInt("event_id"));
        e.setTitle(rs.getString("title"));
        e.setDescription(rs.getString("description"));
        e.setEventDate(rs.getDate("event_date"));
        e.setEventTime(rs.getTime("event_time"));
        e.setVenue(rs.getString("venue"));
        e.setCategory(rs.getString("category"));
        e.setDepartment(rs.getString("department"));

        e.setOrganizerId(rs.getInt("organizer_id"));
        e.setOrganizerName(rs.getString("organizer_name"));

        e.setMaxParticipants(rs.getInt("max_participants"));

        try { e.setCurrentParticipants(rs.getInt("current_participants")); } catch (Exception ignore) {}
        try { e.setStatus(rs.getString("status")); } catch (Exception ignore) {}
        try { e.setCreatedBy(rs.getInt("created_by")); } catch (Exception ignore) {}
        try { e.setCreatedAt(rs.getTimestamp("created_at")); } catch (Exception ignore) {}
        try { e.setArchived(rs.getBoolean("archived")); } catch (Exception ignore) {}

        return e;
    }
}