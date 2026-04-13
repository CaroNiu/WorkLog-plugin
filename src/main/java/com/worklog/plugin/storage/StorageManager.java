package com.worklog.plugin.storage;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.worklog.plugin.model.Task;

import java.io.*;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * 存储管理器 - 支持多种存储位置
 */
public class StorageManager {

    public enum StorageType {
        PROJECT,      // 项目目录 (.worklog/)
        USER_HOME,    // 用户主目录 (~/.worklog/)
        CUSTOM        // 自定义路径
    }

    private static final String TASK_FILE = "tasks.json";
    private static final String REPORTS_DIR = "reports";

    private final StorageType storageType;
    private final String customPath;
    private final Gson gson;

    public StorageManager(StorageType storageType, String customPath) {
        this.storageType = storageType;
        this.customPath = customPath;
        this.gson = new GsonBuilder()
                .setPrettyPrinting()
                .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
                .create();
    }

    /**
     * 获取存储根目录
     */
    public Path getBaseDir(Object projectContext) {
        Path basePath;

        switch (storageType) {
            case PROJECT:
                // 项目目录：需要传入项目路径
                basePath = Paths.get(projectContext.toString(), ".worklog");
                break;
            case USER_HOME:
                basePath = Paths.get(System.getProperty("user.home"), ".worklog");
                break;
            case CUSTOM:
                basePath = Paths.get(customPath);
                break;
            default:
                basePath = Paths.get(System.getProperty("user.home"), ".worklog");
        }

        return basePath;
    }

    /**
     * 保存任务列表
     */
    public void saveTasks(List<Task> tasks, Path baseDir) {
        try {
            Path taskFile = baseDir.resolve(TASK_FILE);
            Files.createDirectories(taskFile.getParent());

            String json = gson.toJson(tasks);
            Files.writeString(taskFile, json, StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING);
        } catch (IOException e) {
            throw new RuntimeException("保存任务失败: " + e.getMessage(), e);
        }
    }

    /**
     * 加载任务列表
     */
    public List<Task> loadTasks(Path baseDir) {
        try {
            Path taskFile = baseDir.resolve(TASK_FILE);

            if (!Files.exists(taskFile)) {
                return new ArrayList<>();
            }

            String json = Files.readString(taskFile);
            return gson.fromJson(json, new TypeToken<List<Task>>() {
            }.getType());
        } catch (IOException e) {
            throw new RuntimeException("加载任务失败: " + e.getMessage(), e);
        }
    }

    /**
     * 保存报告到历史
     */
    public void saveReport(String content, String filename, Path baseDir) {
        try {
            Path reportDir = baseDir.resolve(REPORTS_DIR);
            Files.createDirectories(reportDir);

            Path reportFile = reportDir.resolve(filename);
            Files.writeString(reportFile, content, StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING);
        } catch (IOException e) {
            throw new RuntimeException("保存报告失败: " + e.getMessage(), e);
        }
    }

    /**
     * 列出历史报告
     */
    public List<String> listReports(Path baseDir) {
        try {
            Path reportDir = baseDir.resolve(REPORTS_DIR);

            if (!Files.exists(reportDir)) {
                return Collections.emptyList();
            }

            return Files.list(reportDir)
                    .filter(p -> p.toString().endsWith(".md"))
                    .map(p -> p.getFileName().toString())
                    .sorted(Comparator.reverseOrder())
                    .toList();
        } catch (IOException e) {
            return Collections.emptyList();
        }
    }

    /**
     * LocalDateTime JSON 序列化适配器
     */
    private static class LocalDateTimeAdapter implements com.google.gson.JsonSerializer<LocalDateTime>,
            com.google.gson.JsonDeserializer<LocalDateTime> {

        private static final DateTimeFormatter formatter =
                DateTimeFormatter.ISO_LOCAL_DATE_TIME;

        @Override
        public com.google.gson.JsonElement serialize(LocalDateTime src, java.lang.reflectType typeOfSrc,
                                                     com.google.gson.JsonSerializationContext context) {
            return new com.google.gson.JsonPrimitive(src.format(formatter));
        }

        @Override
        public LocalDateTime deserialize(com.google.gson.JsonElement src, java.lang.reflectType typeOfT,
                                         com.google.gson.JsonDeserializationContext context)
                throws com.google.gson.JsonParseException {
            return LocalDateTime.parse(src.getAsString(), formatter);
        }
    }
}
