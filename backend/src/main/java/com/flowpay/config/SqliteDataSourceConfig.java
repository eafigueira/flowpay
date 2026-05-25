package com.flowpay.config;

import com.zaxxer.hikari.HikariDataSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;

@Configuration
public class SqliteDataSourceConfig {

    @Bean
    public DataSource dataSource(DatabasePathResolver pathResolver) {
        HikariDataSource dataSource = new HikariDataSource();
        dataSource.setDriverClassName("org.sqlite.JDBC");
        dataSource.setJdbcUrl(pathResolver.resolveJdbcUrl());
        dataSource.setMaximumPoolSize(1);
        return dataSource;
    }
}
