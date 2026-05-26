package com.collage.payment_gateway.config;

import com.collage.payment_gateway.util.ResponseUtil;
import org.springframework.core.MethodParameter;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;

@ControllerAdvice
public class ResponseStatusAdvice implements ResponseBodyAdvice<ResponseUtil<?>> {

    @Override
    public boolean supports(MethodParameter returnType, Class<? extends HttpMessageConverter<?>> converterType) {
        return ResponseUtil.class.isAssignableFrom(returnType.getParameterType());
    }

    @Override
    public ResponseUtil<?> beforeBodyWrite(ResponseUtil<?> body, MethodParameter returnType,
            MediaType selectedContentType, Class<? extends HttpMessageConverter<?>> selectedConverterType,
            ServerHttpRequest request, ServerHttpResponse response) {
        if (body != null && body.getHttpStatus() != null) {
            response.setStatusCode(body.getHttpStatus());
        }
        return body;
    }
}
