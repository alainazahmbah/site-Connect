package com.sitesense.sitesense;

import com.google.firebase.Timestamp;

public class CrewMember {
    private String id;
    private String name;
    private String role;
    private String phone;
    private boolean onSite;
    private Timestamp createdAt;

    public CrewMember() {}

    public CrewMember(String id, String name, String role,
                      String phone, boolean onSite, Timestamp createdAt) {
        this.id = id;
        this.name = name;
        this.role = role;
        this.phone = phone;
        this.onSite = onSite;
        this.createdAt = createdAt;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getRole() { return role; }
    public String getPhone() { return phone; }
    public boolean isOnSite() { return onSite; }
    public Timestamp getCreatedAt() { return createdAt; }

    public void setId(String id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setRole(String role) { this.role = role; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setOnSite(boolean onSite) { this.onSite = onSite; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
}