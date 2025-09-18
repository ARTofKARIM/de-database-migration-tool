package com.migration.core;

import com.migration.connectors.DatabaseConnector;
import com.migration.validators.DataValidator;
import java.sql.*;
import java.util.*;

public class MigrationEngine {
    private final DatabaseConnector sourceConn;
    private final DatabaseConnector targetConn;
    private final int batchSize;
    private final boolean validate;
    private final List<Migration> migrations = new ArrayList<>();

    public MigrationEngine(DatabaseConnector source, DatabaseConnector target, int batchSize, boolean validate) {
        this.sourceConn = source;
        this.targetConn = target;
        this.batchSize = batchSize;
        this.validate = validate;
    }

    public Migration migrateTable(String tableName) throws Exception {
        Migration migration = new Migration(tableName);
        migrations.add(migration);
        migration.start();
        try {
            long totalRows = sourceConn.getRowCount(tableName);
            migration.setTotalRows(totalRows);
            System.out.printf("Migrating %s: %d rows%n", tableName, totalRows);
            List<String> columns = sourceConn.getColumns(tableName);
            targetConn.createTableIfNotExists(tableName, columns, sourceConn.getColumnTypes(tableName));
            long offset = 0;
            while (offset < totalRows) {
                List<Map<String, Object>> batch = sourceConn.fetchBatch(tableName, batchSize, offset);
                if (batch.isEmpty()) break;
                targetConn.insertBatch(tableName, batch);
                migration.incrementRows(batch.size());
                offset += batch.size();
                System.out.printf("  %s: %.1f%% complete%n", tableName, migration.getProgress());
            }
            if (validate) {
                DataValidator validator = new DataValidator();
                boolean valid = validator.validateRowCount(sourceConn, targetConn, tableName);
                if (!valid) {
                    migration.fail("Validation failed: row count mismatch");
                    return migration;
                }
            }
            migration.complete();
        } catch (Exception e) {
            migration.fail(e.getMessage());
            throw e;
        }
        return migration;
    }

    public List<Migration> getMigrations() { return migrations; }

    public void printSummary() {
        System.out.println("\n=== Migration Summary ===");
        for (Migration m : migrations) {
            System.out.println(m);
        }
    }
}
