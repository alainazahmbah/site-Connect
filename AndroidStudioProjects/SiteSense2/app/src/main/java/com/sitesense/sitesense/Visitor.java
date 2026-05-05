package com.sitesense.sitesense;

import com.google.firebase.Timestamp;

public class Visitor {
    private String id;
    private String name;
    private String company;
    private String purpose;
    private String phone;
    private Timestamp visitDate;

    public Visitor() {}

    public Visitor(String id, String name, String company,
                   String purpose, String phone, Timestamp visitDate) {
        this.id = id;
        this.name = name;
        this.company = company;
        this.purpose = purpose;
        this.phone = phone;
        this.visitDate = visitDate;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getCompany() { return company; }
    public String getPurpose() { return purpose; }
    public String getPhone() { return phone; }
    public Timestamp getVisitDate() { return visitDate; }

    public void setId(String id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setCompany(String company) { this.company = company; }
    public void setPurpose(String purpose) { this.purpose = purpose; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setVisitDate(Timestamp visitDate) { this.visitDate = visitDate; }
}