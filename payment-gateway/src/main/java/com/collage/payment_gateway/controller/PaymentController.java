package com.collage.payment_gateway.controller;

import com.collage.payment_gateway.dto.CommonResponseDTO;
import com.collage.payment_gateway.dto.PaymentRequest;
import com.collage.payment_gateway.service.payment.PaymentService;
import com.collage.payment_gateway.util.ResponseUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping
    public ResponseEntity<?> create(@Valid @RequestBody PaymentRequest request) {
        return toResponse(paymentService.processPayment(request));
    }

    @GetMapping("/{transactionId}")
    public ResponseEntity<?> getStatus(@PathVariable String transactionId) {
        return toResponse(paymentService.getTransactionStatus(transactionId));
    }

    private <T> ResponseEntity<?> toResponse(ResponseUtil<T> result) {
        if (result.isSuccess()) {
            return ResponseEntity.ok(result.getData());
        }
        return ResponseEntity.status(result.getHttpStatus()).body(result);
    }
}
