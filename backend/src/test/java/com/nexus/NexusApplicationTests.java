package com.nexus;

import com.nexus.support.PostgresIntegrationTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIf;

@EnabledIf("com.nexus.support.TestEnvironment#postgresAvailable")
class NexusApplicationTests extends PostgresIntegrationTest {

    @Test
    void contextLoads() {
    }
}
