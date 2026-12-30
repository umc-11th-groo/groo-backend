package com.groo.global.response;

/**
 * 모든 API가 쓰는 공통 응답 형식.
 */
public record ApiResponse<T>(boolean success, T data, ErrorBody error) {

	public record ErrorBody(String code, String message) {
	}

	public static <T> ApiResponse<T> ok(T data) {
		return new ApiResponse<>(true, data, null);
	}

	public static ApiResponse<Void> ok() {
		return new ApiResponse<>(true, null, null);
	}

	public static ApiResponse<Void> fail(String code, String message) {
		return new ApiResponse<>(false, null, new ErrorBody(code, message));
	}

}
