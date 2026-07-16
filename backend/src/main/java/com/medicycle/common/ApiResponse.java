package com.medicycle.common;

public class ApiResponse<T> {

    private final boolean success;
    private final T data;
    private final ErrorInfo error;

    private ApiResponse(boolean success, T data, ErrorInfo error) {
        this.success = success;
        this.data = data;
        this.error = error;
    }

    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(true, data, null);
    }

    public static <T> ApiResponse<T> fail(String code, String message) {
        return new ApiResponse<>(false, null, new ErrorInfo(code, message));
    }

    public boolean isSuccess() { return success; }
    public T getData() { return data; }
    public ErrorInfo getError() { return error; }

    public static class ErrorInfo {
        private final String code;
        private final String message;
        public ErrorInfo(String code, String message) {
            this.code = code;
            this.message = message;
        }
        public String getCode() { return code; }
        public String getMessage() { return message; }
    }
}
