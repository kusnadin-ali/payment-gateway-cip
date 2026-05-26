package com.collage.payment_gateway.controller;

import com.collage.payment_gateway.dto.CommonResponseDTO;
import com.collage.payment_gateway.dto.PaymentRequest;
import com.collage.payment_gateway.service.payment.PaymentService;
import com.collage.payment_gateway.util.ResponseUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping
    public ResponseUtil<CommonResponseDTO> create(@Valid @RequestBody PaymentRequest request) {
        return paymentService.processPayment(request);
    }

    @GetMapping("/{transactionId}")
    public ResponseUtil<CommonResponseDTO> getStatus(@PathVariable String transactionId) {
        return paymentService.getTransactionStatus(transactionId);
    }
}
