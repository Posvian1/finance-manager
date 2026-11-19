package com.promo.finance.core.model;

public class Budget {
    private String category;
    private double limit;

    public Budget() {}

    public Budget(String category, double limit) {
        if (limit < 0) throw new IllegalArgumentException("Лимит не может быть отрицательным");
        this.category = category;
        this.limit = limit;
    }

    public String getCategory() { return category; }
    public double getLimit() { return limit; }
    public void setCategory(String category) { this.category = category; }
    public void setLimit(double limit) {
        if (limit < 0) throw new IllegalArgumentException("Лимит не может быть отрицательным");
        this.limit = limit;
    }
}