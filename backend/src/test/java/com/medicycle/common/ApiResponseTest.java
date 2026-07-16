package com.medicycle.common;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

class ApiResponseTest {

    @Test
    void success_응답_생성() {
        ApiResponse<String> response = ApiResponse.success("hello");
        assertThat(response.isSuccess()).isTrue();
        assertThat(response.getData()).isEqualTo("hello");
        assertThat(response.getError()).isNull();
    }

    @Test
    void fail_응답_생성() {
        ApiResponse<Void> response = ApiResponse.fail("INVALID_IMAGE", "이미지가 없습니다.");
        assertThat(response.isSuccess()).isFalse();
        assertThat(response.getData()).isNull();
        assertThat(response.getError().getCode()).isEqualTo("INVALID_IMAGE");
    }
}
