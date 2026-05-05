package com.sitesense.sitesense;

import com.google.firebase.Timestamp;

public class Task {

    private String id;
    private String title;
    private String dueDate;
    private boolean completed;
    private String priority;
    private String assignedTo;
    private String projectId;
    private Timestamp createdAt;

    // Required empty constructor for Firestore
    public Task() {}

    public Task(String id, String title, String dueDate, boolean completed,
                String priority, String assignedTo, String projectId, Timestamp createdAt) {
        this.id = id;
        this.title = title;
        this.dueDate = dueDate;
        this.completed = completed;
        this.priority = priority;
        this.assignedTo = assignedTo;
        this.projectId = projectId;
        this.createdAt = createdAt;
    }

    // ─── GETTERS ─────────────────────────────────────────────────────────────────

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getDueDate() { return dueDate; }
    public boolean isCompleted() { return completed; }
    public String getPriority() { return priority; }
    public String getAssignedTo() { return assignedTo; }
    public String getProjectId() { return projectId; }
    public Timestamp getCreatedAt() { return createdAt; }

    // ─── SETTERS ─────────────────────────────────────────────────────────────────

    public void setId(String id) { this.id = id; }
    public void setTitle(String title) { this.title = title; }
    public void setDueDate(String dueDate) { this.dueDate = dueDate; }
    public void setCompleted(boolean completed) { this.completed = completed; }
    public void setPriority(String priority) { this.priority = priority; }
    public void setAssignedTo(String assignedTo) { this.assignedTo = assignedTo; }
    public void setProjectId(String projectId) { this.projectId = projectId; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    // ─── HELPERS ─────────────────────────────────────────────────────────────────

    public int getPriorityColor() {
        if (priority == null) return 0xFF9E9E9E;
        switch (priority) {
            case "High": return 0xFFEF5350;
            case "Medium": return 0xFFFF9800;
            case "Low": return 0xFF4CAF50;
            default: return 0xFF9E9E9E;
        }
    }

    public boolean isOverdue() {
        if (dueDate == null || dueDate.isEmpty() || completed) return false;
        return dueDate.equalsIgnoreCase("Today") || dueDate.equalsIgnoreCase("Yesterday");
    }
}