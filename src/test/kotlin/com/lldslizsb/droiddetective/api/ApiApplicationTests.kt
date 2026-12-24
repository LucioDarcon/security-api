package br.com.luleli.security

import org.junit.jupiter.api.Test
import org.springframework.boot.test.context.SpringBootTest

@SpringBootTest(classes = [ApiApplication::class], properties = ["spring.datasource.url=jdbc:h2:mem:context-tests;DB_CLOSE_DELAY=-1", "spring.jpa.hibernate.ddl-auto=create-drop", "security.certificate.validation.enabled=false"])
class ApiApplicationTests {

	@Test
	fun contextLoads() {
	}

}
