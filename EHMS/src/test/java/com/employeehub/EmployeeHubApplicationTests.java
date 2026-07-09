package com.employeehub;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * Basic integration test to verify Spring Boot context loads successfully.
 */
@SpringBootTest
@ActiveProfiles("test")
class EmployeeHubApplicationTests {

    @Test
    void contextLoads() {
        // Verifies context initialization
    }
}
