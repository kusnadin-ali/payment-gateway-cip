package com.collage.core_banking.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class CorebankResponse {
    private String corebankReference;
    private String status;
}
