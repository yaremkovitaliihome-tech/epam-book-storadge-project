package com.epam.rd.autocode.spring.project;

import com.epam.rd.autocode.spring.project.config.TestSecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestSecurityConfig.class)
class BookStoreServiceSolutionApplicationTests {

	@Test
	void contextLoads() {
	}

}
