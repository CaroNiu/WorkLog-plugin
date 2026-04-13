package com.worklog.plugin.ui;

import com.worklog.plugin.model.PluginSettings;
import com.worklog.plugin.service.SettingsService;
import com.worklog.plugin.storage.StorageManager;

import javax.swing.*;
import java.awt.*;

/**
 * 设置页面
 */
public class SettingsPanel extends JPanel {

    private final SettingsService settingsService;

    // 存储设置
    private ButtonGroup storageGroup;
    private JRadioButton storageProjectRadio;
    private JRadioButton storageUserHomeRadio;
    private JRadioButton storageCustomRadio;
    private JTextField customPathField;
    private JButton browseButton;

    // 提醒设置
    private JCheckBox enableDailyReminderCheck;
    private JSpinner reminderHourSpinner;
    private JSpinner reminderMinuteSpinner;
    private JCheckBox enableDueDateReminderCheck;
    private JSpinner dueDateHoursSpinner;

    // 周报设置
    private JCheckBox autoSaveReportCheck;

    public SettingsPanel(SettingsService settingsService) {
        this.settingsService = settingsService;
        initComponents();
        loadSettings();
    }

    private void initComponents() {
        setLayout(new BorderLayout());

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        // 存储设置
        content.add(createStorageSection());

        content.add(Box.createVerticalStrut(16));
        content.add(createDivider());

        // 提醒设置
        content.add(Box.createVerticalStrut(16));
        content.add(createReminderSection());

        content.add(Box.createVerticalStrut(16));
        content.add(createDivider());

        // 周报设置
        content.add(Box.createVerticalStrut(16));
        content.add(createReportSection());

        // 保存按钮
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton saveButton = new JButton("保存设置");
        JButton resetButton = new JButton("重置");

        saveButton.addActionListener(e -> saveSettings());
        resetButton.addActionListener(e -> resetSettings());

        buttonPanel.add(resetButton);
        buttonPanel.add(saveButton);

        content.add(Box.createVerticalStrut(16));
        content.add(buttonPanel);

        JScrollPane scrollPane = new JScrollPane(content);
        add(scrollPane, BorderLayout.CENTER);
    }

    private JPanel createStorageSection() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createTitledBorder("存储设置"));

        storageGroup = new ButtonGroup();

        storageProjectRadio = new JRadioButton("项目目录 (推荐)");
        storageUserHomeRadio = new JRadioButton("用户主目录 (~/.worklog)");
        storageCustomRadio = new JRadioButton("自定义路径:");

        storageGroup.add(storageProjectRadio);
        storageGroup.add(storageUserHomeRadio);
        storageGroup.add(storageCustomRadio);

        JPanel customPathPanel = new JPanel(new BorderLayout(5, 0));
        customPathField = new JTextField(30);
        browseButton = new JButton("浏览...");
        browseButton.addActionListener(e -> browseCustomPath());

        customPathPanel.add(customPathField, BorderLayout.CENTER);
        customPathPanel.add(browseButton, BorderLayout.EAST);

        panel.add(storageProjectRadio);
        panel.add(storageUserHomeRadio);
        panel.add(storageCustomRadio);
        panel.add(Box.createVerticalStrut(4));
        panel.add(customPathPanel);

        return panel;
    }

    private JPanel createReminderSection() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createTitledBorder("提醒设置"));

        // 每日提醒
        enableDailyReminderCheck = new JCheckBox("启用每日提醒");

        JPanel dailyTimePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        dailyTimePanel.add(new JLabel("提醒时间:"));
        reminderHourSpinner = new JSpinner(new SpinnerNumberModel(17, 0, 23, 1));
        dailyTimePanel.add(reminderHourSpinner);
        dailyTimePanel.add(new JLabel(":"));
        reminderMinuteSpinner = new JSpinner(new SpinnerNumberModel(0, 0, 59, 1));
        dailyTimePanel.add(reminderMinuteSpinner);

        // 截止日期提醒
        enableDueDateReminderCheck = new JCheckBox("启用任务截止日期提醒");

        JPanel dueDatePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        dueDatePanel.add(new JLabel("提前:"));
        dueDateHoursSpinner = new JSpinner(new SpinnerNumberModel(24, 1, 168, 1));
        dueDatePanel.add(dueDateHoursSpinner);
        dueDatePanel.add(new JLabel("小时提醒"));

        panel.add(enableDailyReminderCheck);
        panel.add(Box.createVerticalStrut(4));
        panel.add(dailyTimePanel);
        panel.add(Box.createVerticalStrut(8));
        panel.add(enableDueDateReminderCheck);
        panel.add(Box.createVerticalStrut(4));
        panel.add(dueDatePanel);

        return panel;
    }

    private JPanel createReportSection() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createTitledBorder("周报设置"));

        autoSaveReportCheck = new JCheckBox("自动保存生成的周报到历史记录");

        panel.add(autoSaveReportCheck);

        return panel;
    }

    private JSeparator createDivider() {
        JSeparator separator = new JSeparator();
        separator.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        return separator;
    }

    private void browseCustomPath() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        chooser.setDialogTitle("选择存储目录");

        int result = chooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            customPathField.setText(chooser.getSelectedFile().getAbsolutePath());
        }
    }

    private void loadSettings() {
        PluginSettings settings = settingsService.getSettings();

        // 存储设置
        switch (settings.getStorageType()) {
            case PROJECT:
                storageProjectRadio.setSelected(true);
                break;
            case USER_HOME:
                storageUserHomeRadio.setSelected(true);
                break;
            case CUSTOM:
                storageCustomRadio.setSelected(true);
                break;
        }
        customPathField.setText(settings.getCustomStoragePath());

        // 提醒设置
        enableDailyReminderCheck.setSelected(settings.isEnableDailyReminder());
        reminderHourSpinner.setValue(settings.getReminderHour());
        reminderMinuteSpinner.setValue(settings.getReminderMinute());
        enableDueDateReminderCheck.setSelected(settings.isEnableDueDateReminder());
        dueDateHoursSpinner.setValue(settings.getDueDateReminderHours());

        // 周报设置
        autoSaveReportCheck.setSelected(settings.isAutoSaveReport());
    }

    private void saveSettings() {
        PluginSettings settings = new PluginSettings();

        // 存储设置
        if (storageProjectRadio.isSelected()) {
            settings.setStorageType(StorageManager.StorageType.PROJECT);
        } else if (storageUserHomeRadio.isSelected()) {
            settings.setStorageType(StorageManager.StorageType.USER_HOME);
        } else if (storageCustomRadio.isSelected()) {
            settings.setStorageType(StorageManager.StorageType.CUSTOM);
        }
        settings.setCustomStoragePath(customPathField.getText().trim());

        // 提醒设置
        settings.setEnableDailyReminder(enableDailyReminderCheck.isSelected());
        settings.setReminderHour((int) reminderHourSpinner.getValue());
        settings.setReminderMinute((int) reminderMinuteSpinner.getValue());
        settings.setEnableDueDateReminder(enableDueDateReminderCheck.isSelected());
        settings.setDueDateReminderHours((int) dueDateHoursSpinner.getValue());

        // 周报设置
        settings.setAutoSaveReport(autoSaveReportCheck.isSelected());

        settingsService.saveSettings(settings);

        JOptionPane.showMessageDialog(this, "设置已保存", "提示", JOptionPane.INFORMATION_MESSAGE);
    }

    private void resetSettings() {
        int result = JOptionPane.showConfirmDialog(this,
                "确定要重置为默认设置吗？",
                "确认重置",
                JOptionPane.YES_NO_OPTION);

        if (result == JOptionPane.YES_OPTION) {
            settingsService.resetToDefault();
            loadSettings();
            JOptionPane.showMessageDialog(this, "已重置为默认设置", "提示", JOptionPane.INFORMATION_MESSAGE);
        }
    }
}
