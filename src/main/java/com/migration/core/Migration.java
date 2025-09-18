package com.migration.core;

import java.time.LocalDateTime;

public class Migration {
    private final String id;
    private final String tableName;
    private MigrationStatus status;
    private long rowsMigrated;
    private long totalRows;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String errorMessage;

    public Migration(String tableName) {
        this.id = tableName + "_" + System.currentTimeMillis();
        this.tableName = tableName;
        this.status = MigrationStatus.PENDING;
        this.rowsMigrated = 0;
    }

    public void start() { this.startTime = LocalDateTime.now(); this.status = MigrationStatus.RUNNING; }
    public void complete() { this.endTime = LocalDateTime.now(); this.status = MigrationStatus.COMPLETED; }
    public void fail(String error) { this.endTime = LocalDateTime.now(); this.status = MigrationStatus.FAILED; this.errorMessage = error; }
    public void incrementRows(long count) { this.rowsMigrated += count; }

    public String getId() { return id; }
    public String getTableName() { return tableName; }
    public MigrationStatus getStatus() { return status; }
    public long getRowsMigrated() { return rowsMigrated; }
    public void setTotalRows(long total) { this.totalRows = total; }
    public long getTotalRows() { return totalRows; }
    public double getProgress() { return totalRows > 0 ? (double) rowsMigrated / totalRows * 100 : 0; }

    @Override
    public String toString() {
        return String.format("Migration[%s] %s: %d/%d rows (%.1f%%)", tableName, status, rowsMigrated, totalRows, getProgress());
    }
}
