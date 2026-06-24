package com.unimindwell.config;

import com.zaxxer.hikari.HikariDataSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.sql.DataSource;

@Configuration
public class DatabaseConfig {

    @Bean
    public DataSource dataSource() {

        HikariDataSource dataSource =
                new HikariDataSource();

        dataSource.setDriverClassName(
                "com.mysql.cj.jdbc.Driver");

        // Allow overriding via environment variables for production
        String jdbcUrl = System.getenv("DB_JDBC_URL");
        if (jdbcUrl == null || jdbcUrl.isBlank()) {
            jdbcUrl = "jdbc:mysql://localhost:3306/unimindwell_db";
        }

        String dbUser = System.getenv("DB_USERNAME");
        if (dbUser == null || dbUser.isBlank()) {
            dbUser = "root";
        }

        String dbPass = System.getenv("DB_PASSWORD");
        if (dbPass == null) {
            dbPass = "root123"; // fallback for local dev only
        }

        dataSource.setJdbcUrl(jdbcUrl);
        dataSource.setUsername(dbUser);
        dataSource.setPassword(dbPass);

        return dataSource;

    }

    @Bean
    public JdbcTemplate jdbcTemplate() {

        return new JdbcTemplate(dataSource());

    }

}