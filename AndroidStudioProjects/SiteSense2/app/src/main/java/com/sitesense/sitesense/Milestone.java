package com.sitesense.sitesense;

import com.google.firebase.Timestamp;

public class Milestone {

    private String id;
    private String title;
    private String description;
    private String date;
    private String priority;
    private String assignedTo;
    private boolean completed;
    private Timestamp createdAt;

    // Required empty constructor for Firestore
    public Milestone() {}

    public Milestone(String id, String title, String description, String date,
                     String priority, String assignedTo, boolean completed, Timestamp createdAt) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.date = date;
        this.priority = priority;
        this.assignedTo = assignedTo;
        this.completed = completed;
        this.createdAt = createdAt;
    }

    // ─── GETTERS ─────────────────────────────────────────────────────────────────

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getDate() { return date; }
    public String getPriority() { return priority; }
    public String getAssignedTo() { return assignedTo; }
    public boolean isCompleted() { return completed; }
    public Timestamp getCreatedAt() { return createdAt; }

    // ─── SETTERS ─────────────────────────────────────────────────────────────────

    public void setId(String id) { this.id = id; }
    public void setTitle(String title) { this.title = title; }
    public void setDescription(String description) { this.description = description; }
    public void setDate(String date) { this.date = date; }
    public void setPriority(String priority) { this.priority = priority; }
    public void setAssignedTo(String assignedTo) { this.assignedTo = assignedTo; }
    public void setCompleted(boolean completed) { this.completed = completed; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
}