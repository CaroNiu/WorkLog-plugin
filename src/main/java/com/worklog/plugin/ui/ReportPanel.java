package com.worklog.plugin.ui;

import com.worklog.plugin.model.Report;
import com.worklog.plugin.model.ReportPeriod;
import com.worklog.plugin.service.ReportService;
import com.worklog.plugin.storage.StorageManager;

import javax.swing.*;
import java.awt.*;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.StringSelection;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.WeekFields;
import java.util.Locale;

/**
 * 报告生成面板
 */
public class ReportPanel {

    private final ReportService reportService;
    private final StorageManager storageManager;
    private final Path baseDir;
    private JPanel panel;

    private JComboBox<String> periodCombo;     // 周报/月报/年报
    private JSpinner yearSpinner;
    private JSpinner periodSpinner;            // 周数或月份
    private JTextArea previewArea;
    private JButton generateButton;
    private JButton copyButton;
    private JButton saveButton;
    private JButton historyButton;

    public ReportPanel(ReportService reportService, StorageManager storageManager, Path baseDir) {
        this.reportService = reportService;
        this.storageManager = storageManager;
        this.baseDir = baseDir;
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

        historyButton = new JButton("历史报告");
        historyButton.addActionListener(e -> showHistory());

        controlPanel.add(new JLabel("类型:"));
        controlPanel.add(periodCombo);
        controlPanel.add(new JLabel("年份:"));
        controlPanel.add(yearSpinner);
        controlPanel.add(new JLabel("周/月份:"));
        controlPanel.add(periodSpinner);
        controlPanel.add(generateButton);
        controlPanel.add(copyButton);
        controlPanel.add(saveButton);
        controlPanel.add(historyButton);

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
        if (currentReport == null) {
            return;
        }

        // 生成文件名
        String filename = generateFilename(currentReport);
        String markdown = reportService.toMarkdown(currentReport);

        // 询问保存方式
        String[] options = {"保存到项目目录", "另存为..."};
        int choice = JOptionPane.showOptionDialog(panel,
                "选择保存方式",
                "保存周报",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                options,
                options[0]);

        if (choice == 0) {
            // 保存到项目目录
            try {
                storageManager.saveReport(markdown, filename, baseDir);
                JOptionPane.showMessageDialog(panel,
                        "已保存到: " + baseDir.resolve("reports").resolve(filename),
                        "保存成功",
                        JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(panel,
                        "保存失败: " + e.getMessage(),
                        "错误",
                        JOptionPane.ERROR_MESSAGE);
            }
        } else if (choice == 1) {
            // 另存为
            JFileChooser chooser = new JFileChooser();
            chooser.setDialogTitle("保存周报");
            chooser.setSelectedFile(new File(filename));

            int result = chooser.showSaveDialog(panel);
            if (result == JFileChooser.APPROVE_OPTION) {
                File file = chooser.getSelectedFile();
                try {
                    Files.writeString(file.toPath(), markdown,
                            StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
                    JOptionPane.showMessageDialog(panel,
                            "已保存到: " + file.getAbsolutePath(),
                            "保存成功",
                            JOptionPane.INFORMATION_MESSAGE);
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(panel,
                            "保存失败: " + e.getMessage(),
                            "错误",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }

    private String generateFilename(Report report) {
        String prefix;
        switch (report.getPeriod()) {
            case WEEK:
                prefix = String.format("week-%d-W%02d", report.getYear(), report.getWeekOfYear());
                break;
            case MONTH:
                prefix = String.format("month-%d-%02d", report.getYear(), report.getMonth());
                break;
            case YEAR:
                prefix = String.format("year-%d", report.getYear());
                break;
            default:
                prefix = "report";
        }
        return prefix + ".md";
    }

    private void showHistory() {
        // 列出历史报告
        java.util.List<String> reports = storageManager.listReports(baseDir);

        if (reports.isEmpty()) {
            JOptionPane.showMessageDialog(panel,
                    "暂无历史报告",
                    "历史报告",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        // 显示报告列表对话框
        String selected = (String) JOptionPane.showInputDialog(panel,
                "选择要查看的报告:",
                "历史报告",
                JOptionPane.QUESTION_MESSAGE,
                null,
                reports.toArray(),
                reports.get(0));

        if (selected != null) {
            try {
                Path reportFile = baseDir.resolve("reports").resolve(selected);
                String content = Files.readString(reportFile);
                previewArea.setText(content);
                saveButton.setEnabled(true);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(panel,
                        "读取失败: " + e.getMessage(),
                        "错误",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public JPanel getPanel() {
        return panel;
    }
}
