package com.finance.model;

import java.math.BigDecimal;

public class CategoryBudget {
    private String category;
    private BigDecimal monthlyLimit;

    // tworzy obiekt budżetu dla wskazanej kategorii i miesięcznego limitu
    public CategoryBudget(String category, BigDecimal monthlyLimit) {
        this.category = category;
        this.monthlyLimit = monthlyLimit;
    }

    public String getCategory() {
        return category;
    }

    public BigDecimal getMonthlyLimit() {
        return monthlyLimit;
    }

    public void setMonthlyLimit(BigDecimal monthlyLimit) {
        this.monthlyLimit = monthlyLimit;
    }

    @Override
    public String toString() {
        return "CategoryBudget{" +
                "category='" + category + '\'' +
                ", monthlyLimit=" + monthlyLimit +
                '}';
    }
}