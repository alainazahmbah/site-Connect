package com.sitesense.sitesense;

import com.google.firebase.Timestamp;

public class Equipment {

    private String id;
    private String name;
    private String category;   // Tools, Machinery, Vehicles, Safety, Materials
    private int quantity;
    private String condition;  // Good, Fair, Poor
    private String status;     // Available, In Use, Maintenance, Damaged
    private String location;   // Where on site
    private String assignedTo;
    private String notes;
    private Timestamp createdAt;

    public Equipment() {}

    public Equipment(String id, String name, String category, int quantity,
                     String condition, String status, String location,
                     String assignedTo, String notes, Timestamp createdAt) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.quantity = quantity;
        this.condition = condition;
        this.status = status;
        this.location = location;
        this.assignedTo = assignedTo;
        this.notes = notes;
        this.createdAt = createdAt;
    }

    // ─── GETTERS ─────────────────────────────────────────────────────────────────

    public String getId() { return id; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public int getQuantity() { return quantity; }
    public String getCondition() { return condition; }
    public String getStatus() { return status; }
    public String getLocation() { return location; }
    public String getAssignedTo() { return assignedTo; }
    public String getNotes() { return notes; }
    public Timestamp getCreatedAt() { return createdAt; }

    // ─── SETTERS ─────────────────────────────────────────────────────────────────

    public void setId(String id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setCategory(String category) { this.category = category; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public void setCondition(String condition) { this.condition = condition; }
    public void setStatus(String status) { this.status = status; }
    public void setLocation(String location) { this.location = location; }
    public void setAssignedTo(String assignedTo) { this.assignedTo = assignedTo; }
    public void setNotes(String notes) { this.notes = notes; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    // ─── HELPERS ─────────────────────────────────────────────────────────────────

    public String getCategoryEmoji() {
        if (category == null) return "🔧";
        switch (category) {
            case "Tools": return "🔧";
            case "Machinery": return "🏗️";
            case "Vehicles": return "🚛";
            case "Safety": return "🦺";
            case "Materials": return "🧱";
            case "Electrical": return "⚡";
            default: return "📦";
        }
    }

    public int getStatusColor() {
        if (status == null) return 0xFF9E9E9E;
        switch (status) {
            case "Available": return 0xFF4CAF50;
            case "In Use": return 0xFF1A73E8;
            case "Maintenance": return 0xFFFF9800;
            case "Damaged": return 0xFFEF5350;
            default: return 0xFF9E9E9E;
        }
    }

    public int getConditionColor() {
        if (condition == null) return 0xFF9E9E9E;
        switch (condition) {
            case "Good": return 0xFF4CAF50;
            case "Fair": return 0xFFFF9800;
            case "Poor": return 0xFFEF5350;
            default: return 0xFF9E9E9E;
        }
    }
}