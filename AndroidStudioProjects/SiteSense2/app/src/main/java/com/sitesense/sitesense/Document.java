package com.sitesense.sitesense;

import com.google.firebase.Timestamp;

public class Document {

    private String id;
    private String name;
    private String category;
    private String fileUrl;
    private String fileType;
    private String uploadedBy;
    private long fileSize;
    private Timestamp uploadedAt;
    private String storagePath;

    // Required empty constructor for Firestore
    public Document() {}

    public Document(String id, String name, String category, String fileUrl,
                    String fileType, String uploadedBy, long fileSize,
                    Timestamp uploadedAt, String storagePath) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.fileUrl = fileUrl;
        this.fileType = fileType;
        this.uploadedBy = uploadedBy;
        this.fileSize = fileSize;
        this.uploadedAt = uploadedAt;
        this.storagePath = storagePath;
    }

    // ─── GETTERS ─────────────────────────────────────────────────────────────────

    public String getId() { return id; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public String getFileUrl() { return fileUrl; }
    public String getFileType() { return fileType; }
    public String getUploadedBy() { return uploadedBy; }
    public long getFileSize() { return fileSize; }
    public Timestamp getUploadedAt() { return uploadedAt; }
    public String getStoragePath() { return storagePath; }

    // ─── SETTERS ─────────────────────────────────────────────────────────────────

    public void setId(String id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setCategory(String category) { this.category = category; }
    public void setFileUrl(String fileUrl) { this.fileUrl = fileUrl; }
    public void setFileType(String fileType) { this.fileType = fileType; }
    public void setUploadedBy(String uploadedBy) { this.uploadedBy = uploadedBy; }
    public void setFileSize(long fileSize) { this.fileSize = fileSize; }
    public void setUploadedAt(Timestamp uploadedAt) { this.uploadedAt = uploadedAt; }
    public void setStoragePath(String storagePath) { this.storagePath = storagePath; }

    // ─── HELPER METHODS ──────────────────────────────────────────────────────────

    // Returns file size as readable string e.g "2.5 MB"
    public String getReadableFileSize() {
        if (fileSize <= 0) return "0 B";
        if (fileSize < 1024) return fileSize + " B";
        if (fileSize < 1024 * 1024) return String.format("%.1f KB", fileSize / 1024.0);
        if (fileSize < 1024 * 1024 * 1024) return String.format("%.1f MB", fileSize / (1024.0 * 1024));
        return String.format("%.1f GB", fileSize / (1024.0 * 1024 * 1024));
    }

    // Returns how long ago the document was uploaded e.g "2 days ago"
    public String getTimeAgo() {
        if (uploadedAt == null) return "Unknown";
        long now = System.currentTimeMillis();
        long diff = now - uploadedAt.toDate().getTime();

        long minutes = diff / (60 * 1000);
        long hours = diff / (60 * 60 * 1000);
        long days = diff / (24 * 60 * 60 * 1000);
        long weeks = days / 7;
        long months = days / 30;

        if (minutes < 1) return "Just now";
        if (minutes < 60) return minutes + " min ago";
        if (hours < 24) return hours + " hour" + (hours > 1 ? "s" : "") + " ago";
        if (days < 7) return days + " day" + (days > 1 ? "s" : "") + " ago";
        if (weeks < 4) return weeks + " week" + (weeks > 1 ? "s" : "") + " ago";
        return months + " month" + (months > 1 ? "s" : "") + " ago";
    }

    // Returns icon drawable name based on file type
    public String getFileIconType() {
        if (fileType == null) return "file";
        switch (fileType.toLowerCase()) {
            case "pdf": return "ic_pdf";
            case "doc":
            case "docx": return "ic_doc";
            case "xls":
            case "xlsx": return "ic_xls";
            case "jpg":
            case "jpeg":
            case "png": return "ic_image_file";
            case "dwg":
            case "dxf": return "ic_drawing";
            default: return "ic_file_generic";
        }
    }
}