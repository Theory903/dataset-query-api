package com.freightfox.assignment.dataset;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

@SpringBootTest
@EnabledIfSystemProperty(named = "db.available", matches = "true")
class DatasetQueryApiApplicationTests {

	@Test
	void contextLoads() {
	}

}
