package com.collage.payment_gateway.exception;

import com.collage.payment_gateway.util.ResponseUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpStatus;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

public class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;

    @BeforeEach
    void setUp() {
        handler = new GlobalExceptionHandler();
    }

    @Test
    void handleValidationException_returnsBadRequestWithFieldErrors() throws NoSuchMethodException {
        BeanPropertyBindingResult bindingResult = new BeanPropertyBindingResult(new Object(), "request");
        bindingResult.addError(new FieldError("request", "orderId", "Field is required"));
        bindingResult.addError(new FieldError("request", "amount", "Amount must be greater than or equal to 1"));

        MethodParameter methodParameter = new MethodParameter(
                String.class.getDeclaredMethod("toString"), -1);
        MethodArgumentNotValidException ex = new MethodArgumentNotValidException(methodParameter, bindingResult);

        ResponseUtil<Map<String, String>> result = handler.handleValidationException(ex);

        assertThat(result).isNotNull();
        assertThat(result.isSuccess()).isFalse();
        assertThat(result.getMessage()).isEqualTo("Validation failed");
        assertThat(result.getHttpStatus()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(result.getData()).containsEntry("orderId", "Field is required");
        assertThat(result.getData()).containsEntry("amount", "Amount must be greater than or equal to 1");
    }

    @Test
    void handleGenericException_returns500WithMessage() {
        Exception ex = new Exception("Unexpected DB failure");

        ResponseUtil<Void> result = handler.handleGenericException(ex);

        assertThat(result).isNotNull();
        assertThat(result.isSuccess()).isFalse();
        assertThat(result.getMessage()).contains("Internal server error");
        assertThat(result.getMessage()).contains("Unexpected DB failure");
        assertThat(result.getHttpStatus()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @Test
    void handleValidationException_emptyErrors_returnsEmptyMap() throws NoSuchMethodException {
        BeanPropertyBindingResult bindingResult = new BeanPropertyBindingResult(new Object(), "request");
        MethodParameter methodParameter = new MethodParameter(
                String.class.getDeclaredMethod("toString"), -1);
        MethodArgumentNotValidException ex = new MethodArgumentNotValidException(methodParameter, bindingResult);

        ResponseUtil<Map<String, String>> result = handler.handleValidationException(ex);

        assertThat(result.getData()).isEmpty();
    }
}
