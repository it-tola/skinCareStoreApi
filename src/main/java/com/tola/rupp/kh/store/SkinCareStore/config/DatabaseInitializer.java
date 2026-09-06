package com.tola.rupp.kh.store.SkinCareStore.config;

import jakarta.annotation.Nonnull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class DatabaseInitializer implements CommandLineRunner {

    private final JdbcTemplate jdbcTemplate;

    @Override
    public void run(@Nonnull String... args) {
        log.info("Checking database constraints for tbl_users...");
        try {
            jdbcTemplate.execute("ALTER TABLE tbl_users ALTER COLUMN phone_number DROP NOT NULL");
            jdbcTemplate.execute("ALTER TABLE tbl_users ALTER COLUMN password DROP NOT NULL");
            jdbcTemplate.execute("ALTER TABLE tbl_users ALTER COLUMN last_name DROP NOT NULL");
            jdbcTemplate.execute("ALTER TABLE tbl_users ALTER COLUMN gender DROP NOT NULL");
            log.info("Successfully dropped NOT NULL constraints on tbl_users.");
        } catch (Exception e) {
            log.error("Failed to alter tbl_users constraints: {}", e.getMessage());
        }
    }
}
