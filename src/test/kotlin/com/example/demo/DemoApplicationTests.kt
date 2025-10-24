package com.example.demo

import org.junit.jupiter.api.Test
import org.springframework.boot.test.context.SpringBootTest

@SpringBootTest
class DemoApplicationTests {

	@Test
	fun contextLoads() {
		detectFraud(
			listOf(
				"txn_1,user_1,1500,2024-01-15T10:30:00Z,New York",
				"txn_2,user_2,100,,2024-01-15T10:30:00Z,,New York,"
			)
		)
	}

}
