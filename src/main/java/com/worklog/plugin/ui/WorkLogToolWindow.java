package com.worklog.plugin.ui;

import com.intellij.openapi.project.Project;
import com.intellij.ui.components.JBTabbedPane;
import com.worklog.plugin.WorkLogPluginInitializer;
import com.worklog.plugin.model.Report;
import com.worklog.plugin.model.Task;
import com.worklog.plugin.service.ReportService;
import com.worklog.plugin.service.TaskService;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.temporal.WeekFields;
import java.util.Locale;

/**
 * WorkLog 工具窗口 - 主界面
 */
public class WorkLogToolWindow {

    private final Project project;
    private final TaskService taskService;
    private final ReportService reportService;

    private JPanel mainPanel;
    private TaskListPanel taskListPanel;
    private ReportPanel reportPanel;

    public WorkLogToolWindow(Project project) {
        this.project = project;
        this.taskService = WorkLogPluginInitializer.getTaskService();
        this.reportService = WorkLogPluginInitializer.getReportService();

        initComponents();
    }

    private void initComponents() {
        mainPanel = new JPanel(new BorderLayout());

        JBTabbedPane tabbedPane = new JBTabbedPane();

        // 任务列表 Tab
        taskListPanel = new TaskListPanel(taskService);
        tabbedPane.addTab("任务", taskListPanel.getPanel());

        // 报告 Tab
        reportPanel = new ReportPanel(reportService);
        tabbedPane.addTab("周报", reportPanel.getPanel());

        mainPanel.add(tabbedPane, BorderLayout.CENTER);
    }

    public JPanel getPanel() {
        return mainPanel;
    }
}
