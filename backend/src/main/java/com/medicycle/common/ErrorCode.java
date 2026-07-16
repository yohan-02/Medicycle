package com.medicycle.common;

import org.springframework.http.HttpStatus;

public enum ErrorCode {
    INVALID_IMAGE("INVALID_IMAGE", "이미지 파일이 없거나 형식이 올바르지 않습니다.", HttpStatus.BAD_REQUEST),
    IMAGE_TOO_LARGE("IMAGE_TOO_LARGE", "이미지 파일이 10MB를 초과합니다.", HttpStatus.PAYLOAD_TOO_LARGE),
    RECOGNITION_FAILED("RECOGNITION_FAILED", "이미지 분석에 실패했습니다.", HttpStatus.INTERNAL_SERVER_ERROR),
    LOG_NOT_FOUND("LOG_NOT_FOUND", "인식 기록을 찾을 수 없습니다.", HttpStatus.NOT_FOUND),
    INVALID_FORM("INVALID_FORM", "올바르지 않은 제형 값입니다.", HttpStatus.BAD_REQUEST),
    GUIDE_NOT_FOUND("GUIDE_NOT_FOUND", "해당 조건의 폐기 가이드가 없습니다.", HttpStatus.NOT_FOUND),
    INVALID_COORDINATES("INVALID_COORDINATES", "위도/경도 값이 올바르지 않습니다.", HttpStatus.BAD_REQUEST),
    COLLECTION_POINT_NOT_FOUND("COLLECTION_POINT_NOT_FOUND", "수거함 정보를 찾을 수 없습니다.", HttpStatus.NOT_FOUND);

    private final String code;
    private final String message;
    private final HttpStatus httpStatus;

    ErrorCode(String code, String message, HttpStatus httpStatus) {
        this.code = code;
        this.message = message;
        this.httpStatus = httpStatus;
    }

    public String getCode() { return code; }
    public String getMessage() { return message; }
    public HttpStatus getHttpStatus() { return httpStatus; }
}
