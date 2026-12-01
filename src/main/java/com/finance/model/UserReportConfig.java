package com.finance.model;

import java.time.YearMonth;

public class UserReportConfig {
    private String ownerName;
    private YearMonth targetMonth;
    private boolean includeCategoryBreakdown;

    public UserReportConfig(String ownerName, YearMonth targetMonth, boolean includeCategoryBreakdown) {
        this.ownerName = ownerName;
        this.targetMonth = targetMonth;
        this.includeCategoryBreakdown = includeCategoryBreakdown;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public YearMonth getTargetMonth() {
        return targetMonth;
    }

    public boolean isIncludeCategoryBreakdown() {
        return includeCategoryBreakdown;
    }

    @Override
    public String toString() {
        return "UserReportConfig{" +
                "ownerName='" + ownerName + '\'' +
                ", targetMonth=" + targetMonth +
                ", includeCategoryBreakdown=" + includeCategoryBreakdown +
                '}';
    }
}