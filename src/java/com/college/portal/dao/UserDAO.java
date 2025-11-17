package com.college.portal.dao;

import com.college.portal.model.User;
import com.college.portal.util.DatabaseConnection;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {

    // ========================= VALIDATE USER ==========================
    public User validateUser(String username, String password) {
        User user = null;

        String query = "SELECT * FROM users WHERE username = ? AND status = 'active'";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, username);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {

                    String hashedPassword = rs.getString("password");

                    if (BCrypt.checkpw(password, hashedPassword)) {
                        user = extractUserFromResultSet(rs);
                    }
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return user;
    }


    // ========================= REGISTER USER ==========================
    public boolean registerUser(User user) {

        String query =
                "INSERT INTO users (username, password, email, fullname, phone, role, department) "
              + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            String hashedPassword = BCrypt.hashpw(user.getPassword(), BCrypt.gensalt(10));

            stmt.setString(1, user.getUsername());
            stmt.setString(2, hashedPassword);
            stmt.setString(3, user.getEmail());
            stmt.setString(4, user.getFullName());
            stmt.setString(5, user.getPhone());
            stmt.setString(6, user.getRole());
            stmt.setString(7, user.getDepartment());

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }


    // ========================= GET USER BY ID ==========================
    public User getUserById(int userId) {

        String query = "SELECT * FROM users WHERE userid = ?";
        User user = null;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, userId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    user = extractUserFromResultSet(rs);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return user;
    }


    // ========================= GET USER BY USERNAME ==========================
    public User getUserByUsername(String username) {

        String query = "SELECT * FROM users WHERE username = ?";
        User user = null;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, username);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    user = extractUserFromResultSet(rs);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return user;
    }


    // ========================= GET ALL USERS ==========================
    public List<User> getAllUsers() {

        List<User> users = new ArrayList<>();
        String query = "SELECT * FROM users ORDER BY createdat DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                users.add(extractUserFromResultSet(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return users;
    }


    // ========================= COUNT USERS BY ROLE ==========================
    public int countUsersByRole(String role) {

        String query = "SELECT COUNT(*) AS count FROM users WHERE role = ? AND status = 'active'";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, role);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return rs.getInt("count");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0;
    }


    // ========================= UPDATE USER ==========================
    public boolean updateUser(User user) {

        String query =
                "UPDATE users SET email = ?, fullname = ?, phone = ?, department = ? "
              + "WHERE userid = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, user.getEmail());
            stmt.setString(2, user.getFullName());
            stmt.setString(3, user.getPhone());
            stmt.setString(4, user.getDepartment());
            stmt.setInt(5, user.getUserId());

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }


    // ========================= DELETE USER (SOFT DELETE) ==========================
    public boolean deleteUser(int userId) {

        String query = "UPDATE users SET status = 'inactive' WHERE userid = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, userId);
            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }


    // ========================= CHANGE PASSWORD ==========================
    public boolean changePassword(int userId, String currentPassword, String newPassword) {

        String query = "SELECT password FROM users WHERE userid = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, userId);

            try (ResultSet rs = stmt.executeQuery()) {

                if (!rs.next()) return false;

                String hashed = rs.getString("password");

                if (!BCrypt.checkpw(currentPassword, hashed)) return false;

                String newHashed = BCrypt.hashpw(newPassword, BCrypt.gensalt(10));

                String updateQuery = "UPDATE users SET password = ? WHERE userid = ?";

                try (PreparedStatement updateStmt = conn.prepareStatement(updateQuery)) {
                    updateStmt.setString(1, newHashed);
                    updateStmt.setInt(2, userId);
                    return updateStmt.executeUpdate() > 0;
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }
// ========================= CHECK IF USERNAME EXISTS ==========================
public boolean isUsernameExists(String username) {

    String query = "SELECT 1 FROM users WHERE username = ?";

    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(query)) {

        stmt.setString(1, username);

        try (ResultSet rs = stmt.executeQuery()) {
            return rs.next();  // true if found
        }

    } catch (SQLException e) {
        e.printStackTrace();
        return false;
    }
}

// ========================= CHECK IF EMAIL EXISTS ==========================
public boolean isEmailExists(String email) {

    String query = "SELECT 1 FROM users WHERE email = ?";

    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(query)) {

        stmt.setString(1, email);

        try (ResultSet rs = stmt.executeQuery()) {
            return rs.next();  // true if found
        }

    } catch (SQLException e) {
        e.printStackTrace();
        return false;
    }
}


    // ========================= HELPER: EXTRACT USER ==========================
    private User extractUserFromResultSet(ResultSet rs) throws SQLException {

        User user = new User();

        user.setUserId(rs.getInt("userid"));
        user.setUsername(rs.getString("username"));
        user.setPassword(rs.getString("password"));
        user.setEmail(rs.getString("email"));
        user.setFullName(rs.getString("fullname"));
        user.setPhone(rs.getString("phone"));
        user.setRole(rs.getString("role"));
        user.setDepartment(rs.getString("department"));
        user.setCreatedAt(rs.getTimestamp("createdat"));
        user.setStatus(rs.getString("status"));

        return user;
    }
}