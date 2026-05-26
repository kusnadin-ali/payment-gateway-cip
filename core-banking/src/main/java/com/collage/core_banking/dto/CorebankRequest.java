package com.collage.core_banking.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class CorebankRequest {
    @NotBlank(message = "This field is required")
    @NotNull(message = "This field is required")
    @Schema(example = "123456789")
    private String account;

    @NotNull(message = "This field is required")
    @Schema(example = "250000")
    private BigDecimal amount;
}
