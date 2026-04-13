package com.worklog.plugin;

import com.intellij.openapi.application.ApplicationAdapter;
import com.intellij.openapi.application.ApplicationManager;
import com.worklog.plugin.service.GitService;
import com.worklog.plugin.service.ReportService;
import com.worklog.plugin.service.SettingsService;
import com.worklog.plugin.service.TaskService;
import com.worklog.plugin.storage.StorageManager;

import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * 插件初始化器 - 管理全局服务实例
 */
public class WorkLogPluginInitializer extends ApplicationAdapter {

    private static TaskService taskService;
    private static GitService gitService;
    private static ReportService reportService;
    private static StorageManager storageManager;
    private static SettingsService settingsService;

    public static void initialize(Path projectPath) {
        // 初始化设置服务
        settingsService = new SettingsService(projectPath);

        // 初始化存储管理器
        storageManager = new StorageManager(
                settingsService.getSettings().getStorageType(),
                settingsService.getSettings().getCustomStoragePath()
        );

        Path baseDir = storageManager.getBaseDir(projectPath.toString());

        // 初始化各服务
        taskService = new TaskService(storageManager, baseDir);
        gitService = new GitService(projectPath.toString());
        reportService = new ReportService(taskService, gitService);
    }

    public static TaskService getTaskService() {
        return taskService;
    }

    public static GitService getGitService() {
        return gitService;
    }

    public static ReportService getReportService() {
        return reportService;
    }

    public static StorageManager getStorageManager() {
        return storageManager;
    }

    public static SettingsService getSettingsService() {
        return settingsService;
    }
}
