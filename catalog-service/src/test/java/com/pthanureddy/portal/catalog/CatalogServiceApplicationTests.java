package com.pthanureddy.portal.catalog;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
        "outbox.dispatch-delay-ms=600000",
        "spring.datasource.url=jdbc:h2:mem:catalog-smoke;DB_CLOSE_DELAY=-1;MODE=PostgreSQL"
})
class CatalogServiceApplicationTests {

	@Test
	void contextLoads() {
	}

}
