package com.groo.global.exception;

/**
 * 도메인 규칙에 어긋날 때 던지는 예외. GlobalExceptionHandler가 공통 응답으로 바꾼다.
 */
public class BusinessException extends RuntimeException {

	private final ErrorCode errorCode;

	public BusinessException(ErrorCode errorCode) {
		super(errorCode.name());
		this.errorCode = errorCode;
	}

	public ErrorCode errorCode() {
		return errorCode;
	}

}
