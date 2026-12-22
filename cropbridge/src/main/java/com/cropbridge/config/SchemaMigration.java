package com.cropbridge.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * One-off fix-ups so a database created by the first version (roles FARMER / ADMIN, stored as a MySQL ENUM)
 * keeps working with the SELLER / BUYER / ADMIN roles. Harmless on a fresh database.
 */
@Component
@Order(0)
public class SchemaMigration implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(SchemaMigration.class);

    private final JdbcTemplate jdbc;

    public SchemaMigration(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void run(String... args) {
        run("ALTER TABLE users MODIFY COLUMN role VARCHAR(20) NOT NULL");
        run("UPDATE users SET role = 'SELLER' WHERE role = 'FARMER'");
    }

    private void run(String sql) {
        try {
            jdbc.execute(sql);
        } catch (Exception ex) {
            log.debug("Schema step skipped ({}): {}", sql, ex.getMessage());
        }
    }
}
