package com.worklog.plugin.ui;

import com.intellij.openapi.project.Project;
import com.intellij.openapi.project.ProjectManager;
import com.intellij.ui.components.JBTabbedPane;
import com.worklog.plugin.WorkLogPluginInitializer;
import com.worklog.plugin.model.Report;
import com.worklog.plugin.model.Task;
import com.worklog.plugin.service.ReportService;
import com.worklog.plugin.service.SettingsService;
import com.worklog.plugin.service.TaskService;
import com.worklog.plugin.storage.StorageManager;

import javax.swing.*;
import java.awt.*;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * WorkLog 工具窗口 - 主界面
 */
public class WorkLogToolWindow {

    private final Project project;
    private final TaskService taskService;
    private final ReportService reportService;
    private final SettingsService settingsService;
    private final StorageManager storageManager;
    private final Path baseDir;

    private JPanel mainPanel;
    private TaskListPanel taskListPanel;
    private ReportPanel reportPanel;

    public WorkLogToolWindow(Project project) {
        this.project = project;

        // 获取项目路径
        String projectPath = getProjectPath(project);
        Path projectDir = Paths.get(projectPath);

        // 初始化存储管理器
        settingsService = WorkLogPluginInitializer.getSettingsService();
        storageManager = new StorageManager(
                settingsService.getSettings().getStorageType(),
                settingsService.getSettings().getCustomStoragePath()
        );
        baseDir = storageManager.getBaseDir(projectPath);

        // 初始化服务
        taskService = new TaskService(storageManager, baseDir);
        reportService = WorkLogPluginInitializer.getReportService();

        initComponents();
    }

    private String getProjectPath(Project project) {
        // 从 Project 获取基础路径
        try {
            var basePath = project.getBasePath();
            if (basePath != null) {
                return basePath;
            }
        } catch (Exception e) {
            // 忽略
        }
        // 默认为当前目录
        return System.getProperty("user.dir");
    }

    private void initComponents() {
        mainPanel = new JPanel(new BorderLayout());

        JBTabbedPane tabbedPane = new JBTabbedPane();

        // 任务列表 Tab
        taskListPanel = new TaskListPanel(taskService);
        tabbedPane.addTab("任务", taskListPanel.getPanel());

        // 报告 Tab
        reportPanel = new ReportPanel(reportService, storageManager, baseDir);
        tabbedPane.addTab("周报", reportPanel.getPanel());

        // 设置 Tab
        SettingsPanel settingsPanel = new SettingsPanel(settingsService);
        tabbedPane.addTab("设置", settingsPanel);

        mainPanel.add(tabbedPane, BorderLayout.CENTER);
    }

    public JPanel getPanel() {
        return mainPanel;
    }
}
