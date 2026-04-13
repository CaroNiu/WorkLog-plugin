package com.worklog.plugin.ui;

import com.worklog.plugin.model.Task;
import com.worklog.plugin.model.TaskStatus;
import com.worklog.plugin.model.Priority;
import com.worklog.plugin.service.TaskService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

/**
 * 任务列表面板
 */
public class TaskListPanel {

    private final TaskService taskService;
    private JPanel panel;
    private JTable taskTable;
    private DefaultTableModel tableModel;
    private JButton addButton;
    private JButton completeButton;
    private JButton deleteButton;

    public TaskListPanel(TaskService taskService) {
        this.taskService = taskService;
        initComponents();
        loadTasks();
    }

    private void initComponents() {
        panel = new JPanel(new BorderLayout());

        // 工具栏
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        addButton = new JButton("+ 添加任务");
        completeButton = new JButton("✓ 完成任务");
        deleteButton = new JButton("✕ 删除");

        addButton.addActionListener(e -> showAddTaskDialog());
        completeButton.addActionListener(e -> completeSelectedTask());
        deleteButton.addActionListener(e -> deleteSelectedTask());

        toolbar.add(addButton);
        toolbar.add(completeButton);
        toolbar.add(deleteButton);

        // 任务表格
        String[] columns = {"状态", "标题", "优先级", "标签", "完成时间"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        taskTable = new JTable(tableModel);
        taskTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // 双击编辑
        taskTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    editSelectedTask();
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(taskTable);

        panel.add(toolbar, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
    }

    private void loadTasks() {
        tableModel.setRowCount(0);
        List<Task> tasks = taskService.getAllTasks();

        for (Task task : tasks) {
            Object[] row = {
                getStatusLabel(task.getStatus()),
                task.getTitle(),
                getPriorityLabel(task.getPriority()),
                task.getTags() != null ? String.join(", ", task.getTags()) : "",
                task.getCompletedAt() != null ?
                    task.getCompletedAt().toLocalDate().toString() : ""
            };
            tableModel.addRow(row);
        }
    }

    private String getStatusLabel(TaskStatus status) {
        switch (status) {
            case DONE: return "✅";
            case IN_PROGRESS: return "🔄";
            default: return "📋";
        }
    }

    private String getPriorityLabel(Priority priority) {
        switch (priority) {
            case HIGH: return "🔥高";
            case LOW: return "⬇低";
            default: return "▸中";
        }
    }

    private void showAddTaskDialog() {
        JTextField titleField = new JTextField(20);
        JTextArea descArea = new JTextArea(3, 20);
        JComboBox<Priority> priorityCombo = new JComboBox<>(Priority.values());
        JTextField tagsField = new JTextField(20);

        JPanel inputPanel = new JPanel(new GridLayout(0, 2, 5, 5));
        inputPanel.add(new JLabel("标题:"));
        inputPanel.add(titleField);
        inputPanel.add(new JLabel("描述:"));
        inputPanel.add(new JScrollPane(descArea));
        inputPanel.add(new JLabel("优先级:"));
        inputPanel.add(priorityCombo);
        inputPanel.add(new JLabel("标签(逗号分隔):"));
        inputPanel.add(tagsField);

        int result = JOptionPane.showConfirmDialog(
            panel, inputPanel, "添加任务",
            JOptionPane.OK_CANCEL_OPTION
        );

        if (result == JOptionPane.OK_OPTION && !titleField.getText().isEmpty()) {
            Task task = new Task(titleField.getText());
            task.setDescription(descArea.getText());
            task.setPriority((Priority) priorityCombo.getSelectedItem());

            String tagsText = tagsField.getText().trim();
            if (!tagsText.isEmpty()) {
                task.setTags(List.of(tagsText.split(",")));
            }

            taskService.addTask(task);
            loadTasks();
        }
    }

    private void completeSelectedTask() {
        int selectedRow = taskTable.getSelectedRow();
        if (selectedRow >= 0) {
            List<Task> tasks = taskService.getAllTasks();
            Task task = tasks.get(selectedRow);
            task.setStatus(TaskStatus.DONE);
            taskService.updateTask(task);
            loadTasks();
        }
    }

    private void deleteSelectedTask() {
        int selectedRow = taskTable.getSelectedRow();
        if (selectedRow >= 0) {
            List<Task> tasks = taskService.getAllTasks();
            Task task = tasks.get(selectedRow);
            taskService.deleteTask(task.getId());
            loadTasks();
        }
    }

    private void editSelectedTask() {
        // TODO: 实现编辑功能
    }

    public JPanel getPanel() {
        return panel;
    }
}
