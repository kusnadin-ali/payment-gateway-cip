package com.collage.payment_gateway.dto;

import lombok.Data;

@Data
public class CorebankResponse {
    private String corebankReference;
    private String status;
}
