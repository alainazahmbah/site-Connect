package com.sitesense.sitesense;

import com.google.firebase.Timestamp;

public class Transaction {

    private String id;
    private String title;
    private String category; // Food, Transport, Income, Materials, Labour, Other
    private double amount;
    private String type; // income or expense
    private String notes;
    private Timestamp createdAt;

    public Transaction() {}

    public Transaction(String id, String title, String category,
                       double amount, String type, String notes,
                       Timestamp createdAt) {
        this.id = id;
        this.title = title;
        this.category = category;
        this.amount = amount;
        this.type = type;
        this.notes = notes;
        this.createdAt = createdAt;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getCategory() { return category; }
    public double getAmount() { return amount; }
    public String getType() { return type; }
    public String getNotes() { return notes; }
    public Timestamp getCreatedAt() { return createdAt; }

    public void setId(String id) { this.id = id; }
    public void setTitle(String title) { this.title = title; }
    public void setCategory(String category) { this.category = category; }
    public void setAmount(double amount) { this.amount = amount; }
    public void setType(String type) { this.type = type; }
    public void setNotes(String notes) { this.notes = notes; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public boolean isIncome() { return "income".equals(type); }

    public String getFormattedAmount() {
        return (isIncome() ? "+ £" : "- £") +
                String.format("%.2f", Math.abs(amount));
    }

    public String getTimeAgo() {
        if (createdAt == null) return "";
        long diff = System.currentTimeMillis() - createdAt.toDate().getTime();
        long minutes = diff / (60 * 1000);
        long hours = diff / (60 * 60 * 1000);
        long days = diff / (24 * 60 * 60 * 1000);
        if (minutes < 1) return "Just now";
        if (minutes < 60) return minutes + " min ago";
        if (hours < 24) return hours + "h ago";
        return days + "d ago";
    }

    public String getCategoryEmoji() {
        if (category == null) return "💰";
        switch (category) {
            case "Food": return "🍽️";
            case "Transport": return "🚗";
            case "Income": return "💵";
            case "Materials": return "🧱";
            case "Labour": return "👷";
            case "Equipment": return "🔧";
            default: return "💰";
        }
    }

    public int getAmountColor() {
        return isIncome() ? 0xFF4CAF50 : 0xFFEF5350;
    }
}