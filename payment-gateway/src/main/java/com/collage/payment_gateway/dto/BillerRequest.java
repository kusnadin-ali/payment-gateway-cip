package com.collage.payment_gateway.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class BillerRequest {
    private String orderId;

    private BigDecimal amount;

    private String paymentMethod;
}
