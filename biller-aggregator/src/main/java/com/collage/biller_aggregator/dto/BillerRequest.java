package com.collage.biller_aggregator.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class BillerRequest {
    @NotBlank(message = "This field is required")
    @NotNull(message = "This field is required")
    @Schema(example = "INV-12345")
    private String orderId;

    @NotNull(message = "This field is required")
    @Schema(example = "250000")
    private BigDecimal amount;

    @NotBlank(message = "This field is required")
    @NotNull(message = "This field is required")
    @Schema(example = "VA")
    private String paymentMethod;
}
