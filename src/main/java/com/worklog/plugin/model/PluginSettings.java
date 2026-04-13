package com.worklog.plugin.model;

/**
 * 插件设置
 */
public class PluginSettings {

    // 存储设置
    private StorageManager.StorageType storageType = StorageManager.StorageType.PROJECT;
    private String customStoragePath = "";

    // 提醒设置
    private boolean enableDailyReminder = true;
    private int reminderHour = 17;
    private int reminderMinute = 0;
    private boolean enableDueDateReminder = true;
    private int dueDateReminderHours = 24;

    // 周报设置
    private boolean autoSaveReport = true;

    // Getters and Setters
    public StorageManager.StorageType getStorageType() { return storageType; }
    public void setStorageType(StorageManager.StorageType storageType) { this.storageType = storageType; }

    public String getCustomStoragePath() { return customStoragePath; }
    public void setCustomStoragePath(String customStoragePath) { this.customStoragePath = customStoragePath; }

    public boolean isEnableDailyReminder() { return enableDailyReminder; }
    public void setEnableDailyReminder(boolean enableDailyReminder) { this.enableDailyReminder = enableDailyReminder; }

    public int getReminderHour() { return reminderHour; }
    public void setReminderHour(int reminderHour) { this.reminderHour = reminderHour; }

    public int getReminderMinute() { return reminderMinute; }
    public void setReminderMinute(int reminderMinute) { this.reminderMinute = reminderMinute; }

    public boolean isEnableDueDateReminder() { return enableDueDateReminder; }
    public void setEnableDueDateReminder(boolean enableDueDateReminder) { this.enableDueDateReminder = enableDueDateReminder; }

    public int getDueDateReminderHours() { return dueDateReminderHours; }
    public void setDueDateReminderHours(int dueDateReminderHours) { this.dueDateReminderHours = dueDateReminderHours; }

    public boolean isAutoSaveReport() { return autoSaveReport; }
    public void setAutoSaveReport(boolean autoSaveReport) { this.autoSaveReport = autoSaveReport; }
}
