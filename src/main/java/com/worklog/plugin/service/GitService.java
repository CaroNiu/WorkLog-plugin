package com.worklog.plugin.service;

import com.worklog.plugin.model.GitStats;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Git 统计服务
 */
public class GitService {

    private final String projectPath;

    public GitService(String projectPath) {
        this.projectPath = projectPath;
    }

    /**
     * 获取指定日期范围的 Git 统计
     */
    public GitStats getStats(LocalDate startDate, LocalDate endDate) {
        List<GitStats.GitCommit> commits = getCommits(startDate, endDate);

        int totalAdded = 0;
        int totalDeleted = 0;

        for (GitStats.GitCommit commit : commits) {
            totalAdded += commit.getLinesAdded();
            totalDeleted += commit.getLinesDeleted();
        }

        return new GitStats(commits.size(), totalAdded, totalDeleted, commits);
    }

    /**
     * 获取提交列表
     */
    private List<GitStats.GitCommit> getCommits(LocalDate startDate, LocalDate endDate) {
        List<GitStats.GitCommit> commits = new ArrayList<>();

        try {
            String since = startDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            String until = endDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));

            // 获取提交日志: hash|short_hash|message|author|date|lines_added|lines_deleted
            String[] cmd = {
                "git", "log",
                "--since=" + since,
                "--until=" + until,
                "--pretty=format:%H|%h|%s|%an|%ai",
                "--numstat"
            };

            ProcessBuilder pb = new ProcessBuilder(cmd);
            pb.directory(new java.io.File(projectPath));
            pb.redirectErrorStream(true);

            Process process = pb.start();
            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream()));

            String line;
            String currentHash = null;
            String currentShortHash = null;
            String currentMessage = null;
            String currentAuthor = null;
            String currentDate = null;
            int linesAdded = 0;
            int linesDeleted = 0;

            while ((line = reader.readLine()) != null) {
                if (line.contains("|")) {
                    // 新提交的 header 行
                    if (currentHash != null) {
                        // 保存上一个提交
                        GitStats.GitCommit commit = new GitStats.GitCommit();
                        commit.setHash(currentHash);
                        commit.setShortHash(currentShortHash);
                        commit.setMessage(currentMessage);
                        commit.setAuthor(currentAuthor);
                        commit.setDate(LocalDateTime.parse(currentDate,
                                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss Z")));
                        commit.setLinesAdded(linesAdded);
                        commit.setLinesDeleted(linesDeleted);
                        commits.add(commit);
                    }

                    // 解析新提交
                    String[] parts = line.split("\\|");
                    if (parts.length >= 5) {
                        currentHash = parts[0];
                        currentShortHash = parts[1];
                        currentMessage = parts[2];
                        currentAuthor = parts[3];
                        currentDate = parts[4];
                        linesAdded = 0;
                        linesDeleted = 0;
                    }
                } else if (line.matches("\\d+\\s+\\d+\\s+.*")) {
                    // numstat 行: additions deletions filename
                    String[] stats = line.split("\\t");
                    if (stats.length >= 2) {
                        try {
                            linesAdded += Integer.parseInt(stats[0].trim());
                            linesDeleted += Integer.parseInt(stats[1].trim());
                        } catch (NumberFormatException ignored) {
                        }
                    }
                }
            }

            // 保存最后一个提交
            if (currentHash != null) {
                GitStats.GitCommit commit = new GitStats.GitCommit();
                commit.setHash(currentHash);
                commit.setShortHash(currentShortHash);
                commit.setMessage(currentMessage);
                commit.setAuthor(currentAuthor);
                commit.setDate(LocalDateTime.parse(currentDate,
                        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss Z")));
                commit.setLinesAdded(linesAdded);
                commit.setLinesDeleted(linesDeleted);
                commits.add(commit);
            }

            reader.close();
            process.waitFor();

        } catch (Exception e) {
            System.err.println("Git 统计失败: " + e.getMessage());
            // 返回空结果而不是抛出异常
        }

        return commits;
    }

    /**
     * 检查是否为 Git 仓库
     */
    public boolean isGitRepository() {
        try {
            java.io.File gitDir = new java.io.File(projectPath, ".git");
            return gitDir.exists();
        } catch (Exception e) {
            return false;
        }
    }
}
