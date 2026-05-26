package com.collage.payment_gateway.util;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ResponseUtil<T> {

    private static final String SUCCESS_CODE = "00";
    private static final String ERROR_CODE   = "02";

    private String code;
    private String message;
    private T data;

    @JsonIgnore
    private HttpStatus httpStatus;

    public boolean isSuccess() {
        return SUCCESS_CODE.equals(this.code);
    }

    public static <T> ResponseUtil<T> success(T data) {
        return ResponseUtil.<T>builder()
                .code(SUCCESS_CODE)
                .data(data)
                .httpStatus(HttpStatus.OK)
                .build();
    }

    public static <T> ResponseUtil<T> success(T data, String message) {
        return ResponseUtil.<T>builder()
                .code(SUCCESS_CODE)
                .message(message)
                .data(data)
                .httpStatus(HttpStatus.OK)
                .build();
    }

    public static <T> ResponseUtil<T> error(String message) {
        return buildError(message, null, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    public static <T> ResponseUtil<T> error(String message, T data) {
        return buildError(message, data, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    public static <T> ResponseUtil<T> error(String message, HttpStatus status) {
        return buildError(message, null, status);
    }

    public static <T> ResponseUtil<T> error(String message, T data, HttpStatus status) {
        return buildError(message, data, status);
    }

    private static <T> ResponseUtil<T> buildError(String message, T data, HttpStatus status) {
        return ResponseUtil.<T>builder()
                .code(ERROR_CODE)
                .message(message)
                .data(data)
                .httpStatus(status)
                .build();
    }
}
