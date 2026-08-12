package com.nexus.shared.infrastructure.persistence;

import com.nexus.support.PostgresIntegrationTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIf;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.assertj.core.api.Assertions.assertThat;

@EnabledIf("com.nexus.support.TestEnvironment#postgresAvailable")
class FlywayIntegrationTest extends PostgresIntegrationTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void flywayCreatesSchemaHistoryTable() {
        Integer count = jdbcTemplate.queryForObject(
            "select count(*) from information_schema.tables where table_name = 'flyway_schema_history'",
            Integer.class
        );
        assertThat(count).isEqualTo(1);
    }
}
