package com.worklog.plugin.service;

import com.worklog.plugin.model.Task;
import com.worklog.plugin.model.TaskStatus;
import com.worklog.plugin.storage.StorageManager;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * 任务管理服务
 */
public class TaskService {

    private final StorageManager storageManager;
    private final Path baseDir;
    private List<Task> taskCache;

    public TaskService(StorageManager storageManager, Path baseDir) {
        this.storageManager = storageManager;
        this.baseDir = baseDir;
        this.taskCache = null;
    }

    /**
     * 获取所有任务
     */
    public List<Task> getAllTasks() {
        if (taskCache == null) {
            taskCache = storageManager.loadTasks(baseDir);
        }
        return new ArrayList<>(taskCache);
    }

    /**
     * 添加任务
     */
    public Task addTask(Task task) {
        List<Task> tasks = getAllTasks();
        tasks.add(task);
        saveTasks(tasks);
        return task;
    }

    /**
     * 更新任务
     */
    public Task updateTask(Task task) {
        List<Task> tasks = getAllTasks();
        int index = -1;

        for (int i = 0; i < tasks.size(); i++) {
            if (tasks.get(i).getId().equals(task.getId())) {
                index = i;
                break;
            }
        }

        if (index >= 0) {
            tasks.set(index, task);
            saveTasks(tasks);
        }

        return task;
    }

    /**
     * 删除任务
     */
    public void deleteTask(String taskId) {
        List<Task> tasks = getAllTasks();
        tasks.removeIf(t -> t.getId().equals(taskId));
        saveTasks(tasks);
    }

    /**
     * 根据状态筛选任务
     */
    public List<Task> getTasksByStatus(TaskStatus status) {
        return getAllTasks().stream()
                .filter(t -> t.getStatus() == status)
                .toList();
    }

    /**
     * 完成任务
     */
    public Task completeTask(String taskId) {
        Task task = getTaskById(taskId);
        if (task != null) {
            task.setStatus(TaskStatus.DONE);
            updateTask(task);
        }
        return task;
    }

    /**
     * 根据ID获取任务
     */
    public Task getTaskById(String taskId) {
        return getAllTasks().stream()
                .filter(t -> t.getId().equals(taskId))
                .findFirst()
                .orElse(null);
    }

    /**
     * 保存任务列表
     */
    private void saveTasks(List<Task> tasks) {
        taskCache = tasks;
        storageManager.saveTasks(tasks, baseDir);
    }

    /**
     * 刷新缓存
     */
    public void refreshCache() {
        taskCache = null;
    }
}
