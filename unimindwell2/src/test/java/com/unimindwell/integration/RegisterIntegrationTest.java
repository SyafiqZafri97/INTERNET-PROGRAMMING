package com.unimindwell.integration;

import com.unimindwell.config.DatabaseConfig;
import com.unimindwell.entity.User;
import com.unimindwell.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.ComponentScan.Filter;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.FilterType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import javax.sql.DataSource;

import com.zaxxer.hikari.HikariDataSource;

import static org.junit.jupiter.api.Assertions.*;

@SpringJUnitConfig(classes = RegisterIntegrationTest.TestConfig.class)
public class RegisterIntegrationTest {

    @Configuration
    @ComponentScan(basePackages = "com.unimindwell",
            excludeFilters = @Filter(type = FilterType.ASSIGNABLE_TYPE, classes = DatabaseConfig.class))
    static class TestConfig {

        @Bean
        public DataSource dataSource() {
            HikariDataSource ds = new HikariDataSource();
            ds.setJdbcUrl("jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1");
            ds.setUsername("sa");
            ds.setPassword("");
            return ds;
        }

        @Bean
        public JdbcTemplate jdbcTemplate(DataSource ds) {
            return new JdbcTemplate(ds);
        }
    }

    @Autowired
    private UserService userService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void registerCreatesUserAndEvent() {
        // create schema
        jdbcTemplate.execute("DROP TABLE IF EXISTS event_history");
        jdbcTemplate.execute("DROP TABLE IF EXISTS users");

        jdbcTemplate.execute("CREATE TABLE users (user_id BIGINT AUTO_INCREMENT PRIMARY KEY, username VARCHAR(100), password VARCHAR(255), email VARCHAR(255), full_name VARCHAR(255), phone_number VARCHAR(50), profile_picture VARCHAR(255), role VARCHAR(50), status VARCHAR(50), email_verified BOOLEAN)");

        jdbcTemplate.execute("CREATE TABLE event_history (event_id BIGINT AUTO_INCREMENT PRIMARY KEY, user_id BIGINT, event_type VARCHAR(50), description VARCHAR(255), event_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP)");

        User u = new User();
        u.setUsername("integ_test_user");
        u.setPassword("secret123");
        u.setEmail("integ@example.com");
        u.setFullName("Integration Test");

        userService.register(u);

        Long id = jdbcTemplate.queryForObject("SELECT user_id FROM users WHERE username=?", Long.class, "integ_test_user");
        assertNotNull(id, "User ID should be generated and present in DB");

        Integer cnt = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM event_history WHERE user_id=? AND event_type='REGISTER'", Integer.class, id);
        assertEquals(1, cnt.intValue(), "One register event should be recorded for the new user");
    }
}
