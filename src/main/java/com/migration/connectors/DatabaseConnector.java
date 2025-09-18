package com.migration.connectors;

import java.sql.*;
import java.util.*;

public class DatabaseConnector implements AutoCloseable {
    private Connection connection;
    private final String url;
    private final String username;
    private final String password;

    public DatabaseConnector(String url, String username, String password) {
        this.url = url;
        this.username = username;
        this.password = password;
    }

    public void connect() throws SQLException {
        if (username != null && !username.isEmpty()) {
            connection = DriverManager.getConnection(url, username, password);
        } else {
            connection = DriverManager.getConnection(url);
        }
        System.out.println("Connected to: " + url);
    }

    public long getRowCount(String table) throws SQLException {
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM " + table)) {
            return rs.next() ? rs.getLong(1) : 0;
        }
    }

    public List<String> getColumns(String table) throws SQLException {
        DatabaseMetaData meta = connection.getMetaData();
        ResultSet rs = meta.getColumns(null, null, table, null);
        List<String> columns = new ArrayList<>();
        while (rs.next()) columns.add(rs.getString("COLUMN_NAME"));
        return columns;
    }

    public Map<String, String> getColumnTypes(String table) throws SQLException {
        DatabaseMetaData meta = connection.getMetaData();
        ResultSet rs = meta.getColumns(null, null, table, null);
        Map<String, String> types = new LinkedHashMap<>();
        while (rs.next()) types.put(rs.getString("COLUMN_NAME"), rs.getString("TYPE_NAME"));
        return types;
    }

    public List<Map<String, Object>> fetchBatch(String table, int limit, long offset) throws SQLException {
        String sql = String.format("SELECT * FROM %s LIMIT %d OFFSET %d", table, limit, offset);
        try (Statement stmt = connection.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            ResultSetMetaData meta = rs.getMetaData();
            int colCount = meta.getColumnCount();
            List<Map<String, Object>> rows = new ArrayList<>();
            while (rs.next()) {
                Map<String, Object> row = new LinkedHashMap<>();
                for (int i = 1; i <= colCount; i++) row.put(meta.getColumnName(i), rs.getObject(i));
                rows.add(row);
            }
            return rows;
        }
    }

    public void createTableIfNotExists(String table, List<String> columns, Map<String, String> types) throws SQLException {
        StringBuilder sb = new StringBuilder("CREATE TABLE IF NOT EXISTS ").append(table).append(" (");
        for (int i = 0; i < columns.size(); i++) {
            if (i > 0) sb.append(", ");
            String type = types.getOrDefault(columns.get(i), "TEXT");
            sb.append(columns.get(i)).append(" ").append(mapType(type));
        }
        sb.append(")");
        try (Statement stmt = connection.createStatement()) { stmt.execute(sb.toString()); }
    }

    public void insertBatch(String table, List<Map<String, Object>> rows) throws SQLException {
        if (rows.isEmpty()) return;
        List<String> cols = new ArrayList<>(rows.get(0).keySet());
        String placeholders = String.join(",", Collections.nCopies(cols.size(), "?"));
        String sql = String.format("INSERT INTO %s (%s) VALUES (%s)", table, String.join(",", cols), placeholders);
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            connection.setAutoCommit(false);
            for (Map<String, Object> row : rows) {
                for (int i = 0; i < cols.size(); i++) pstmt.setObject(i + 1, row.get(cols.get(i)));
                pstmt.addBatch();
            }
            pstmt.executeBatch();
            connection.commit();
            connection.setAutoCommit(true);
        }
    }

    private String mapType(String sourceType) {
        String upper = sourceType.toUpperCase();
        if (upper.contains("INT")) return "INTEGER";
        if (upper.contains("FLOAT") || upper.contains("DOUBLE") || upper.contains("REAL")) return "REAL";
        return "TEXT";
    }

    @Override
    public void close() throws Exception {
        if (connection != null && !connection.isClosed()) connection.close();
    }
}
