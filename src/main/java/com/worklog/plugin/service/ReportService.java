package com.worklog.plugin.service;

import com.worklog.plugin.model.*;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.TemporaryAdjusters;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 报告生成服务 - 核心业务逻辑
 */
public class ReportService {

    private final TaskService taskService;
    private final GitService gitService;

    public ReportService(TaskService taskService, GitService gitService) {
        this.taskService = taskService;
        this.gitService = gitService;
    }

    /**
     * 生成周报
     */
    public Report generateWeeklyReport(int year, int weekOfYear) {
        LocalDate weekStart = LocalDate.of(year, 1, 1)
                .with(TemporaryAdjusters.previousOrSame(DayOfWeek.MONDAY))
                .plusWeeks(weekOfYear - 1);
        LocalDate weekEnd = weekStart.plusDays(4); // 周五

        return generate(ReportPeriod.WEEK, year, weekOfYear, weekStart, weekEnd);
    }

    /**
     * 生成月报
     */
    public Report generateMonthlyReport(int year, int month) {
        LocalDate monthStart = LocalDate.of(year, month, 1);
        LocalDate monthEnd = monthStart.with(TemporaryAdjusters.lastDayOfMonth());

        return generate(ReportPeriod.MONTH, year, month, monthStart, monthEnd);
    }

    /**
     * 生成年报
     */
    public Report generateYearlyReport(int year) {
        LocalDate yearStart = LocalDate.of(year, 1, 1);
        LocalDate yearEnd = LocalDate.of(year, 12, 31);

        return generate(ReportPeriod.YEAR, year, 0, yearStart, yearEnd);
    }

    /**
     * 通用报告生成逻辑
     */
    private Report generate(ReportPeriod period, int year, int periodValue,
                           LocalDate startDate, LocalDate endDate) {

        // 1. 获取任务数据
        List<Task> allTasks = taskService.getAllTasks();
        List<Task> periodTasks = filterTasksByDateRange(allTasks, startDate, endDate);

        // 2. 按标签分组
        Map<String, List<Task>> tasksByTag = groupTasksByTag(periodTasks);

        // 3. Git 统计
        GitStats gitStats = gitService.getStats(startDate, endDate);

        // 4. 生成总结
        String summary = buildSummary(periodTasks, gitStats);

        // 5. 构建报告对象
        Report report = new Report();
        report.setPeriod(period);
        report.setYear(year);
        if (period == ReportPeriod.WEEK) {
            report.setWeekOfYear(periodValue);
        } else if (period == ReportPeriod.MONTH) {
            report.setMonth(periodValue);
        }
        report.setStartDate(startDate);
        report.setEndDate(endDate);
        report.setTotalTasks(periodTasks.size());
        report.setCompletedTasks((int) periodTasks.stream()
                .filter(t -> t.getStatus() == TaskStatus.DONE)
                .count());
        report.setTasksByTag(tasksByTag);
        report.setGitStats(gitStats);
        report.setSummary(summary);
        report.setGeneratedAt(LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));

        return report;
    }

    /**
     * 按日期范围筛选任务
     */
    private List<Task> filterTasksByDateRange(List<Task> tasks, LocalDate start, LocalDate end) {
        return tasks.stream()
                .filter(t -> {
                    LocalDateTime completed = t.getCompletedAt();
                    if (completed == null) {
                        // 未完成的任务看创建时间
                        completed = t.getCreatedAt();
                    }
                    LocalDate taskDate = completed.toLocalDate();
                    return !taskDate.isBefore(start) && !taskDate.isAfter(end);
                })
                .collect(Collectors.toList());
    }

    /**
     * 按标签分组任务
     */
    private Map<String, List<Task>> groupTasksByTag(List<Task> tasks) {
        return tasks.stream()
                .collect(Collectors.groupingBy(
                        t -> {
                            List<String> tags = t.getTags();
                            return (tags == null || tags.isEmpty()) ? "未分类" : tags.get(0);
                        }
                ));
    }

    /**
     * 构建总结文本
     */
    private String buildSummary(List<Task> tasks, GitStats git) {
        long done = tasks.stream()
                .filter(t -> t.getStatus() == TaskStatus.DONE)
                .count();

        return String.format(
                "本期共完成任务 %d 个，代码提交 %d 次，新增 +%d 行，删除 -%d 行。",
                done,
                git.getCommitCount(),
                git.getLinesAdded(),
                git.getLinesDeleted()
        );
    }

    /**
     * 转换为 Markdown 格式
     */
    public String toMarkdown(Report report) {
        StringBuilder sb = new StringBuilder();

        // 标题
        sb.append("# ").append(report.getPeriod().getLabel());
        sb.append(" - ").append(report.getYear());

        if (report.getPeriod() == ReportPeriod.WEEK) {
            sb.append("年第").append(report.getWeekOfYear()).append("周 (");
            sb.append(report.getStartDate().format(DateTimeFormatter.ofPattern("MM.dd")));
            sb.append(" ~ ");
            sb.append(report.getEndDate().format(DateTimeFormatter.ofPattern("MM.dd")));
            sb.append(")");
        } else if (report.getPeriod() == ReportPeriod.MONTH) {
            sb.append("年").append(report.getMonth()).append("月");
        }

        sb.append("\n\n");

        // 数据概览
        sb.append("## 📊 数据概览\n");
        sb.append("- 完成任务：").append(report.getCompletedTasks())
                .append(" / ").append(report.getTotalTasks()).append(" 个\n");
        sb.append("- 代码提交：").append(report.getGitStats().getCommitCount()).append(" 次\n");
        sb.append("- 代码行数：+").append(report.getGitStats().getLinesAdded());
        sb.append(" / -").append(report.getGitStats().getLinesDeleted()).append("\n\n");

        // 任务完成情况
        sb.append("## ✅ 任务完成情况\n");
        Map<String, List<Task>> byTag = report.getTasksByTag();
        if (byTag != null && !byTag.isEmpty()) {
            for (Map.Entry<String, List<Task>> entry : byTag.entrySet()) {
                sb.append("### ").append(entry.getKey()).append(" (").append(entry.getValue().size()).append(")\n");
                for (Task task : entry.getValue()) {
                    sb.append("- [").append(getStatusIcon(task.getStatus())).append("] ");
                    sb.append(task.getTitle());
                    if (task.getPriority() == Priority.HIGH) {
                        sb.append(" 🔥");
                    }
                    sb.append("\n");
                }
                sb.append("\n");
            }
        }

        // Git 提交记录
        sb.append("## 🔗 代码提交记录\n");
        sb.append("```\n");
        List<GitStats.GitCommit> commits = report.getGitStats().getCommits();
        if (commits != null) {
            for (GitStats.GitCommit commit : commits) {
                sb.append(commit.getShortHash())
                        .append(" - ")
                        .append(commit.getMessage())
                        .append("\n");
            }
        }
        sb.append("```\n\n");

        // 总结
        sb.append("---\n");
        sb.append("*Generated by WorkLog Plugin | ")
                .append(report.getGeneratedAt())
                .append("*\n");

        return sb.toString();
    }

    private String getStatusIcon(TaskStatus status) {
        switch (status) {
            case DONE:
                return "Done";
            case IN_PROGRESS:
                return "IP";
            default:
                return "Todo";
        }
    }
}
