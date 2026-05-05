package com.sitesense.sitesense;

public class Budget {
    private String id;
    private double totalBudget;
    private double spent;
    private String month;

    public Budget() {}

    public Budget(String id, double totalBudget, double spent, String month) {
        this.id = id;
        this.totalBudget = totalBudget;
        this.spent = spent;
        this.month = month;
    }

    public String getId() { return id; }
    public double getTotalBudget() { return totalBudget; }
    public double getSpent() { return spent; }
    public String getMonth() { return month; }

    public void setId(String id) { this.id = id; }
    public void setTotalBudget(double totalBudget) { this.totalBudget = totalBudget; }
    public void setSpent(double spent) { this.spent = spent; }
    public void setMonth(String month) { this.month = month; }

    public double getRemaining() { return totalBudget - spent; }

    public int getProgressPercent() {
        if (totalBudget <= 0) return 0;
        return (int) Math.min((spent / totalBudget) * 100, 100);
    }
}