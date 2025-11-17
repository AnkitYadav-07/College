package com.college.portal.dao;

import com.college.portal.model.News;
import com.college.portal.util.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class NewsDAO {

    // ============================= CREATE NEWS =============================
    public boolean createNews(News news) {
        String query = "INSERT INTO news (title, content, category, department, priority, created_by, status) VALUES (?, ?, ?, ?, ?, ?, 'active')";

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

    // ============================= READ NEWS =============================
    public List<News> getAllNews() {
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

    public News getNewsById(int newsId) {
        News news = null;
        String query = "SELECT n.*, u.full_name AS created_by_name FROM news n " +
                "LEFT JOIN users u ON n.created_by = u.user_id WHERE n.news_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, newsId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                news = extractNewsFromResultSet(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return news;
    }

    // ============================= UPDATE NEWS =============================
    public boolean updateNews(News news) {
        String query = "UPDATE news SET title = ?, content = ?, category = ?, department = ?, priority = ? WHERE news_id = ?";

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

    // ============================= DELETE NEWS (Soft Delete) =============================
    public boolean deleteNews(int newsId) {
        String query = "UPDATE news SET status = 'archived' WHERE news_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, newsId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // ============================= ARCHIVE / UNARCHIVE =============================

    /**
     * Archive a news item
     */
    public boolean archiveNews(int newsId) {
        String query = "UPDATE news SET status = 'archived' WHERE news_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, newsId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Unarchive a news item
     */
    public boolean unarchiveNews(int newsId) {
        String query = "UPDATE news SET status = 'active' WHERE news_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, newsId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Get all archived news
     */
    public List<News> getArchivedNews() {
        List<News> newsList = new ArrayList<>();
        String query = "SELECT n.*, u.full_name AS created_by_name FROM news n " +
                "LEFT JOIN users u ON n.created_by = u.user_id " +
                "WHERE n.status = 'archived' ORDER BY n.created_at DESC";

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

    /**
     * Get active (non-archived) news
     */
    public List<News> getActiveNews() {
        List<News> newsList = new ArrayList<>();
        String query = "SELECT n.*, u.full_name AS created_by_name FROM news n " +
                "LEFT JOIN users u ON n.created_by = u.user_id " +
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
    
    // SEARCH AND FILTER NEWS
public List<News> searchNews(String keyword, String category, String priority, String department) {
    List<News> newsList = new ArrayList<>();
    StringBuilder query = new StringBuilder(
        "SELECT n.*, u.fullname AS createdbyname FROM news n " +
        "LEFT JOIN users u ON n.createdby = u.userid " +
        "WHERE n.status = 'active' "
    );
    
    List<String> conditions = new ArrayList<>();
    
    if (keyword != null && !keyword.trim().isEmpty()) {
        conditions.add("(n.title LIKE ? OR n.content LIKE ?)");
    }
    if (category != null && !category.trim().isEmpty() && !"All".equals(category)) {
        conditions.add("n.category = ?");
    }
    if (priority != null && !priority.trim().isEmpty() && !"All".equals(priority)) {
        conditions.add("n.priority = ?");
    }
    if (department != null && !department.trim().isEmpty() && !"All Departments".equals(department)) {
        conditions.add("n.department = ?");
    }
    
    if (!conditions.isEmpty()) {
        query.append(" AND ").append(String.join(" AND ", conditions));
    }
    
    query.append(" ORDER BY n.createdat DESC");
    
    try {
        Connection conn = DatabaseConnection.getConnection();
        PreparedStatement stmt = conn.prepareStatement(query.toString());
        
        int paramIndex = 1;
        if (keyword != null && !keyword.trim().isEmpty()) {
            String searchPattern = "%" + keyword + "%";
            stmt.setString(paramIndex++, searchPattern);
            stmt.setString(paramIndex++, searchPattern);
        }
        if (category != null && !category.trim().isEmpty() && !"All".equals(category)) {
            stmt.setString(paramIndex++, category);
        }
        if (priority != null && !priority.trim().isEmpty() && !"All".equals(priority)) {
            stmt.setString(paramIndex++, priority);
        }
        if (department != null && !department.trim().isEmpty() && !"All Departments".equals(department)) {
            stmt.setString(paramIndex++, department);
        }
        
        ResultSet rs = stmt.executeQuery();
        while (rs.next()) {
            newsList.add(extractNewsFromResultSet(rs));
        }
        rs.close();
        stmt.close();
    } catch (SQLException e) {
        e.printStackTrace();
    }
    
    return newsList;
}


    // ============================= HELPER METHOD =============================
    private News extractNewsFromResultSet(ResultSet rs) throws SQLException {
        News news = new News();
        news.setNewsId(rs.getInt("news_id"));
        news.setTitle(rs.getString("title"));
        news.setContent(rs.getString("content"));
        news.setCategory(rs.getString("category"));
        news.setDepartment(rs.getString("department"));
        news.setPriority(rs.getString("priority"));
        news.setCreatedBy(rs.getInt("created_by"));
        news.setCreatedByName(rs.getString("created_by_name"));
        news.setCreatedAt(rs.getTimestamp("created_at"));
        news.setStatus(rs.getString("status"));
        return news;
    }
}