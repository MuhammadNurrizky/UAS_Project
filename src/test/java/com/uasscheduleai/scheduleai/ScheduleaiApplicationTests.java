package com.uasscheduleai.scheduleai;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.boot.test.context.SpringBootTest;

// Requires a configured PostgreSQL instance and AI environment variables.
@SpringBootTest
@EnabledIfEnvironmentVariable(named = "RUN_INTEGRATION_TESTS", matches = "true")
class ScheduleaiApplicationTests {

	@Test
	void contextLoads() {
	}

}
