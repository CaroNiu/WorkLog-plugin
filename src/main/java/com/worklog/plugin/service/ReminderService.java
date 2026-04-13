package com.worklog.plugin.service;

import com.worklog.plugin.model.PluginSettings;
import com.worklog.plugin.model.Task;
import com.worklog.plugin.model.TaskStatus;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * 提醒服务
 */
public class ReminderService {

    private final TaskService taskService;
    private final SettingsService settingsService;
    private final Project project;
    private final ScheduledExecutorService scheduler;

    public ReminderService(TaskService taskService, SettingsService settingsService, Project project) {
        this.taskService = taskService;
        this.settingsService = settingsService;
        this.project = project;
        this.scheduler = Executors.newSingleThreadScheduledExecutor();
    }

    /**
     * 启动提醒服务
     */
    public void start() {
        PluginSettings settings = settingsService.getSettings();

        // 每日提醒
        if (settings.isEnableDailyReminder()) {
            scheduleDailyReminder(settings.getReminderHour(), settings.getReminderMinute());
        }

        // 截止日期提醒
        if (settings.isEnableDueDateReminder()) {
            scheduleDueDateReminderCheck(settings.getDueDateReminderHours());
        }
    }

    /**
     * 停止提醒服务
     */
    public void stop() {
        scheduler.shutdown();
    }

    /**
     * 每日提醒调度
     */
    private void scheduleDailyReminder(int hour, int minute) {
        // 计算下次提醒时间
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime nextReminder = now.toLocalDate().atTime(hour, minute);

        if (now.isAfter(nextReminder)) {
            nextReminder = nextReminder.plusDays(1);
        }

        long initialDelay = java.time.Duration.between(now, nextReminder).toMillis();

        scheduler.scheduleAtFixedRate(() -> {
            showDailyReminder();
        }, initialDelay, 24 * 60 * 60 * 1000, TimeUnit.MILLISECONDS);
    }

    /**
     * 截止日期提醒检查（每小时检查一次）
     */
    private void scheduleDueDateReminderCheck(int hoursBefore) {
        scheduler.scheduleAtFixedRate(() -> {
            checkDueDateReminders(hoursBefore);
        }, 0, 1, TimeUnit.HOURS);
    }

    /**
     * 显示每日提醒
     */
    private void showDailyReminder() {
        List<Task> tasks = taskService.getTasksByStatus(TaskStatus.TODO);
        List<Task> inProgress = taskService.getTasksByStatus(TaskStatus.IN_PROGRESS);

        int total = tasks.size() + inProgress.size();

        if (total > 0) {
            String message = String.format(
                    "📋 你有 %d 个任务待完成\n" +
                    "- 待处理: %d\n" +
                    "- 进行中: %d",
                    total, tasks.size(), inProgress.size()
            );

            showNotification("每日任务提醒", message);
        }
    }

    /**
     * 检查截止日期提醒
     */
    private void checkDueDateReminders(int hoursBefore) {
        List<Task> allTasks = taskService.getAllTasks();
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime threshold = now.plusHours(hoursBefore);

        for (Task task : allTasks) {
            if (task.getStatus() == TaskStatus.DONE) {
                continue;
            }

            LocalDateTime dueDate = task.getDueDate();
            if (dueDate != null && dueDate.isBefore(threshold) && dueDate.isAfter(now)) {
                long hours = java.time.Duration.between(now, dueDate).toHours();
                showNotification(
                        "任务截止提醒",
                        String.format("🔥 任务「%s」即将到期（还剩 %d 小时）", task.getTitle(), hours)
                );
            }
        }
    }

    /**
     * 显示 IDE 通知
     */
    private void showNotification(String title, String content) {
        try {
            // 使用反射调用 IDEA 通知 API，避免编译依赖问题
            Class<?> notificationManagerClass = Class.forName("com.intellij.notification.NotificationGroup");
            var notificationGroup = notificationManagerClass.getMethod("getInstance", String.class).invoke(null, "WorkLog");

            Class<?> notificationTypeClass = Class.forName("com.intellij.notification.NotificationType");
            Object infoType = notificationTypeClass.getField("INFORMATION").get(null);

            var notification = notificationGroup.getClass()
                    .getMethod("createNotification", String.class, String.class, notificationTypeClass)
                    .invoke(notificationGroup, title, content, infoType);

            Class<?> notifierClass = Class.forName("com.intellij.notification.NotificationsManager");
            var notifier = notifierClass.getMethod("getNotificationManager", com.intellij.openapi.project.Project.class)
                    .invoke(null, project);

            notifierClass.getMethod("showNotification", notification.getClass()).invoke(notifier, notification);

        } catch (Exception e) {
            // 如果通知失败，静默忽略
            System.err.println("显示通知失败: " + e.getMessage());
        }
    }
}

// 简化版 Project 接口占位
interface Project {
    String getName();
}
