package com.eshop.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class DatabaseConfig {

    private DatabaseConfig() {}

    public static HikariDataSource createDataSource() {
        Map<String, String> env = loadEnv();

        String url = getValue("DB_URL", env);
        String user = getValue("DB_USER", env);
        String password = getValue("DB_PASSWORD", env);

        if (url == null || user == null || password == null) {
            throw new IllegalStateException("Missing required database configuration: TIDB_URL, TIDB_USER, or TIDB_PASSWORD");
        }

        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(url);
        config.setUsername(user);
        config.setPassword(password);
        config.setMaximumPoolSize(5);
        config.setMinimumIdle(1);
        config.setConnectionTimeout(10_000);

        return new HikariDataSource(config);
    }

    private static String getValue(String key, Map<String, String> env) {
        String sys = System.getenv(key);
        if (sys != null && !sys.isBlank()) return sys.trim();
        String fileVal = env.get(key);
        return (fileVal != null && !fileVal.isBlank()) ? fileVal.trim() : null;
    }

    private static Map<String, String> loadEnv() {
        Map<String, String> map = new HashMap<>();
        for (Path p : List.of(Path.of("../.env"), Path.of(".env"))) {
            if (Files.isRegularFile(p)) {
                try {
                    for (String line : Files.readAllLines(p)) {
                        String trimmed = line.trim();
                        if (trimmed.isEmpty() || trimmed.startsWith("#")) continue;
                        int idx = trimmed.indexOf('=');
                        if (idx <= 0) continue;
                        String k = trimmed.substring(0, idx).trim();
                        String v = trimmed.substring(idx + 1).trim();
                        if ((v.startsWith("\"") && v.endsWith("\"")) || (v.startsWith("'") && v.endsWith("'"))) {
                            v = v.substring(1, v.length() - 1);
                        }
                        map.put(k, v);
                    }
                    break;
                } catch (Exception ignored) {}
            }
        }
        return map;
    }
}
