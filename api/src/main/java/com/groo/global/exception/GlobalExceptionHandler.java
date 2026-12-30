package com.groo.global.exception;

import com.groo.global.response.ApiResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * 모든 예외를 공통 응답으로 바꾼다. 예외 메시지는 응답에도 로그에도 내보내지 않는다.
 */
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

	private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

	@ExceptionHandler(BusinessException.class)
	ResponseEntity<Object> handleBusiness(BusinessException ex) {
		return body(ex.errorCode(), ex.errorCode().status(), HttpHeaders.EMPTY);
	}

	@ExceptionHandler(Exception.class)
	ResponseEntity<Object> handleUnexpected(Exception ex) {
		logWithoutMessage(ex);
		return body(ErrorCode.INTERNAL_ERROR, ErrorCode.INTERNAL_ERROR.status(), HttpHeaders.EMPTY);
	}

	/** 입력값 검증 실패, 없는 주소, 잘못된 JSON 등 Spring MVC가 던지는 예외. */
	@Override
	protected ResponseEntity<Object> handleExceptionInternal(Exception ex, Object body, HttpHeaders headers,
			HttpStatusCode status, WebRequest request) {
		if (status.is5xxServerError()) {
			logWithoutMessage(ex);
		}
		return body(ErrorCode.from(status), status, headers);
	}

	private static ResponseEntity<Object> body(ErrorCode code, HttpStatusCode status, HttpHeaders headers) {
		return ResponseEntity.status(status)
			.headers(headers)
			.body(ApiResponse.fail(code.name(), code.message()));
	}

	/** 예외 메시지에 진료 정보가 섞일 수 있어 종류와 위치만 남긴다. */
	private static void logWithoutMessage(Exception ex) {
		StringBuilder trace = new StringBuilder();
		int depth = 0;
		for (Throwable t = ex; t != null && depth < 5; t = t.getCause(), depth++) {
			trace.append(depth == 0 ? "" : "\nCaused by: ").append(t.getClass().getName());
			for (StackTraceElement element : t.getStackTrace()) {
				trace.append("\n\tat ").append(element);
			}
		}
		log.error("처리하지 못한 예외: {}", trace);
	}

}
