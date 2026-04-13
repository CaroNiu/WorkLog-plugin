package com.worklog.plugin.ui;

import com.worklog.plugin.model.Priority;
import com.worklog.plugin.model.Task;
import com.worklog.plugin.model.TaskStatus;
import com.worklog.plugin.service.TaskService;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 任务编辑 Dialog
 */
public class TaskEditDialog extends JDialog {

    private final TaskService taskService;
    private final Task task;
    private final boolean isNew;

    private JTextField titleField;
    private JTextArea descriptionArea;
    private JComboBox<TaskStatus> statusCombo;
    private JComboBox<Priority> priorityCombo;
    private JTextField tagsField;
    private JTextField dueDateField;

    private boolean confirmed = false;

    public TaskEditDialog(Frame parent, TaskService taskService, Task task) {
        super(parent, task == null ? "添加任务" : "编辑任务", true);
        this.taskService = taskService;
        this.task = task != null ? task : new Task();
        this.isNew = (task == null);

        initComponents();
        pack();
        setLocationRelativeTo(parent);
    }

    private void initComponents() {
        JPanel content = new JPanel(new GridBagLayout());
        content.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // 标题
        gbc.gridx = 0;
        gbc.gridy = 0;
        content.add(new JLabel("标题:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        titleField = new JTextField(25);
        titleField.setText(task.getTitle() != null ? task.getTitle() : "");
        content.add(titleField, gbc);

        // 描述
        gbc.gridx = 0;
        gbc.gridy++;
        gbc.weightx = 0;
        content.add(new JLabel("描述:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        descriptionArea = new JTextArea(4, 25);
        descriptionArea.setText(task.getDescription() != null ? task.getDescription() : "");
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        content.add(new JScrollPane(descriptionArea), gbc);

        // 状态
        gbc.gridx = 0;
        gbc.gridy++;
        gbc.weightx = 0;
        content.add(new JLabel("状态:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        statusCombo = new JComboBox<>(TaskStatus.values());
        statusCombo.setSelectedItem(task.getStatus() != null ? task.getStatus() : TaskStatus.TODO);
        content.add(statusCombo, gbc);

        // 优先级
        gbc.gridx = 0;
        gbc.gridy++;
        gbc.weightx = 0;
        content.add(new JLabel("优先级:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        priorityCombo = new JComboBox<>(Priority.values());
        priorityCombo.setSelectedItem(task.getPriority() != null ? task.getPriority() : Priority.MEDIUM);
        content.add(priorityCombo, gbc);

        // 标签
        gbc.gridx = 0;
        gbc.gridy++;
        gbc.weightx = 0;
        content.add(new JLabel("标签:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        String tags = task.getTags() != null ? String.join(", ", task.getTags()) : "";
        tagsField = new JTextField(tags);
        tagsField.setToolTipText("多个标签用逗号分隔");
        content.add(tagsField, gbc);

        // 截止日期
        gbc.gridx = 0;
        gbc.gridy++;
        gbc.weightx = 0;
        content.add(new JLabel("截止日期:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        String dueDate = task.getDueDate() != null 
                ? task.getDueDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
                : "";
        dueDateField = new JTextField(dueDate);
        dueDateField.setToolTipText("格式: yyyy-MM-dd HH:mm (可选)");
        content.add(dueDateField, gbc);

        // 完成时间（仅显示）
        if (!isNew && task.getCompletedAt() != null) {
            gbc.gridx = 0;
            gbc.gridy++;
            gbc.weightx = 0;
            content.add(new JLabel("完成时间:"), gbc);

            gbc.gridx = 1;
            gbc.weightx = 1.0;
            JLabel completedLabel = new JLabel(task.getCompletedAt().format(
                    DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            completedLabel.setForeground(new Color(0, 128, 0));
            content.add(completedLabel, gbc);
        }

        // 按钮
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton cancelButton = new JButton("取消");
        JButton saveButton = new JButton(isNew ? "添加" : "保存");

        cancelButton.addActionListener(e -> dispose());
        saveButton.addActionListener(e -> saveTask());

        // 回车保存
        getRootPane().setDefaultButton(saveButton);

        buttonPanel.add(cancelButton);
        buttonPanel.add(saveButton);

        gbc.gridx = 0;
        gbc.gridy++;
        gbc.gridwidth = 2;
        gbc.weightx = 0;
        content.add(buttonPanel, gbc);

        setContentPane(content);
    }

    private void saveTask() {
        // 验证
        String title = titleField.getText().trim();
        if (title.isEmpty()) {
            JOptionPane.showMessageDialog(this, "标题不能为空", "验证错误", JOptionPane.ERROR_MESSAGE);
            titleField.requestFocus();
            return;
        }

        // 更新任务
        task.setTitle(title);
        task.setDescription(descriptionArea.getText().trim());
        task.setStatus((TaskStatus) statusCombo.getSelectedItem());
        task.setPriority((Priority) priorityCombo.getSelectedItem());

        // 标签
        String tagsText = tagsField.getText().trim();
        if (!tagsText.isEmpty()) {
            task.setTags(List.of(tagsText.split(",")));
        } else {
            task.setTags(null);
        }

        // 截止日期
        String dueDateText = dueDateField.getText().trim();
        if (!dueDateText.isEmpty()) {
            try {
                task.setDueDate(LocalDateTime.parse(dueDateText, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "截止日期格式错误，请使用 yyyy-MM-dd HH:mm", "验证错误", JOptionPane.ERROR_MESSAGE);
                dueDateField.requestFocus();
                return;
            }
        } else {
            task.setDueDate(null);
        }

        // 保存
        if (isNew) {
            taskService.addTask(task);
        } else {
            taskService.updateTask(task);
        }

        confirmed = true;
        dispose();
    }

    public boolean isConfirmed() {
        return confirmed;
    }

    public Task getTask() {
        return task;
    }
}
