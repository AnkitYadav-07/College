package com.college.portal.model;

import java.sql.Timestamp;

public class News {
    private int newsId;
    private String title;
    private String content;
    private String category;
    private String department;
    private String priority;
    private int createdBy;
    private String createdByName;
    private Timestamp createdAt;
    private String status;

    // Constructors
    public News() {}

    public News(String title, String content, String category, String priority) {
        this.title = title;
        this.content = content;
        this.category = category;
        this.priority = priority;
    }

    // Getters and Setters
    public int getNewsId() { return newsId; }
    public void setNewsId(int newsId) { this.newsId = newsId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }

    public int getCreatedBy() { return createdBy; }
    public void setCreatedBy(int createdBy) { this.createdBy = createdBy; }

    public String getCreatedByName() { return createdByName; }
    public void setCreatedByName(String createdByName) { this.createdByName = createdByName; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
