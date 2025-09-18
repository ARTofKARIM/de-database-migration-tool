package com.migration.utils;

import org.yaml.snakeyaml.Yaml;
import java.io.FileInputStream;
import java.util.*;

public class ConfigLoader {
    private Map<String, Object> config;
    public void load(String path) throws Exception {
        config = new Yaml().load(new FileInputStream(path));
    }
    @SuppressWarnings("unchecked")
    public Map<String, Object> getSection(String key) {
        return (Map<String, Object>) config.get(key);
    }
    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> getTableConfigs() {
        Map<String, Object> migration = getSection("migration");
        return migration != null ? (List<Map<String, Object>>) migration.get("tables") : List.of();
    }
}
