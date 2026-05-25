package com.flowpay.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.file.Path;

@Component
public class DatabasePathResolver {

    private final String configuredPath;

    public DatabasePathResolver(@Value("${flowpay.db.path:db}") String configuredPath) {
        this.configuredPath = configuredPath;
    }

    public String resolveJdbcUrl() {
        if (configuredPath.startsWith("jdbc:sqlite:")) {
            return configuredPath;
        }
        if (":memory:".equals(configuredPath)) {
            return "jdbc:sqlite::memory:";
        }
        Path path = Path.of(configuredPath);
        if (!path.isAbsolute()) {
            path = Path.of(System.getProperty("user.dir")).resolve(path);
        }
        Path parent = path.getParent();
        if (parent != null) {
            try {
                java.nio.file.Files.createDirectories(parent);
            } catch (java.io.IOException e) {
                throw new IllegalStateException("Não foi possível criar pasta do banco: " + parent, e);
            }
        }
        return "jdbc:sqlite:" + path.toAbsolutePath();
    }

    public String configuredPath() {
        return configuredPath;
    }
}
