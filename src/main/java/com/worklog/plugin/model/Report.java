package com.worklog.plugin.model;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 报告实体（周报/月报/年报通用）
 */
public class Report {
    private ReportPeriod period;
    private int year;
    private int month;        // 1-12 (WEEK/MONTH 使用)
    private int weekOfYear;  // 1-52 (WEEK 使用)
    private LocalDate startDate;
    private LocalDate endDate;

    private int totalTasks;
    private int completedTasks;
    private Map<String, List<Task>> tasksByTag;

    private GitStats gitStats;
    private String summary;
    private String generatedAt;

    public Report() {}

    // Getters and Setters
    public ReportPeriod getPeriod() { return period; }
    public void setPeriod(ReportPeriod period) { this.period = period; }

    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }

    public int getMonth() { return month; }
    public void setMonth(int month) { this.month = month; }

    public int getWeekOfYear() { return weekOfYear; }
    public void setWeekOfYear(int weekOfYear) { this.weekOfYear = weekOfYear; }

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }

    public int getTotalTasks() { return totalTasks; }
    public void setTotalTasks(int totalTasks) { this.totalTasks = totalTasks; }

    public int getCompletedTasks() { return completedTasks; }
    public void setCompletedTasks(int completedTasks) { this.completedTasks = completedTasks; }

    public Map<String, List<Task>> getTasksByTag() { return tasksByTag; }
    public void setTasksByTag(Map<String, List<Task>> tasksByTag) { this.tasksByTag = tasksByTag; }

    public GitStats getGitStats() { return gitStats; }
    public void setGitStats(GitStats gitStats) { this.gitStats = gitStats; }

    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }

    public String getGeneratedAt() { return generatedAt; }
    public void setGeneratedAt(String generatedAt) { this.generatedAt = generatedAt; }
}
