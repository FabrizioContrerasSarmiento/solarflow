package com.solarflow.backend.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class UserDatabaseIndexInitializer implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(UserDatabaseIndexInitializer.class);

    private final JdbcTemplate jdbcTemplate;

    public UserDatabaseIndexInitializer(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void run(String... args) {
        try {
            // Find and drop any existing global unique constraint on users(email)
            List<String> constraints = jdbcTemplate.queryForList(
                    "SELECT tc.constraint_name " +
                            "FROM information_schema.table_constraints tc " +
                            "JOIN information_schema.key_column_usage kcu " +
                            "  ON tc.constraint_name = kcu.constraint_name " +
                            "WHERE LOWER(tc.table_name) = 'users' " +
                            "  AND LOWER(kcu.column_name) = 'email' " +
                            "  AND UPPER(tc.constraint_type) = 'UNIQUE'",
                    String.class
            );

            for (String constraint : constraints) {
                try {
                    jdbcTemplate.execute("ALTER TABLE users DROP CONSTRAINT IF EXISTS " + constraint);
                    logger.info("[DB INITIALIZER] Dropped legacy global unique constraint: {}", constraint);
                } catch (Exception ex) {
                    logger.warn("[DB INITIALIZER] Could not drop constraint {}: {}", constraint, ex.getMessage());
                }
            }

            jdbcTemplate.execute("DROP INDEX IF EXISTS idx_users_email_active");
            jdbcTemplate.execute("CREATE UNIQUE INDEX IF NOT EXISTS idx_users_email_active ON users (LOWER(email)) WHERE active = true");
            logger.info("[DB INITIALIZER] Active email unique index verified on users table");
        } catch (Exception e) {
            logger.warn("[DB INITIALIZER] Database partial index migration error: {}", e.getMessage());
        }
    }
}

