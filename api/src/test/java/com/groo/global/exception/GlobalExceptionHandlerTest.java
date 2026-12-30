package com.groo.global.exception;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.groo.global.response.ApiResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@SpringBootTest
@AutoConfigureMockMvc
@Import(GlobalExceptionHandlerTest.SampleController.class)
@ExtendWith(OutputCaptureExtension.class)
class GlobalExceptionHandlerTest {

	@Autowired
	MockMvc mockMvc;

	@Test
	void 성공_응답은_공통_형식과_snake_case로_나간다() throws Exception {
		mockMvc.perform(post("/test/echo").contentType(MediaType.APPLICATION_JSON).content("{\"visit_id\": 1}"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.success").value(true))
			.andExpect(jsonPath("$.data.visit_id").value(1))
			.andExpect(jsonPath("$.error").isEmpty());
	}

	@Test
	void 도메인_예외는_에러_코드의_상태로_나간다() throws Exception {
		mockMvc.perform(get("/test/business"))
			.andExpect(status().isNotFound())
			.andExpect(jsonPath("$.success").value(false))
			.andExpect(jsonPath("$.data").isEmpty())
			.andExpect(jsonPath("$.error.code").value("NOT_FOUND"))
			.andExpect(jsonPath("$.error.message").value(ErrorCode.NOT_FOUND.message()));
	}

	@Test
	void 입력값_검증에_실패하면_400이다() throws Exception {
		mockMvc.perform(post("/test/echo").contentType(MediaType.APPLICATION_JSON).content("{}"))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.error.code").value("INVALID_INPUT"));
	}

	@Test
	void 잘못된_JSON은_400이다() throws Exception {
		mockMvc.perform(post("/test/echo").contentType(MediaType.APPLICATION_JSON).content("{"))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.error.code").value("INVALID_INPUT"));
	}

	@Test
	void 없는_주소는_404다() throws Exception {
		mockMvc.perform(get("/test/none"))
			.andExpect(status().isNotFound())
			.andExpect(jsonPath("$.error.code").value("NOT_FOUND"));
	}

	@Test
	void 지원하지_않는_메서드는_405다() throws Exception {
		mockMvc.perform(get("/test/echo"))
			.andExpect(status().isMethodNotAllowed())
			.andExpect(jsonPath("$.error.code").value("METHOD_NOT_ALLOWED"));
	}

	@Test
	void 예상하지_못한_예외의_메시지는_응답과_로그에_남기지_않는다(CapturedOutput output) throws Exception {
		String response = mockMvc.perform(get("/test/unexpected"))
			.andExpect(status().isInternalServerError())
			.andExpect(jsonPath("$.error.code").value("INTERNAL_ERROR"))
			.andReturn()
			.getResponse()
			.getContentAsString();

		assertThat(response).doesNotContain("민감한 값");
		assertThat(output).contains("java.lang.IllegalStateException").doesNotContain("민감한 값");
	}

	record SampleRequest(@NotNull Long visitId) {
	}

	@RestController
	static class SampleController {

		@PostMapping("/test/echo")
		ApiResponse<SampleRequest> echo(@Valid @RequestBody SampleRequest request) {
			return ApiResponse.ok(request);
		}

		@GetMapping("/test/business")
		ApiResponse<Void> business() {
			throw new BusinessException(ErrorCode.NOT_FOUND);
		}

		@GetMapping("/test/unexpected")
		ApiResponse<Void> unexpected() {
			throw new IllegalStateException("민감한 값");
		}

	}

}
