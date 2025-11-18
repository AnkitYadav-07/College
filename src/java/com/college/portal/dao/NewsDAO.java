package com.college.portal.dao;

import com.college.portal.model.News;
import com.college.portal.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class NewsDAO {

    // ============================= CREATE NEWS =============================
    public boolean createNews(News news) {

        String query = "INSERT INTO news (title, content, category, department, priority, created_by, status) " +
                "VALUES (?, ?, ?, ?, ?, ?, 'active')";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, news.getTitle());
            stmt.setString(2, news.getContent());
            stmt.setString(3, news.getCategory());
            stmt.setString(4, news.getDepartment());
            stmt.setString(5, news.getPriority());
            stmt.setInt(6, news.getCreatedBy());

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // ============================= GET ALL ACTIVE NEWS =============================
    public List<News> getAllNews() {
        List<News> newsList = new ArrayList<>();

        String query = "SELECT n.*, u.fullname AS created_by_name FROM news n " +
                "LEFT JOIN users u ON n.created_by = u.userid " +
                "WHERE n.status = 'active' ORDER BY n.created_at DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) newsList.add(extractNewsFromResultSet(rs));

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return newsList;
    }

    // ============================= GET NEWS BY ID =============================
    public News getNewsById(int newsId) {

        String query = "SELECT n.*, u.fullname AS created_by_name FROM news n " +
                "LEFT JOIN users u ON n.created_by = u.userid " +
                "WHERE n.news_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, newsId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) return extractNewsFromResultSet(rs);

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    // ============================= UPDATE NEWS =============================
    public boolean updateNews(News news) {

        String query = "UPDATE news SET title=?, content=?, category=?, department=?, priority=? " +
                "WHERE news_id=?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, news.getTitle());
            stmt.setString(2, news.getContent());
            stmt.setString(3, news.getCategory());
            stmt.setString(4, news.getDepartment());
            stmt.setString(5, news.getPriority());
            stmt.setInt(6, news.getNewsId());

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // ============================= DELETE NEWS =============================
public boolean deleteNews(int newsId) {
    String query = "DELETE FROM news WHERE news_id = ?";

    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(query)) {

        stmt.setInt(1, newsId);
        return stmt.executeUpdate() > 0;

    } catch (SQLException e) {
        e.printStackTrace();
        return false;
    }
}
    // ============================= ARCHIVE NEWS =============================
    public boolean archiveNews(int newsId) {

        String query = "UPDATE news SET status='archived' WHERE news_id=?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, newsId);
            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // ============================= UNARCHIVE NEWS =============================
    public boolean unarchiveNews(int newsId) {

        String query = "UPDATE news SET status='active' WHERE news_id=?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, newsId);
            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // ============================= GET ARCHIVED =============================
    public List<News> getArchivedNews() {

        List<News> list = new ArrayList<>();

        String query = "SELECT n.*, u.fullname AS created_by_name FROM news n " +
                "LEFT JOIN users u ON n.created_by = u.userid " +
                "WHERE n.status='archived' ORDER BY n.created_at DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) list.add(extractNewsFromResultSet(rs));

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }

    // ============================= SEARCH NEWS =============================
    public List<News> searchNews(String keyword, String category, String priority, String department) {

        List<News> list = new ArrayList<>();

        StringBuilder query = new StringBuilder(
                "SELECT n.*, u.fullname AS created_by_name FROM news n " +
                        "LEFT JOIN users u ON n.created_by = u.userid " +
                        "WHERE n.status='active'"
        );

        List<String> conditions = new ArrayList<>();

        if (keyword != null && !keyword.trim().isEmpty())
            conditions.add("(n.title LIKE ? OR n.content LIKE ?)");

        if (category != null && !"All".equals(category))
            conditions.add("n.category = ?");

        if (priority != null && !"All".equals(priority))
            conditions.add("n.priority = ?");

        if (department != null && !"All Departments".equals(department))
            conditions.add("n.department = ?");

        if (!conditions.isEmpty())
            query.append(" AND ").append(String.join(" AND ", conditions));

        query.append(" ORDER BY n.created_at DESC");

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query.toString())) {

            int i = 1;

            if (keyword != null && !keyword.trim().isEmpty()) {
                stmt.setString(i++, "%" + keyword + "%");
                stmt.setString(i++, "%" + keyword + "%");
            }
            if (category != null && !"All".equals(category))
                stmt.setString(i++, category);

            if (priority != null && !"All".equals(priority))
                stmt.setString(i++, priority);

            if (department != null && !"All Departments".equals(department))
                stmt.setString(i++, department);

            ResultSet rs = stmt.executeQuery();

            while (rs.next()) list.add(extractNewsFromResultSet(rs));

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }
public List<News> getActiveNews() {
    List<News> newsList = new ArrayList<>();

    String query = "SELECT n.*, u.fullname AS created_by_name FROM news n " +
            "LEFT JOIN users u ON n.created_by = u.userid " +
            "WHERE n.status = 'active' ORDER BY n.created_at DESC";

    try (Connection conn = DatabaseConnection.getConnection();
         Statement stmt = conn.createStatement();
         ResultSet rs = stmt.executeQuery(query)) {

        while (rs.next()) {
            newsList.add(extractNewsFromResultSet(rs));
        }

    } catch (SQLException e) {
        e.printStackTrace();
    }

    return newsList;
}

    // ============================= HELPER =============================
    private News extractNewsFromResultSet(ResultSet rs) throws SQLException {

        News n = new News();

        n.setNewsId(rs.getInt("news_id"));
        n.setTitle(rs.getString("title"));
        n.setContent(rs.getString("content"));
        n.setCategory(rs.getString("category"));
        n.setDepartment(rs.getString("department"));
        n.setPriority(rs.getString("priority"));

        n.setCreatedBy(rs.getInt("created_by"));
        n.setCreatedByName(rs.getString("created_by_name"));

        n.setCreatedAt(rs.getTimestamp("created_at"));
        n.setStatus(rs.getString("status"));

        return n;
    }
}