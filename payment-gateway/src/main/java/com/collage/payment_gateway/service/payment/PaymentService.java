package com.collage.payment_gateway.service.payment;

import com.collage.payment_gateway.dto.CommonResponseDTO;
import com.collage.payment_gateway.dto.PaymentRequest;
import com.collage.payment_gateway.util.ResponseUtil;

public interface PaymentService {
    ResponseUtil<CommonResponseDTO> processPayment(PaymentRequest paymentRequest);
    ResponseUtil<CommonResponseDTO> getTransactionStatus(String transactionId);
}
