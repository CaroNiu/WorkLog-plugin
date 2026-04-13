package com.worklog.plugin.service;

import com.google.gson.Gson;
import com.worklog.plugin.model.PluginSettings;
import com.worklog.plugin.storage.StorageManager;

import java.io.*;
import java.nio.file.*;

/**
 * 设置管理服务
 */
public class SettingsService {

    private static final String SETTINGS_FILE = "settings.json";

    private final Path configDir;
    private final Gson gson;
    private PluginSettings settings;

    public SettingsService(Path projectPath) {
        this.configDir = StorageManager.StorageType.PROJECT.equals(getDefaultStorageType())
                ? Paths.get(projectPath.toString(), ".worklog")
                : Paths.get(System.getProperty("user.home"), ".worklog");

        this.gson = new Gson();
        this.settings = loadSettings();
    }

    private StorageManager.StorageType getDefaultStorageType() {
        return StorageManager.StorageType.PROJECT;
    }

    /**
     * 加载设置
     */
    public PluginSettings loadSettings() {
        try {
            Path settingsFile = configDir.resolve(SETTINGS_FILE);
            if (Files.exists(settingsFile)) {
                String json = Files.readString(settingsFile);
                return gson.fromJson(json, PluginSettings.class);
            }
        } catch (Exception e) {
            System.err.println("加载设置失败: " + e.getMessage());
        }
        return new PluginSettings();
    }

    /**
     * 保存设置
     */
    public void saveSettings(PluginSettings settings) {
        try {
            Files.createDirectories(configDir);
            Path settingsFile = configDir.resolve(SETTINGS_FILE);
            String json = gson.toJson(settings);
            Files.writeString(settingsFile, json, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
            this.settings = settings;
        } catch (Exception e) {
            throw new RuntimeException("保存设置失败: " + e.getMessage(), e);
        }
    }

    /**
     * 获取当前设置
     */
    public PluginSettings getSettings() {
        if (settings == null) {
            settings = loadSettings();
        }
        return settings;
    }

    /**
     * 重置为默认设置
     */
    public void resetToDefault() {
        settings = new PluginSettings();
        saveSettings(settings);
    }
}
