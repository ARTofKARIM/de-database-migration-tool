package com.migration;

import com.migration.core.MigrationEngine;
import com.migration.connectors.DatabaseConnector;
import com.migration.utils.ConfigLoader;
import java.util.*;

public class Main {
    public static void main(String[] args) throws Exception {
        String configPath = args.length > 0 ? args[0] : "config/migration.yaml";
        ConfigLoader config = new ConfigLoader();
        config.load(configPath);

        Map<String, Object> sourceConfig = config.getSection("source");
        Map<String, Object> targetConfig = config.getSection("target");
        Map<String, Object> migrationConfig = config.getSection("migration");

        DatabaseConnector source = new DatabaseConnector(
            (String) sourceConfig.get("url"),
            (String) sourceConfig.getOrDefault("username", ""),
            (String) sourceConfig.getOrDefault("password", ""));
        DatabaseConnector target = new DatabaseConnector(
            (String) targetConfig.get("url"),
            (String) targetConfig.getOrDefault("username", ""),
            (String) targetConfig.getOrDefault("password", ""));

        source.connect();
        target.connect();

        int batchSize = ((Number) migrationConfig.getOrDefault("batch_size", 1000)).intValue();
        boolean validate = (Boolean) migrationConfig.getOrDefault("validate", true);
        MigrationEngine engine = new MigrationEngine(source, target, batchSize, validate);

        List<Map<String, Object>> tables = config.getTableConfigs();
        for (Map<String, Object> tableConfig : tables) {
            String tableName = (String) tableConfig.get("name");
            engine.migrateTable(tableName);
        }
        engine.printSummary();
        source.close();
        target.close();
    }
}
