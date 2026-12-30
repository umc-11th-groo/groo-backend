package com.groo.global.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;

/**
 * 에러 코드와 HTTP 상태. 응답의 code에는 상수 이름이 그대로 나간다.
 * 도메인 에러는 아래에 이어서 추가한다. 예: VISIT_NOT_FOUND
 */
public enum ErrorCode {

	INVALID_INPUT(HttpStatus.BAD_REQUEST, "입력한 내용을 다시 확인해 주세요."),
	NOT_FOUND(HttpStatus.NOT_FOUND, "요청한 내용을 찾을 수 없어요."),
	METHOD_NOT_ALLOWED(HttpStatus.METHOD_NOT_ALLOWED, "지원하지 않는 요청이에요."),
	INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "잠시 문제가 생겼어요. 조금 뒤에 다시 시도해 주세요.");

	private final HttpStatus status;
	private final String message;

	ErrorCode(HttpStatus status, String message) {
		this.status = status;
		this.message = message;
	}

	public HttpStatus status() {
		return status;
	}

	public String message() {
		return message;
	}

	/** Spring이 정한 HTTP 상태에 맞는 공통 에러 코드를 고른다. */
	static ErrorCode from(HttpStatusCode status) {
		if (status.is5xxServerError()) {
			return INTERNAL_ERROR;
		}
		return switch (status.value()) {
			case 404 -> NOT_FOUND;
			case 405 -> METHOD_NOT_ALLOWED;
			default -> INVALID_INPUT;
		};
	}

}
