package com.collage.payment_gateway.dto;

import lombok.Data;

@Data
public class CommonResponseDTO {
    String transactionId;
    String orderId;
    String status;
    String corebankReference;
    String billerReference;
    String message;
}
