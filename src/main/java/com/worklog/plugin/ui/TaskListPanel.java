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
    private JButton editButton;
    private JButton completeButton;
    private JButton deleteButton;
    private JTextField searchField;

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
        editButton = new JButton("✎ 编辑");
        completeButton = new JButton("✓ 完成任务");
        deleteButton = new JButton("✕ 删除");

        addButton.addActionListener(e -> showAddTaskDialog());
        editButton.addActionListener(e -> editSelectedTask());
        completeButton.addActionListener(e -> completeSelectedTask());
        deleteButton.addActionListener(e -> deleteSelectedTask());

        // 搜索框
        searchField = new JTextField(15);
        searchField.setToolTipText("搜索任务...");
        searchField.addActionListener(e -> searchTasks());

        JButton searchButton = new JButton("🔍");
        searchButton.addActionListener(e -> searchTasks());

        toolbar.add(addButton);
        toolbar.add(editButton);
        toolbar.add(completeButton);
        toolbar.add(deleteButton);
        toolbar.add(Box.createHorizontalStrut(20));
        toolbar.add(new JLabel("搜索:"));
        toolbar.add(searchField);
        toolbar.add(searchButton);

        // 任务表格
        String[] columns = {"状态", "标题", "优先级", "标签", "截止日期", "完成时间"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        taskTable = new JTable(tableModel);
        taskTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        taskTable.setRowHeight(25);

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
                task.getDueDate() != null ? task.getDueDate().toLocalDate().toString() : "",
                task.getCompletedAt() != null ? 
                    task.getCompletedAt().toLocalDate().toString() : ""
            };
            tableModel.addRow(row);
        }
    }

    private void searchTasks() {
        String keyword = searchField.getText().trim().toLowerCase();
        
        if (keyword.isEmpty()) {
            loadTasks();
            return;
        }
        
        tableModel.setRowCount(0);
        List<Task> tasks = taskService.getAllTasks();

        for (Task task : tasks) {
            // 搜索标题、描述、标签
            boolean match = false;
            if (task.getTitle() != null && task.getTitle().toLowerCase().contains(keyword)) {
                match = true;
            }
            if (task.getDescription() != null && task.getDescription().toLowerCase().contains(keyword)) {
                match = true;
            }
            if (task.getTags() != null) {
                for (String tag : task.getTags()) {
                    if (tag.toLowerCase().contains(keyword)) {
                        match = true;
                        break;
                    }
                }
            }
            
            if (match) {
                Object[] row = {
                    getStatusLabel(task.getStatus()),
                    task.getTitle(),
                    getPriorityLabel(task.getPriority()),
                    task.getTags() != null ? String.join(", ", task.getTags()) : "",
                    task.getDueDate() != null ? task.getDueDate().toLocalDate().toString() : "",
                    task.getCompletedAt() != null ? 
                        task.getCompletedAt().toLocalDate().toString() : ""
                };
                tableModel.addRow(row);
            }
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
        TaskEditDialog dialog = new TaskEditDialog(null, taskService, null);
        dialog.setVisible(true);
        
        if (dialog.isConfirmed()) {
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
        } else {
            JOptionPane.showMessageDialog(panel, "请先选择一个任务", "提示", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void deleteSelectedTask() {
        int selectedRow = taskTable.getSelectedRow();
        if (selectedRow >= 0) {
            int confirm = JOptionPane.showConfirmDialog(panel,
                    "确定要删除这个任务吗？",
                    "确认删除",
                    JOptionPane.YES_NO_OPTION);
            
            if (confirm == JOptionPane.YES_OPTION) {
                List<Task> tasks = taskService.getAllTasks();
                Task task = tasks.get(selectedRow);
                taskService.deleteTask(task.getId());
                loadTasks();
            }
        } else {
            JOptionPane.showMessageDialog(panel, "请先选择一个任务", "提示", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void editSelectedTask() {
        int selectedRow = taskTable.getSelectedRow();
        if (selectedRow >= 0) {
            List<Task> tasks = taskService.getAllTasks();
            Task task = tasks.get(selectedRow);
            
            TaskEditDialog dialog = new TaskEditDialog(null, taskService, task);
            dialog.setVisible(true);
            
            if (dialog.isConfirmed()) {
                loadTasks();
            }
        } else {
            JOptionPane.showMessageDialog(panel, "请先选择一个任务", "提示", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    public JPanel getPanel() {
        return panel;
    }
}
