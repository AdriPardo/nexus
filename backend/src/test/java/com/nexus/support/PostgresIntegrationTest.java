package com.nexus.support;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.condition.EnabledIf;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.support.TestPropertySourceUtils;

@Tag("integration")
@EnabledIf("com.nexus.support.TestEnvironment#postgresAvailable")
@SpringBootTest
@ContextConfiguration(initializers = PostgresIntegrationTest.Initializer.class)
public abstract class PostgresIntegrationTest {

    static class Initializer implements ApplicationContextInitializer<ConfigurableApplicationContext> {
        @Override
        public void initialize(ConfigurableApplicationContext applicationContext) {
            TestPropertySourceUtils.addInlinedPropertiesToEnvironment(
                applicationContext,
                "spring.datasource.url=" + System.getenv().getOrDefault("DB_URL", "jdbc:postgresql://localhost:5432/nexus"),
                "spring.datasource.username=" + System.getenv().getOrDefault("DB_USERNAME", "nexus"),
                "spring.datasource.password=" + System.getenv().getOrDefault("DB_PASSWORD", "nexus")
            );
        }
    }
}
