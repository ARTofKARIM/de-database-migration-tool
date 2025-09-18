package com.migration.validators;

import com.migration.connectors.DatabaseConnector;

public class DataValidator {
    public boolean validateRowCount(DatabaseConnector source, DatabaseConnector target, String table) throws Exception {
        long sourceCount = source.getRowCount(table);
        long targetCount = target.getRowCount(table);
        boolean valid = sourceCount == targetCount;
        System.out.printf("Validation [%s]: source=%d, target=%d -> %s%n", table, sourceCount, targetCount, valid ? "PASS" : "FAIL");
        return valid;
    }

    public boolean validateNotEmpty(DatabaseConnector conn, String table) throws Exception {
        return conn.getRowCount(table) > 0;
    }
}
