package com.collage.payment_gateway.util;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

public class ResponseUtilTest {

    @Test
    void success_withData_returnsCode00() {
        ResponseUtil<String> result = ResponseUtil.success("hello");

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.getData()).isEqualTo("hello");
        assertThat(result.getHttpStatus()).isEqualTo(HttpStatus.OK);
        assertThat(result.getMessage()).isNull();
    }

    @Test
    void success_withDataAndMessage_returnsCode00() {
        ResponseUtil<String> result = ResponseUtil.success("data", "OK message");

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.getData()).isEqualTo("data");
        assertThat(result.getMessage()).isEqualTo("OK message");
        assertThat(result.getHttpStatus()).isEqualTo(HttpStatus.OK);
    }

    @Test
    void error_withMessageOnly_returns500() {
        ResponseUtil<Void> result = ResponseUtil.error("Something went wrong");

        assertThat(result.isSuccess()).isFalse();
        assertThat(result.getMessage()).isEqualTo("Something went wrong");
        assertThat(result.getHttpStatus()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(result.getData()).isNull();
    }

    @Test
    void error_withMessageAndData_returns500() {
        Map<String, String> errors = Map.of("field", "required");
        ResponseUtil<Map<String, String>> result = ResponseUtil.error("Validation failed", errors);

        assertThat(result.isSuccess()).isFalse();
        assertThat(result.getMessage()).isEqualTo("Validation failed");
        assertThat(result.getData()).isEqualTo(errors);
        assertThat(result.getHttpStatus()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @Test
    void error_withMessageAndStatus_returnsGivenStatus() {
        ResponseUtil<Void> result = ResponseUtil.error("Not found", HttpStatus.NOT_FOUND);

        assertThat(result.isSuccess()).isFalse();
        assertThat(result.getMessage()).isEqualTo("Not found");
        assertThat(result.getHttpStatus()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void error_withMessageDataAndStatus_returnsGivenStatus() {
        ResponseUtil<String> result = ResponseUtil.error("Bad request", "extra info", HttpStatus.BAD_REQUEST);

        assertThat(result.isSuccess()).isFalse();
        assertThat(result.getMessage()).isEqualTo("Bad request");
        assertThat(result.getData()).isEqualTo("extra info");
        assertThat(result.getHttpStatus()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void isSuccess_withErrorCode_returnsFalse() {
        ResponseUtil<Void> result = ResponseUtil.error("error");
        assertThat(result.isSuccess()).isFalse();
    }

    @Test
    void isSuccess_withSuccessCode_returnsTrue() {
        ResponseUtil<String> result = ResponseUtil.success("data");
        assertThat(result.isSuccess()).isTrue();
    }
}
