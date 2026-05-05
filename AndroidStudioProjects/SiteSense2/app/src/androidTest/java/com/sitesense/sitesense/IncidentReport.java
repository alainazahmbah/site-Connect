package com.sitesense.sitesense;

import com.google.firebase.Timestamp;

public class IncidentReport {

    private String id;
    private String title;
    private String location;
    private String reportedBy;
    private String status; // Pending Review, In Progress, Resolved
    private String severity; // Low, Medium, High, Critical
    private String description;
    private Timestamp createdAt;

    public IncidentReport() {}

    public IncidentReport(String id, String title, String location, String reportedBy,
                          String status, String severity, String description,
                          Timestamp createdAt) {
        this.id = id;
        this.title = title;
        this.location = location;
        this.reportedBy = reportedBy;
        this.status = status;
        this.severity = severity;
        this.description = description;
        this.createdAt = createdAt;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getLocation() { return location; }
    public String getReportedBy() { return reportedBy; }
    public String getStatus() { return status; }
    public String getSeverity() { return severity; }
    public String getDescription() { return description; }
    public Timestamp getCreatedAt() { return createdAt; }

    public void setId(String id) { this.id = id; }
    public void setTitle(String title) { this.title = title; }
    public void setLocation(String location) { this.location = location; }
    public void setReportedBy(String reportedBy) { this.reportedBy = reportedBy; }
    public void setStatus(String status) { this.status = status; }
    public void setSeverity(String severity) { this.severity = severity; }
    public void setDescription(String description) { this.description = description; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public String getTimeAgo() {
        if (createdAt == null) return "Unknown";
        long diff = System.currentTimeMillis() - createdAt.toDate().getTime();
        long minutes = diff / (60 * 1000);
        long hours = diff / (60 * 60 * 1000);
        long days = diff / (24 * 60 * 60 * 1000);
        if (minutes < 1) return "Just now";
        if (minutes < 60) return minutes + " min ago";
        if (hours < 24) return hours + " hour" + (hours > 1 ? "s" : "") + " ago";
        return days + " day" + (days > 1 ? "s" : "") + " ago";
    }

    public int getStatusColor() {
        if (status == null) return 0xFF9E9E9E;
        switch (status) {
            case "Pending Review": return 0xFFDC3545;
            case "In Progress": return 0xFFFF9800;
            case "Resolved": return 0xFF4CAF50;
            default: return 0xFF9E9E9E;
        }
    }

    public int getSeverityColor() {
        if (severity == null) return 0xFF9E9E9E;
        switch (severity) {
            case "Critical": return 0xFFB71C1C;
            case "High": return 0xFFEF5350;
            case "Medium": return 0xFFFF9800;
            case "Low": return 0xFF4CAF50;
            default: return 0xFF9E9E9E;
        }
    }
}