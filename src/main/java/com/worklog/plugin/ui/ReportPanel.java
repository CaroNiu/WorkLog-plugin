package com.worklog.plugin.ui;

import com.worklog.plugin.model.Report;
import com.worklog.plugin.model.ReportPeriod;
import com.worklog.plugin.service.ReportService;

import javax.swing.*;
import java.awt.*;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.StringSelection;
import java.time.LocalDate;
import java.time.temporal.WeekFields;
import java.util.Locale;

/**
 * 报告生成面板
 */
public class ReportPanel {

    private final ReportService reportService;
    private JPanel panel;

    private JComboBox<String> periodCombo;     // 周报/月报/年报
    private JSpinner yearSpinner;
    private JSpinner periodSpinner;            // 周数或月份
    private JTextArea previewArea;
    private JButton generateButton;
    private JButton copyButton;
    private JButton saveButton;

    public ReportPanel(ReportService reportService) {
        this.reportService = reportService;
        initComponents();
    }

    private void initComponents() {
        panel = new JPanel(new BorderLayout());

        // 顶部控制栏
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        // 报表类型选择
        periodCombo = new JComboBox<>(new String[]{"周报", "月报", "年报"});
        periodCombo.addActionListener(e -> updatePeriodSpinner());

        // 年份
        int currentYear = LocalDate.now().getYear();
        SpinnerModel yearModel = new SpinnerNumberModel(currentYear, 2020, 2030, 1);
        yearSpinner = new JSpinner(yearModel);

        // 周数/月份
        int currentWeek = LocalDate.now().get(WeekFields.of(Locale.getDefault()).weekOfYear());
        SpinnerModel weekModel = new SpinnerNumberModel(currentWeek, 1, 52, 1);
        periodSpinner = new JSpinner(weekModel);

        // 按钮
        generateButton = new JButton("生成报告");
        generateButton.addActionListener(e -> generateReport());

        copyButton = new JButton("复制到剪贴板");
        copyButton.addActionListener(e -> copyToClipboard());
        copyButton.setEnabled(false);

        saveButton = new JButton("保存");
        saveButton.addActionListener(e -> saveReport());
        saveButton.setEnabled(false);

        controlPanel.add(new JLabel("类型:"));
        controlPanel.add(periodCombo);
        controlPanel.add(new JLabel("年份:"));
        controlPanel.add(yearSpinner);
        controlPanel.add(new JLabel("周/月份:"));
        controlPanel.add(periodSpinner);
        controlPanel.add(generateButton);
        controlPanel.add(copyButton);
        controlPanel.add(saveButton);

        // 预览区
        previewArea = new JTextArea();
        previewArea.setEditable(false);
        previewArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        previewArea.setText("点击「生成报告」查看周报内容...");

        JScrollPane scrollPane = new JScrollPane(previewArea);

        panel.add(controlPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
    }

    private void updatePeriodSpinner() {
        String selected = (String) periodCombo.getSelectedItem();
        SpinnerModel model;

        if ("周报".equals(selected)) {
            int currentWeek = LocalDate.now().getWeekOfWeekBasedYear();
            model = new SpinnerNumberModel(currentWeek, 1, 52, 1);
        } else if ("月报".equals(selected)) {
            int currentMonth = LocalDate.now().getMonthValue();
            model = new SpinnerNumberModel(currentMonth, 1, 12, 1);
        } else {
            // 年报不需要周/月份选择
            model = new SpinnerNumberModel(1, 1, 1, 1);
        }

        periodSpinner.setModel(model);
    }

    private Report currentReport;

    private void generateReport() {
        try {
            int year = (int) yearSpinner.getValue();
            int period = (int) periodSpinner.getValue();
            String selected = (String) periodCombo.getSelectedItem();

            Report report;
            if ("周报".equals(selected)) {
                report = reportService.generateWeeklyReport(year, period);
            } else if ("月报".equals(selected)) {
                report = reportService.generateMonthlyReport(year, period);
            } else {
                report = reportService.generateYearlyReport(year);
            }

            currentReport = report;
            String markdown = reportService.toMarkdown(report);
            previewArea.setText(markdown);

            copyButton.setEnabled(true);
            saveButton.setEnabled(true);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(panel,
                    "生成报告失败: " + e.getMessage(),
                    "错误",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void copyToClipboard() {
        if (currentReport != null) {
            String markdown = reportService.toMarkdown(currentReport);
            StringSelection selection = new StringSelection(markdown);
            Clipboard clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
            clipboard.setContents(selection, null);

            JOptionPane.showMessageDialog(panel,
                    "已复制到剪贴板",
                    "提示",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void saveReport() {
        if (currentReport != null) {
            // TODO: 实现保存到文件
            JOptionPane.showMessageDialog(panel,
                    "保存功能开发中...",
                    "提示",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    public JPanel getPanel() {
        return panel;
    }
}
