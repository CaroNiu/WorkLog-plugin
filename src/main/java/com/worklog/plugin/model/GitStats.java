package com.worklog.plugin.model;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Git 提交统计数据
 */
public class GitStats {
    private int commitCount;
    private int linesAdded;
    private int linesDeleted;
    private List<GitCommit> commits;

    public GitStats() {}

    public GitStats(int commitCount, int linesAdded, int linesDeleted, List<GitCommit> commits) {
        this.commitCount = commitCount;
        this.linesAdded = linesAdded;
        this.linesDeleted = linesDeleted;
        this.commits = commits;
    }

    public int getCommitCount() { return commitCount; }
    public void setCommitCount(int commitCount) { this.commitCount = commitCount; }

    public int getLinesAdded() { return linesAdded; }
    public void setLinesAdded(int linesAdded) { this.linesAdded = linesAdded; }

    public int getLinesDeleted() { return linesDeleted; }
    public void setLinesDeleted(int linesDeleted) { this.linesDeleted = linesDeleted; }

    public List<GitCommit> getCommits() { return commits; }
    public void setCommits(List<GitCommit> commits) { this.commits = commits; }
}

/**
 * 单次 Git 提交
 */
public class GitCommit {
    private String hash;
    private String shortHash;
    private String message;
    private String author;
    private LocalDateTime date;
    private int linesAdded;
    private int linesDeleted;

    public String getHash() { return hash; }
    public void setHash(String hash) { this.hash = hash; }

    public String getShortHash() { return shortHash; }
    public void setShortHash(String shortHash) { this.shortHash = shortHash; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }

    public LocalDateTime getDate() { return date; }
    public void setDate(LocalDateTime date) { this.date = date; }

    public int getLinesAdded() { return linesAdded; }
    public void setLinesAdded(int linesAdded) { this.linesAdded = linesAdded; }

    public int getLinesDeleted() { return linesDeleted; }
    public void setLinesDeleted(int linesDeleted) { this.linesDeleted = linesDeleted; }
}
