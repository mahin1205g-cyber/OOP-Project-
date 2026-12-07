/**
 * CLASS: EmergencyManagementApplicationTests
 * PURPOSE: Confirms the application context starts with isolated test configuration.
 * OOP CONCEPTS: The test uses the Spring application abstraction and does not construct production services by hand.
 * INTERACTION: Spring loads the configured entities, repositories, and security beans.
 * WHY IT EXISTS: A fast context smoke test catches wiring regressions.
 * বাংলা: test configuration-এ backend-এর application context চালু হয় কি না যাচাই করে।
 */
package com.emergency.management;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;


@SpringBootTest
class EmergencyManagementApplicationTests {

	@Test
	void contextLoads() {
	}

}
