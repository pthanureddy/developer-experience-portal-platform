package com.pthanureddy.portal.activity;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:activity-smoke;DB_CLOSE_DELAY=-1;MODE=PostgreSQL")
class ActivityServiceApplicationTests {

	@Test
	void contextLoads() {
	}

}
