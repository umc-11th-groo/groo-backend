package com.groo.global.config;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@SpringBootTest
@AutoConfigureMockMvc
@Import(SwaggerConfigTest.SampleController.class)
class SwaggerConfigTest {

	@Autowired
	MockMvc mockMvc;

	@Test
	void API_문서의_필드_이름은_실제_응답처럼_snake_case다() throws Exception {
		mockMvc.perform(get("/v3/api-docs"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.info.title").value("그루(GROO) API"))
			.andExpect(jsonPath("$.components.schemas.SwaggerSample.properties.visit_id").exists())
			.andExpect(jsonPath("$.components.schemas.SwaggerSample.properties.visitId").doesNotExist());
	}

	record SwaggerSample(Long visitId) {
	}

	@RestController
	static class SampleController {

		@GetMapping("/test/swagger")
		SwaggerSample sample() {
			return new SwaggerSample(1L);
		}

	}

}
