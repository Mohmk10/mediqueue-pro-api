package com.mediqueue.common.controller;

import com.mediqueue.common.dto.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.util.StreamUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.stream.Collectors;

@Slf4j
@RestController
@RequestMapping("/seed")
@RequiredArgsConstructor
public class SeedController {

    private final JdbcTemplate jdbcTemplate;

    @PostMapping("/test-users")
    public ResponseEntity<ApiResponse<String>> seedTestUsers() {
        try {
            ClassPathResource resource = new ClassPathResource("db/seed/V999__seed_test_users.sql");
            String sql = StreamUtils.copyToString(resource.getInputStream(), StandardCharsets.UTF_8);

            // Remove SQL comments line by line
            String cleanedSql = Arrays.stream(sql.split("\n"))
                    .filter(line -> !line.trim().startsWith("--"))
                    .collect(Collectors.joining("\n"));

            String[] statements = cleanedSql.split(";");
            int executed = 0;

            for (String statement : statements) {
                String trimmed = statement.trim();
                if (!trimmed.isEmpty()) {
                    try {
                        jdbcTemplate.execute(trimmed);
                        executed++;
                        log.info("Executed: {}", trimmed.substring(0, Math.min(50, trimmed.length())));
                    } catch (Exception e) {
                        log.warn("Statement skipped: {}", e.getMessage());
                    }
                }
            }

            String message = "Seed completed: " + executed + " statements executed. Test accounts: admin@mediqueue.com, doctor@mediqueue.com, patient@mediqueue.com, secretary@mediqueue.com (password: Test123!)";
            log.info(message);

            return ResponseEntity.ok(ApiResponse.success(message));
        } catch (Exception e) {
            log.error("Seed failed", e);
            return ResponseEntity.badRequest().body(ApiResponse.error("Seed failed: " + e.getMessage()));
        }
    }
}
