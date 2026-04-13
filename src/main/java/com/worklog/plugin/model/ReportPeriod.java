package com.worklog.plugin.model;

public enum ReportPeriod {
    WEEK("周报"),
    MONTH("月报"),
    YEAR("年报");

    private final String label;

    ReportPeriod(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
