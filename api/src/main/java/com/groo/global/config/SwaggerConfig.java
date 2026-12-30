package com.groo.global.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import io.swagger.v3.core.jackson.ModelResolver;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springdoc.core.providers.ObjectMapperProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * API 문서 설정. 화면 주소는 /swagger-ui.html
 */
@Configuration
public class SwaggerConfig {

	@Bean
	OpenAPI openAPI() {
		return new OpenAPI().info(new Info().title("그루(GROO) API").version("v1"));
	}

	/**
	 * Swagger는 Spring Boot 4와 다른 Jackson 2를 써서 application.yml의 snake_case 설정을 따르지 않는다.
	 * 문서의 필드 이름이 실제 응답과 같아지도록 여기서 맞춘다.
	 */
	@Bean
	ModelResolver modelResolver(ObjectMapperProvider provider) {
		ObjectMapper mapper = provider.jsonMapper().copy();
		mapper.setPropertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE);
		return new ModelResolver(mapper);
	}

}
