package com.flowpay.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class DatabaseStartupLogger {

    private static final Logger log = LoggerFactory.getLogger(DatabaseStartupLogger.class);

    private final DatabasePathResolver pathResolver;

    public DatabaseStartupLogger(DatabasePathResolver pathResolver) {
        this.pathResolver = pathResolver;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void logDatabaseLocation() {
        log.info("SQLite ativo — config={}, jdbcUrl={}",
                pathResolver.configuredPath(),
                pathResolver.resolveJdbcUrl());
    }
}
